import { render, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { delay, http, HttpResponse } from 'msw';
import { setupServer } from 'msw/node';
import { RouterProvider } from 'react-router';
import { afterAll, afterEach, beforeAll, beforeEach, describe, expect, expectTypeOf, it } from 'vitest';
import { router } from '@/routes';
import { aProject, PROJECTS_URL } from '@/test/projects';
import type { Project } from '@/types/Project';

const server = setupServer();

beforeAll(() => server.listen({ onUnhandledFrame: 'error' }));
afterEach(() => server.resetHandlers());
afterAll(() => server.close());

function apiReturns(...projects: Project[]) {
  server.use(http.get(PROJECTS_URL, () => HttpResponse.json(projects)));
}

async function open(path: string) {
  await router.navigate(path);
  render(<RouterProvider router={router} />);
}

describe('projects page', () => {
  it('PRJ-13 opens /projects from the Projects entry of the home menu', async () => {
    apiReturns(aProject());
    await open('/');
    await userEvent.click(screen.getByRole('link', { name: 'Projects' }));
    expect(await screen.findByRole('heading', { name: 'Telemetry Dashboard' })).toBeInTheDocument();
    expect(window.location.pathname).toBe('/projects');
  });

  it('PRJ-14 shows the projects page under the site navbar', async () => {
    apiReturns(aProject());
    await open('/projects');
    const navbar = screen.getByRole('navigation');
    expect(navbar).toHaveTextContent('Projects');
    expect(screen.getByRole('button', { name: 'POR' })).toBeInTheDocument();
    expect(document.title).toBe('Projects');
    expect(await screen.findByRole('heading', { name: 'Telemetry Dashboard' })).toBeInTheDocument();
  });

  it('PRJ-21 shows the loading message only while the projects are loading', async () => {
    server.use(
      http.get(PROJECTS_URL, async () => {
        await delay(50);
        return HttpResponse.json([aProject()]);
      }),
    );
    await open('/projects');
    expect(screen.getByText('Loading projects...')).toBeInTheDocument();
    await screen.findByRole('heading', { name: 'Telemetry Dashboard' });
    expect(screen.queryByText('Loading projects...')).not.toBeInTheDocument();
  });

  it.each([
    ['answers 500', () => new HttpResponse(null, { status: 500 })],
    ['cannot be reached', () => HttpResponse.error()],
  ])('PRJ-22 shows the error, never an empty list, when the API %s', async (_, resolver) => {
    server.use(http.get(PROJECTS_URL, resolver));
    await open('/projects');
    expect(await screen.findByText('Could not load the projects.')).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Try again' })).toBeInTheDocument();
    expect(screen.queryByText('No projects published yet.')).not.toBeInTheDocument();
    expect(screen.queryByText(/\d+ projects?/)).not.toBeInTheDocument();
    expect(screen.queryByText('Loading projects...')).not.toBeInTheDocument();
  });

  it('PRJ-23 requests the projects again and shows the cards', async () => {
    server.use(http.get(PROJECTS_URL, () => new HttpResponse(null, { status: 500 })));
    await open('/projects');
    const retry = await screen.findByRole('button', { name: 'Try again' });
    apiReturns(aProject());
    await userEvent.click(retry);
    expect(await screen.findByRole('heading', { name: 'Telemetry Dashboard' })).toBeInTheDocument();
    expect(screen.queryByText('Could not load the projects.')).not.toBeInTheDocument();
  });

  it('PRJ-24 says that nothing is published yet, without a filter bar', async () => {
    apiReturns();
    await open('/projects');
    expect(await screen.findByText('No projects published yet.')).toBeInTheDocument();
    expect(screen.queryByRole('button', { name: 'All' })).not.toBeInTheDocument();
    expect(screen.queryByText(/\d+ projects?/)).not.toBeInTheDocument();
  });

  it('PRJ-25 switches texts, titles and descriptions to the chosen language without a new request', async () => {
    let requests = 0;
    server.use(
      http.get(PROJECTS_URL, () => {
        requests += 1;
        return HttpResponse.json([aProject()]);
      }),
    );
    await open('/projects');
    await screen.findByRole('heading', { name: 'Telemetry Dashboard' });

    await userEvent.click(screen.getByRole('button', { name: 'POR' }));
    expect(screen.getByRole('heading', { name: 'Painel de Telemetria' })).toBeInTheDocument();
    expect(screen.getByText('Acompanha máquinas em campo.')).toBeInTheDocument();
    expect(screen.getByText('Concluído')).toBeInTheDocument();
    expect(screen.queryByText('Tracks machines in the field.')).not.toBeInTheDocument();

    await userEvent.click(screen.getByRole('button', { name: 'ENG' }));
    expect(screen.getByRole('heading', { name: 'Telemetry Dashboard' })).toBeInTheDocument();
    expect(screen.getByText('Tracks machines in the field.')).toBeInTheDocument();
    expect(requests).toBe(1);
  });

  describe('category filter', () => {
    const cards = () => screen.queryAllByRole('article').map((card) => card.querySelector('h3')?.textContent);
    const options = () =>
      within(screen.getByRole('group', { name: 'Filter by category' }))
        .getAllByRole('button')
        .map((button) => button.textContent);

    beforeEach(() =>
      apiReturns(
        aProject({ id: 4, titleEn: 'Classifier', category: 'DATA_AI' }),
        aProject({ id: 3, titleEn: 'Orders API', category: 'BACKEND' }),
        aProject({ id: 2, titleEn: 'Billing API', category: 'BACKEND' }),
        aProject({ id: 1, titleEn: 'Portfolio', category: 'FULLSTACK' }),
      ),
    );

    it('PRJ-19 lists All first and then only the categories in use, in the fixed order', async () => {
      await open('/projects');
      await screen.findByRole('heading', { name: 'Portfolio' });
      expect(options()).toEqual(['All', 'Full-stack', 'Back-end', 'Data & AI']);
      await userEvent.click(screen.getByRole('button', { name: 'POR' }));
      expect(screen.getByRole('button', { name: 'Todos' })).toBeInTheDocument();
      expect(screen.getByRole('button', { name: 'Dados & IA' })).toBeInTheDocument();
    });

    it('PRJ-20 shows only the chosen category and marks it as selected', async () => {
      await open('/projects');
      await userEvent.click(await screen.findByRole('button', { name: 'Back-end' }));
      expect(cards()).toEqual(['Orders API', 'Billing API']);
      expect(screen.getByRole('button', { name: 'Back-end' })).toHaveAttribute('aria-pressed', 'true');
      expect(screen.getByRole('button', { name: 'All' })).toHaveAttribute('aria-pressed', 'false');
    });

    it('PRJ-30 shows every card again when All is chosen', async () => {
      await open('/projects');
      await userEvent.click(await screen.findByRole('button', { name: 'Back-end' }));
      await userEvent.click(screen.getByRole('button', { name: 'All' }));
      expect(cards()).toEqual(['Classifier', 'Orders API', 'Billing API', 'Portfolio']);
      expect(screen.getByRole('button', { name: 'All' })).toHaveAttribute('aria-pressed', 'true');
    });

    it('PRJ-31 counts the cards visible under the current filter', async () => {
      await open('/projects');
      expect(await screen.findByText('4 projects')).toBeInTheDocument();
      await userEvent.click(screen.getByRole('button', { name: 'Back-end' }));
      expect(screen.getByText('2 projects')).toBeInTheDocument();
      await userEvent.click(screen.getByRole('button', { name: 'Full-stack' }));
      expect(screen.getByText('1 project')).toBeInTheDocument();
    });
  });

  it('PRJ-15 shows hero, filter bar, cards and final call in that order', async () => {
    apiReturns(aProject());
    await open('/projects');
    const card = await screen.findByRole('article');
    const sections = [
      screen.getByRole('heading', { level: 2, name: 'Projects' }),
      screen.getByRole('group', { name: 'Filter by category' }),
      card,
      screen.getByRole('heading', { name: 'Want to know more?' }),
    ];
    for (let i = 1; i < sections.length; i += 1) {
      const position = sections[i - 1].compareDocumentPosition(sections[i]);
      expect(position & Node.DOCUMENT_POSITION_FOLLOWING).toBeTruthy();
    }
  });

  it('PRJ-16 scrolls to the filter bar and cards from the hero button', async () => {
    const scrolledTo: Element[] = [];
    Element.prototype.scrollIntoView = function (this: Element) {
      scrolledTo.push(this);
    };
    apiReturns(aProject());
    await open('/projects');
    const card = await screen.findByRole('article');
    await userEvent.click(screen.getByRole('button', { name: 'View projects' }));
    expect(scrolledTo).toHaveLength(1);
    expect(scrolledTo[0]).toContainElement(screen.getByRole('group', { name: 'Filter by category' }));
    expect(scrolledTo[0]).toContainElement(card);
    expect(scrolledTo[0]).not.toContainElement(screen.getByRole('button', { name: 'View projects' }));
  });

  it('PRJ-26 shows the two final buttons disabled and without a destination', async () => {
    apiReturns(aProject());
    await open('/projects');
    await userEvent.click(await screen.findByRole('button', { name: 'POR' }));
    for (const name of ['Entrar em contato', 'Ver experiências']) {
      expect(screen.getByRole('button', { name })).toBeDisabled();
      expect(screen.queryByRole('link', { name })).not.toBeInTheDocument();
    }
  });

  it('PRJ-29 lays the cards in one column, two from 640px and three from 1024px', async () => {
    apiReturns(aProject());
    await open('/projects');
    // Tailwind: sm = 640px, lg = 1024px. The picture at 375px proves the layout itself.
    expect((await screen.findByRole('article')).parentElement).toHaveClass(
      'grid-cols-1', 'sm:grid-cols-2', 'lg:grid-cols-3',
    );
  });

  it('PRJ-32 the Project type declares the fields the API returns', () => {
    expectTypeOf<Project>().toEqualTypeOf<{
      id: number;
      titlePt: string;
      titleEn: string;
      descriptionPt: string;
      descriptionEn: string;
      technologies: string[];
      category: 'FULLSTACK' | 'BACKEND' | 'FRONTEND' | 'DATA_AI';
      status: 'IN_DEVELOPMENT' | 'COMPLETED' | 'ARCHIVED';
      year: number;
      imageUrl: string | null;
      repoUrl: string | null;
      demoUrl: string | null;
      videoUrl: string | null;
    }>();
    expect(Object.keys(aProject()).sort()).toEqual([
      'category', 'demoUrl', 'descriptionEn', 'descriptionPt', 'id', 'imageUrl',
      'repoUrl', 'status', 'technologies', 'titleEn', 'titlePt', 'videoUrl', 'year',
    ]);
  });
});
