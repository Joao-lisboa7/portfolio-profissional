import { useTranslation } from 'react-i18next';
import type { Project } from '@/types/Project';

export function ProjectCard({ project }: { project: Project }) {
  const { i18n } = useTranslation();
  const title = i18n.language === 'pt' ? project.titlePt : project.titleEn;

  return (
    <article className="project-card">
      <h2 className="project-card__title">{title}</h2>
    </article>
  );
}
