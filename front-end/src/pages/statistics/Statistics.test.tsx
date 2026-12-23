import { render, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { delay, http, HttpResponse } from 'msw';
import { setupServer } from 'msw/node';
import { RouterProvider } from 'react-router';
import { afterAll, afterEach, beforeAll, describe, expect, it, vi } from 'vitest';
import { router } from '@/routes';
import type { Statistics, StatisticsRange } from '@/types/Wakatime';

const STATISTICS_URL = 'http://localhost:8080/api/wakatime';
const server = setupServer();

// jsdom has no ResizeObserver. Do not stub it: without one Recharts keeps the chart's
// initialDimension, while an inert stub makes it measure a 0x0 box and draw nothing.
beforeAll(() => server.listen({ onUnhandledFrame: 'error' }));
afterEach(() => server.resetHandlers());
afterAll(() => server.close());

/** A complete answer; `project` tells the answers of different requests apart. */
function statistics(range: StatisticsRange, project = 'portfolio'): Statistics {
  return {
    range,
    updatedAt: '2026-12-23T10:00:00Z',
    isStale: false,
    isSyncing: false,
    overview: {
      totalSeconds: 49_800,
      dailyAverageSeconds: 2_700,
      activeDays: 14,
      totalDays: 30,
      currentStreak: 2,
      longestStreak: 5,
      topProject: { name: project, totalSeconds: 36_000, percent: 80 },
    },
    ai: {
      hasAiData: true,
      aiAdditions: 300,
      humanAdditions: 100,
      aiSharePercent: 75,
      aiActiveDays: 9,
      tools: [{ name: 'Claude Code', aiAdditions: 300, percent: 100 }],
    },
    languages: [
      { name: 'Java', totalSeconds: 36_000, percent: 80, isOther: false },
      { name: null, totalSeconds: 9_000, percent: 20, isOther: true },
    ],
    projects: [
      { name: project, totalSeconds: 36_000, percent: 80, isPrivate: false },
      { name: null, totalSeconds: 9_000, percent: 20, isPrivate: true },
    ],
    frameworks: [],
    daily: [],
    monthly: [],
    environment: {
      editors: [{ name: 'IntelliJ IDEA', totalSeconds: 45_000, percent: 100 }],
      operatingSystems: [{ name: 'Windows', totalSeconds: 45_000, percent: 100 }],
    },
  };
}

const rangeOf = (request: Request) => new URL(request.url).searchParams.get('range') as StatisticsRange;

/** Records the ranges asked for and answers each one with a project named after it. */
function apiAnswers() {
  const asked: StatisticsRange[] = [];
  server.use(
    http.get(STATISTICS_URL, ({ request }) => {
      asked.push(rangeOf(request));
      return HttpResponse.json(statistics(rangeOf(request), `project-${rangeOf(request)}`));
    }),
  );
  return asked;
}

/** Holds every answer until the test releases it. */
function apiHolds() {
  const release = new Map<StatisticsRange, (status?: number) => void>();
  server.use(
    http.get(STATISTICS_URL, async ({ request }) => {
      const range = rangeOf(request);
      const status = await new Promise<number>((resolve) =>
        release.set(range, (code = 200) => resolve(code)),
      );
      return status === 200
        ? HttpResponse.json(statistics(range, `project-${range}`))
        : new HttpResponse(null, { status });
    }),
  );
  return release;
}

async function open() {
  await router.navigate('/statistics');
  render(<RouterProvider router={router} />);
}

const radio = (name: string) => screen.getByRole('radio', { name });
const skeleton = () => screen.queryByRole('status', { name: 'Loading statistics' });
const shownProject = (range: StatisticsRange) => screen.queryAllByText(`project-${range}`);

describe('statistics page', () => {
  it('DASH-26 starts on 30 days, with the three ranges in a radio group', async () => {
    const asked = apiAnswers();
    await open();
    const group = screen.getByRole('radiogroup', { name: 'Period' });
    expect(within(group).getAllByRole('radio')).toHaveLength(3);
    expect(radio('Last 30 days')).toBeChecked();
    expect(radio('Last year')).not.toBeChecked();
    expect(radio('All time')).not.toBeChecked();
    await screen.findAllByText('project-last_30_days');
    expect(asked).toEqual(['last_30_days']);
  });

  it('DASH-26 fetches the range the visitor picks and checks it', async () => {
    const asked = apiAnswers();
    await open();
    await screen.findAllByText('project-last_30_days');
    for (const [label, range] of [
      ['Last year', 'last_year'],
      ['All time', 'all_time'],
      ['Last 30 days', 'last_30_days'],
    ] as const) {
      await userEvent.click(radio(label));
      expect(radio(label)).toBeChecked();
      expect((await screen.findAllByText(`project-${range}`)).length).toBeGreaterThan(0);
    }
    expect(asked).toEqual(['last_30_days', 'last_year', 'all_time', 'last_30_days']);
  });

  it('DASH-26 renders the blocks from the new contract, formatted and translated', async () => {
    apiAnswers();
    await open();
    await screen.findAllByText('project-last_30_days');
    expect(screen.getByText('13 h 50 min')).toBeInTheDocument();
    expect(screen.getByText('45 min')).toBeInTheDocument();
    expect(screen.getByText('per active day')).toBeInTheDocument();
    expect(screen.getByText('Claude Code')).toBeInTheDocument();
    expect(screen.getByText('Java')).toBeInTheDocument();
    expect(screen.getByText('Other')).toBeInTheDocument();
    expect(screen.getByText('Private projects')).toBeInTheDocument();
    expect(screen.getByText('IntelliJ IDEA')).toBeInTheDocument();
    expect(screen.getByText('Windows')).toBeInTheDocument();

    await userEvent.click(screen.getByRole('button', { name: 'POR' }));
    expect(screen.getByText('Outras')).toBeInTheDocument();
    expect(screen.getByText('Projetos privados')).toBeInTheDocument();
    expect(screen.getByText('por dia ativo')).toBeInTheDocument();
    expect(screen.getByRole('radio', { name: 'Último ano' })).toBeInTheDocument();
  });

  it('DASH-27 keeps the last picked range when an older one answers later', async () => {
    const release = apiHolds();
    await open();
    await expect.poll(() => release.has('last_30_days')).toBe(true);
    await userEvent.click(radio('All time'));
    await expect.poll(() => release.has('all_time')).toBe(true);

    release.get('all_time')!();
    await screen.findAllByText('project-all_time');
    release.get('last_30_days')!();
    await delay(50);

    expect(shownProject('all_time').length).toBeGreaterThan(0);
    expect(shownProject('last_30_days')).toHaveLength(0);
    expect(skeleton()).not.toBeInTheDocument();
  });

  it('DASH-27 keeps waiting for the picked range when an older one answers first', async () => {
    const release = apiHolds();
    await open();
    await expect.poll(() => release.has('last_30_days')).toBe(true);
    await userEvent.click(radio('Last year'));
    await expect.poll(() => release.has('last_year')).toBe(true);

    release.get('last_30_days')!(500);
    await delay(50);
    expect(skeleton()).toBeInTheDocument();
    expect(screen.queryByRole('alert')).not.toBeInTheDocument();

    release.get('last_year')!();
    expect((await screen.findAllByText('project-last_year')).length).toBeGreaterThan(0);
  });

  it('DASH-28 shows skeletons in the shape of the dashboard while a fetch is pending', async () => {
    const release = apiHolds();
    await open();
    const loading = screen.getByRole('status', { name: 'Loading statistics' });
    expect(loading.querySelectorAll('[data-skeleton="kpi"]')).toHaveLength(4);
    expect(loading.querySelectorAll('[data-skeleton="panel"]')).toHaveLength(7);

    await expect.poll(() => release.has('last_30_days')).toBe(true);
    release.get('last_30_days')!();
    await screen.findAllByText('project-last_30_days');
    expect(skeleton()).not.toBeInTheDocument();

    await userEvent.click(radio('All time'));
    expect(skeleton()).toBeInTheDocument();
    expect(shownProject('last_30_days')).toHaveLength(0);
  });

  it.each([
    ['answers 502', () => new HttpResponse(null, { status: 502 })],
    ['cannot be reached', () => HttpResponse.error()],
  ])('DASH-29 shows the error and a retry button, no card, when the API %s', async (_, resolver) => {
    server.use(http.get(STATISTICS_URL, resolver));
    await open();
    expect(await screen.findByRole('alert')).toHaveTextContent('Could not load Wakatime metrics');
    expect(screen.getByRole('button', { name: 'Try again' })).toBeInTheDocument();
    for (const card of ['Total Time', 'Daily Average', 'AI share of lines', 'Focus project', 'Tech Stack']) {
      expect(screen.queryByText(card)).not.toBeInTheDocument();
    }
    expect(skeleton()).not.toBeInTheDocument();
  });

  it('DASH-28 DASH-29 retries with the skeleton and then shows the dashboard', async () => {
    server.use(http.get(STATISTICS_URL, () => new HttpResponse(null, { status: 502 })));
    await open();
    const retry = await screen.findByRole('button', { name: 'Try again' });
    const release = apiHolds();
    await userEvent.click(retry);
    expect(skeleton()).toBeInTheDocument();
    expect(screen.queryByRole('alert')).not.toBeInTheDocument();

    await expect.poll(() => release.has('last_30_days')).toBe(true);
    release.get('last_30_days')!();
    expect((await screen.findAllByText('project-last_30_days')).length).toBeGreaterThan(0);
  });

  /** Serves one answer for every range, opens the page and waits for it. */
  async function openWith(change: (answer: Statistics) => void = () => {}) {
    const answer = statistics('last_30_days');
    change(answer);
    server.use(http.get(STATISTICS_URL, () => HttpResponse.json(answer)));
    await open();
    await screen.findByText('Total Time');
  }

  const card = (label: string) => screen.getByText(label).closest<HTMLElement>('.stat-card')!;
  const donut = () => screen.queryByRole('img', { name: 'AI and human added lines' });

  it('DASH-19 shows the four KPI cards', async () => {
    await openWith();
    expect(document.querySelectorAll('.stat-card')).toHaveLength(4);
    expect(card('Total Time')).toHaveTextContent('13 h 50 min');
    expect(card('Total Time')).toHaveTextContent('14 of 30 days active');
    expect(card('Daily Average')).toHaveTextContent('45 min');
    expect(card('Daily Average')).toHaveTextContent('per active day');
    expect(card('AI share of lines')).toHaveTextContent('75%');
    expect(card('AI share of lines')).toHaveTextContent('300 AI lines vs 100 human');
    expect(card('Focus project')).toHaveTextContent('portfolio');
    expect(card('Focus project')).toHaveTextContent('10 h 0 min');
  });

  it('DASH-19 shows a dash when no public project is in focus', async () => {
    await openWith((answer) => {
      answer.overview.topProject = null;
    });
    expect(card('Focus project')).toHaveTextContent('—');
  });

  it('DASH-20 shows the donut, its values as text, the days with AI and the review note', async () => {
    await openWith();
    expect(donut()!.querySelectorAll('.recharts-sector')).toHaveLength(2);
    const [ai, human] = within(donut()!.parentElement!).getAllByRole('listitem');
    expect(ai).toHaveTextContent('AI300 lines (75%)');
    expect(human).toHaveTextContent('Human100 lines (25%)');
    expect(screen.getByText('Days with AI use: 9')).toBeInTheDocument();
    expect(screen.getByText('AI is used to move faster, always under human review.')).toBeInTheDocument();
    expect(screen.getByText('Claude Code')).toBeInTheDocument();

    await userEvent.click(screen.getByRole('button', { name: 'POR' }));
    const rows = screen.getAllByRole('listitem').map((row) => row.textContent);
    expect(rows).toContain('IA300 linhas (75%)');
    expect(rows).toContain('Humano100 linhas (25%)');
    expect(screen.getByText('Dias com uso de IA: 9')).toBeInTheDocument();
    expect(screen.getByText('A IA é usada para acelerar, sempre sob revisão humana.')).toBeInTheDocument();
  });

  it('DASH-21 omits the donut and reads the AI share as unavailable without added lines', async () => {
    await openWith((answer) => {
      answer.ai = {
        hasAiData: false,
        aiAdditions: 0,
        humanAdditions: 0,
        aiSharePercent: null,
        aiActiveDays: 0,
        tools: [],
      };
    });
    expect(donut()).not.toBeInTheDocument();
    expect(screen.queryByText('AI-Assisted Engineering')).not.toBeInTheDocument();
    expect(card('AI share of lines')).toHaveTextContent('Unavailable');
    expect(card('AI share of lines')).not.toHaveTextContent('%');
  });

  /** 2026-12-01 is a Tuesday. */
  const day = (date: string, totalSeconds: number) => ({
    date,
    totalSeconds,
    codingSeconds: totalSeconds / 2,
    aiCodingSeconds: totalSeconds / 4,
    otherSeconds: totalSeconds / 4,
  });
  const withSeries = (answer: Statistics) => {
    answer.daily = [
      day('2026-12-01', 0),
      day('2026-12-02', 3_600),
      day('2026-12-03', 7_200),
      day('2026-12-04', 10_800),
      day('2026-12-05', 14_400),
    ];
    answer.monthly = [{ ...day('2026-11-01', 72_000), month: '2026-11' }];
  };
  const panel = (name: string) => screen.getByRole('region', { name });
  const rowsOf = (name: string) =>
    within(screen.getByRole('table', { name }))
      .getAllByRole('row')
      .map((row) => [...row.children].map((cell) => cell.textContent));
  const bars = (name: string) =>
    within(panel(name)).getByRole('img').querySelectorAll('.recharts-bar-rectangle');

  it('DASH-17 shows the calendar heatmap with five levels, the legend and the counters', async () => {
    await openWith(withSeries);
    const heatmap = panel('Consistency');
    const cells = [...heatmap.querySelectorAll<HTMLElement>('[data-date]')];
    expect(cells.map((cell) => cell.dataset.level)).toEqual(['0', '1', '2', '3', '4']);
    // The first week starts on Sunday: two blanks before Tuesday, after the month label.
    expect([...cells[0].parentElement!.children].indexOf(cells[0])).toBe(3);
    expect(cells[0]).toHaveAttribute('title', 'Dec 1, 2026: 0 min');
    expect(heatmap).toHaveTextContent('Active days: 14 of 30');
    expect(heatmap).toHaveTextContent('Current streak: 2 days');
    expect(heatmap).toHaveTextContent('Longest streak: 5 days');
    expect(heatmap).toHaveTextContent('Less');
    expect(heatmap).toHaveTextContent('More');

    await userEvent.click(screen.getByRole('button', { name: 'POR' }));
    const translated = panel('Consistência');
    expect(translated).toHaveTextContent('Sequência atual: 2 dias');
    expect(translated).toHaveTextContent('dez.');
    expect(translated).toHaveTextContent('seg.');
  });

  it('DASH-17 says that the calendar is shorter than the period the counters cover', async () => {
    await openWith((answer) => {
      withSeries(answer);
      answer.overview.totalDays = 400;
    });
    expect(panel('Consistency')).toHaveTextContent(
      'The calendar shows the last 5 days; the counters cover the whole period.',
    );
  });

  it('DASH-17 opens a calendar wider than the window on its most recent week', async () => {
    // jsdom has no layout: give every element a scrollable width.
    const width = vi.spyOn(Element.prototype, 'scrollWidth', 'get').mockReturnValue(800);
    await openWith(withSeries);
    expect(panel('Consistency').querySelector('.heatmap__scroll')!.scrollLeft).toBe(800);
    width.mockRestore();
  });

  it('DASH-18 stacks coding, AI coding and other time by day for 30 days', async () => {
    await openWith(withSeries);
    const timeline = panel('Time per day');
    for (const name of ['Coding', 'AI coding', 'Other time']) {
      expect(within(timeline).getAllByRole('listitem').map((li) => li.textContent)).toContain(name);
    }
    // Four active days times three series; the empty day draws nothing.
    expect(bars('Time per day')).toHaveLength(12);
    expect(timeline).toHaveTextContent('4 h');

    await userEvent.click(screen.getByRole('button', { name: 'POR' }));
    expect(panel('Tempo por dia')).toHaveTextContent('Programação com IA');
  });

  it('DASH-18 stacks by month for the longer ranges', async () => {
    const answer = statistics('all_time');
    withSeries(answer);
    server.use(
      http.get(STATISTICS_URL, ({ request }) =>
        HttpResponse.json(rangeOf(request) === 'all_time' ? answer : statistics(rangeOf(request))),
      ),
    );
    await open();
    await userEvent.click(radio('All time'));
    await screen.findByRole('region', { name: 'Time per month' });
    expect(bars('Time per month')).toHaveLength(3);
    expect(rowsOf('Time per month')[1]).toEqual([
      'Nov 2026', '10 h 0 min', '5 h 0 min', '5 h 0 min', '20 h 0 min',
    ]);
  });

  it('DASH-32 offers the values of the three charts as tables', async () => {
    await openWith(withSeries);
    expect(rowsOf('Consistency')).toHaveLength(6);
    expect(rowsOf('Consistency')[2]).toEqual(['Dec 2, 2026', '1 h 0 min']);
    expect(rowsOf('Time per day')[0]).toEqual(['Date', 'Coding', 'AI coding', 'Other time', 'Total']);
    expect(rowsOf('Time per day')[5]).toEqual([
      'Dec 5, 2026', '2 h 0 min', '1 h 0 min', '1 h 0 min', '4 h 0 min',
    ]);
    expect(rowsOf('AI and human added lines')).toEqual([
      ['Author', 'Lines', 'Share'],
      ['AI', '300', '75%'],
      ['Human', '100', '25%'],
    ]);
  });

  it('DASH-32 reaches every table from the keyboard', async () => {
    await openWith(withSeries);
    const summaries = [...document.querySelectorAll('summary')];
    expect(summaries.map((s) => s.textContent)).toEqual([
      'View data: Consistency',
      'View data: Time per day',
      'View data: AI and human added lines',
    ]);
    const reached = new Set<Element>();
    for (let i = 0; i < 30 && reached.size < 3; i += 1) {
      await userEvent.tab();
      if (summaries.includes(document.activeElement as HTMLElement)) reached.add(document.activeElement!);
    }
    expect(reached.size).toBe(3);
  });
});
