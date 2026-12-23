import { Link } from 'react-router';
import type { Project } from '@/types/Project';
import { matchProject } from './projectLinks';

/** A public project name, linked to its card on /projects when the portfolio has it. */
export function ProjectName({ name, projects }: { name: string; projects: Project[] }) {
  const id = matchProject(name, projects);

  if (id === null) return name;
  return (
    <Link to={`/projects#project-${id}`} className="project-link">
      {name}
    </Link>
  );
}
