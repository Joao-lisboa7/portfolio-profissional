import { act, render, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { aProject } from '@/test/projects';
import { ProjectCard } from './ProjectCard';
import { youtubeId } from './youtube';

let setVisible: (visible: boolean) => void;
let reducedMotion = false;

beforeEach(() => {
  reducedMotion = false;
  vi.stubGlobal(
    'IntersectionObserver',
    class {
      constructor(callback: (entries: { isIntersecting: boolean }[]) => void) {
        setVisible = (visible) => act(() => callback([{ isIntersecting: visible }]));
      }
      observe() {}
      disconnect() {}
    },
  );
  vi.stubGlobal('matchMedia', () => ({ matches: reducedMotion }));
  // jsdom has no top layer: open and close only toggle the attribute and the event.
  HTMLDialogElement.prototype.showModal = function () {
    this.open = true;
  };
  HTMLDialogElement.prototype.close = function () {
    this.open = false;
    this.dispatchEvent(new Event('close'));
  };
});
afterEach(() => vi.unstubAllGlobals());

function renderVideo(overrides = {}) {
  render(<ProjectCard project={aProject({ videoUrl: 'https://youtu.be/dQw4w9WgXcQ', ...overrides })} />);
  return screen.getByRole('article');
}
const preview = (card: HTMLElement) => card.querySelector<HTMLIFrameElement>('iframe.project-video__preview');
const playButton = () => screen.getByRole('button', { name: 'Play video: Telemetry Dashboard' });

describe('project video', () => {
  it.each([
    'https://www.youtube.com/watch?v=dQw4w9WgXcQ',
    'https://www.youtube.com/watch?list=PL1&v=dQw4w9WgXcQ&t=5s',
    'https://youtu.be/dQw4w9WgXcQ?si=abc',
    'https://youtube.com/shorts/dQw4w9WgXcQ',
  ])('PRJ-34 finds the video in %s', (url) => {
    expect(youtubeId(url)).toBe('dQw4w9WgXcQ');
  });

  it('PRJ-34 plays the preview muted and in a loop only while the card is on screen', () => {
    const card = renderVideo();
    expect(preview(card)).toBeNull();
    setVisible(true);
    const url = new URL(preview(card)!.src);
    expect(url.pathname).toBe('/embed/dQw4w9WgXcQ');
    expect(Object.fromEntries(url.searchParams)).toMatchObject({
      autoplay: '1', mute: '1', loop: '1', playlist: 'dQw4w9WgXcQ',
    });
    setVisible(false);
    expect(preview(card)).toBeNull();
  });

  it('PRJ-35 uses the project image as the cover, or the YouTube thumbnail without one', () => {
    const { unmount } = render(
      <ProjectCard project={aProject({ videoUrl: 'https://youtu.be/dQw4w9WgXcQ', imageUrl: '/projects/a.png' })} />,
    );
    expect(document.querySelector('img')).toHaveAttribute('src', '/projects/a.png');
    unmount();
    renderVideo();
    expect(document.querySelector('img')).toHaveAttribute('src', 'https://i.ytimg.com/vi/dQw4w9WgXcQ/hqdefault.jpg');
  });

  it('PRJ-36 expands the video with sound and controls when the preview is clicked', async () => {
    renderVideo();
    setVisible(true);
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
    await userEvent.click(playButton());
    const player = within(screen.getByRole('dialog', { name: 'Telemetry Dashboard' })).getByTitle('Telemetry Dashboard');
    const url = new URL((player as HTMLIFrameElement).src);
    expect(url.pathname).toBe('/embed/dQw4w9WgXcQ');
    expect(url.searchParams.get('autoplay')).toBe('1');
    expect(url.searchParams.has('mute')).toBe(false);
    expect(url.searchParams.has('controls')).toBe(false);
  });

  it('PRJ-37 closes the expanded video from the button and from outside the player', async () => {
    renderVideo();
    await userEvent.click(playButton());
    await userEvent.click(screen.getByRole('button', { name: 'Close video' }));
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
    expect(screen.queryByTitle('Telemetry Dashboard')).not.toBeInTheDocument();
    await userEvent.click(playButton());
    await userEvent.click(screen.getByRole('dialog'));
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
  });

  it('PRJ-38 keeps the preview still for visitors who ask for reduced motion', async () => {
    reducedMotion = true;
    const card = renderVideo();
    expect(preview(card)).toBeNull();
    await userEvent.click(playButton());
    expect(screen.getByRole('dialog')).toBeInTheDocument();
  });

  it('PRJ-34 shows no play button on a project without a video', () => {
    render(<ProjectCard project={aProject()} />);
    expect(screen.queryByRole('button')).not.toBeInTheDocument();
  });
});
