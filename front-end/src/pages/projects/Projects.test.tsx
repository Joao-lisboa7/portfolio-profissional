import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { delay, http, HttpResponse } from 'msw';
import { setupServer } from 'msw/node';
import { RouterProvider } from 'react-router';
import { afterAll, afterEach, beforeAll, describe, expect, expectTypeOf, it } from 'vitest';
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
    }>();
    expect(Object.keys(aProject()).sort()).toEqual([
      'category', 'demoUrl', 'descriptionEn', 'descriptionPt', 'id', 'imageUrl',
      'repoUrl', 'status', 'technologies', 'titleEn', 'titlePt', 'year',
    ]);
  });
});
