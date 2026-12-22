import type { Project } from '@/types/Project';

export const PROJECTS_URL = 'http://localhost:8080/api/projects';

/** A complete project; each test overrides only what it is about. */
export function aProject(overrides: Partial<Project> = {}): Project {
  return {
    id: 1,
    titlePt: 'Painel de Telemetria',
    titleEn: 'Telemetry Dashboard',
    descriptionPt: 'Acompanha máquinas em campo.',
    descriptionEn: 'Tracks machines in the field.',
    technologies: ['Java', 'React'],
    category: 'FULLSTACK',
    status: 'COMPLETED',
    year: 2025,
    imageUrl: null,
    repoUrl: null,
    demoUrl: null,
    videoUrl: null,
    ...overrides,
  };
}
