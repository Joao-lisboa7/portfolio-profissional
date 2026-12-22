import { fireEvent, render, screen, within } from '@testing-library/react';
import { describe, expect, it } from 'vitest';
import { aProject } from '@/test/projects';
import { ProjectCard } from './ProjectCard';

function renderCard(overrides: Parameters<typeof aProject>[0] = {}) {
  render(<ProjectCard project={aProject(overrides)} />);
  return screen.getByRole('article');
}

describe('project card', () => {
  it('PRJ-17 shows image, status, title, description, technologies in saved order and year', () => {
    const card = renderCard({
      imageUrl: '/projects/telemetry.png',
      status: 'ARCHIVED',
      technologies: ['Spring Boot', 'Java', 'React'],
      year: 2024,
    });
    expect(card.querySelector('img')).toHaveAttribute('src', '/projects/telemetry.png');
    expect(within(card).getByText('Archived')).toBeInTheDocument();
    expect(within(card).getByRole('heading', { name: 'Telemetry Dashboard' })).toBeInTheDocument();
    expect(within(card).getByText('Tracks machines in the field.')).toBeInTheDocument();
    expect(within(card).getAllByRole('listitem').map((li) => li.textContent)).toEqual([
      'Spring Boot', 'Java', 'React',
    ]);
    expect(within(card).getByText('2024')).toBeInTheDocument();
  });

  it.each([
    ['IN_DEVELOPMENT', 'In development'],
    ['COMPLETED', 'Completed'],
    ['ARCHIVED', 'Archived'],
  ] as const)('PRJ-17 shows the status %s once, as "%s"', (status, label) => {
    expect(within(renderCard({ status })).getAllByText(label)).toHaveLength(1);
  });

  it('PRJ-18 shows the default background when the project has no image', () => {
    const card = renderCard({ imageUrl: null });
    expect(card.querySelector('img')).toBeNull();
    expect(card.querySelector('.project-card__placeholder')).toBeInTheDocument();
  });

  it('PRJ-18 replaces an image that fails to load with the default background', () => {
    const card = renderCard({ imageUrl: 'https://example.com/gone.png' });
    expect(card.querySelector('.project-card__placeholder')).toBeNull();
    fireEvent.error(card.querySelector('img')!);
    expect(card.querySelector('img')).toBeNull();
    expect(card.querySelector('.project-card__placeholder')).toBeInTheDocument();
  });

  it('PRJ-27 gives the red border only to projects in development', () => {
    expect(renderCard({ status: 'IN_DEVELOPMENT' })).toHaveClass('project-card--in-development');
  });

  it.each(['COMPLETED', 'ARCHIVED'] as const)('PRJ-27 keeps the gold corners on a %s project', (status) => {
    expect(renderCard({ status })).not.toHaveClass('project-card--in-development');
  });

  it('PRJ-28 opens the repository and the demo in a new tab, naming the project', () => {
    renderCard({ repoUrl: 'https://github.com/joao/telemetry', demoUrl: 'https://telemetry.example.com' });
    const repo = screen.getByRole('link', { name: 'Repository: Telemetry Dashboard' });
    const demo = screen.getByRole('link', { name: 'Live site: Telemetry Dashboard' });
    expect(repo).toHaveAttribute('href', 'https://github.com/joao/telemetry');
    expect(demo).toHaveAttribute('href', 'https://telemetry.example.com');
    for (const link of [repo, demo]) {
      expect(link).toHaveAttribute('target', '_blank');
      expect(link).toHaveAttribute('rel', 'noopener noreferrer');
    }
  });

  it('PRJ-28 shows only the button whose link exists', () => {
    const { unmount } = render(<ProjectCard project={aProject({ repoUrl: 'https://github.com/joao/a' })} />);
    expect(screen.getAllByRole('link')).toHaveLength(1);
    expect(screen.getByRole('link')).toHaveAttribute('href', 'https://github.com/joao/a');
    unmount();
    const demoOnly = render(<ProjectCard project={aProject({ demoUrl: 'https://a.example.com' })} />);
    expect(screen.getAllByRole('link')).toHaveLength(1);
    expect(screen.getByRole('link')).toHaveAttribute('href', 'https://a.example.com');
    demoOnly.unmount();
    render(<ProjectCard project={aProject()} />);
    expect(screen.queryByRole('link')).not.toBeInTheDocument();
  });
});
