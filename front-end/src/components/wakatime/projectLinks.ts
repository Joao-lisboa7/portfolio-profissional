import type { Project } from '@/types/Project';

const repositoryName = (url: string) =>
  url.replace(/\/+$/, '').replace(/\.git$/i, '').split('/').pop() ?? '';

/**
 * The portfolio project a WakaTime project stands for: its name equals, ignoring case, the
 * repository name or one of the titles. Repositories are checked first.
 */
export function matchProject(name: string, projects: Project[]): number | null {
  const wanted = name.toLowerCase();
  const is = (candidate: string) => candidate.toLowerCase() === wanted;

  const match =
    projects.find((p) => p.repoUrl && is(repositoryName(p.repoUrl))) ??
    projects.find((p) => is(p.titlePt) || is(p.titleEn));

  return match?.id ?? null;
}
