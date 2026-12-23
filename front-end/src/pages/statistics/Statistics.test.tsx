import { render, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { delay, http, HttpResponse } from 'msw';
import { setupServer } from 'msw/node';
import { RouterProvider } from 'react-router';
import { afterAll, afterEach, beforeAll, describe, expect, it } from 'vitest';
import { router } from '@/routes';
import type { Statistics, StatisticsRange } from '@/types/Wakatime';

const STATISTICS_URL = 'http://localhost:8080/api/wakatime';
const server = setupServer();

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
    expect(screen.getByText('14')).toBeInTheDocument();
    expect(screen.getByText('AI code share: 75%')).toBeInTheDocument();
    expect(screen.getByText('AI: 300 lines')).toBeInTheDocument();
    expect(screen.getByText('Human: 100 lines')).toBeInTheDocument();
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
    expect(loading.querySelectorAll('[data-skeleton="kpi"]')).toHaveLength(3);
    expect(loading.querySelectorAll('[data-skeleton="panel"]')).toHaveLength(5);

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
    for (const card of ['Total Time', 'Daily Average', 'Active Days', 'Tech Stack']) {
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
});
