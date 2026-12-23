import { useEffect, useState } from 'react';
import { getProjects } from '@/services/projectService';
import type { Project } from '@/types/Project';

/** Only feeds the links: while it loads, or if it fails, the names stay as plain text. */
export function usePortfolioProjects(): Project[] {
  const [projects, setProjects] = useState<Project[]>([]);

  useEffect(() => {
    getProjects().then(setProjects, () => {});
  }, []);

  return projects;
}
