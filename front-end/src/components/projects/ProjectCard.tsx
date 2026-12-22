import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { Box, ExternalLink, ScrollText } from 'lucide-react';
import { LuGithub } from 'react-icons/lu';
import type { Project } from '@/types/Project';
import './project-card.css';

export function ProjectCard({ project }: { project: Project }) {
  const { t, i18n } = useTranslation();
  const [imageFailed, setImageFailed] = useState(false);
  const isPt = i18n.language === 'pt';
  const title = isPt ? project.titlePt : project.titleEn;
  const description = isPt ? project.descriptionPt : project.descriptionEn;
  const inDevelopment = project.status === 'IN_DEVELOPMENT';

  return (
    <article className={`project-card ${inDevelopment ? 'project-card--in-development' : ''}`}>
      <div className="project-card__cover">
        {project.imageUrl && !imageFailed ? (
          <img
            src={project.imageUrl}
            alt=""
            loading="lazy"
            className="project-card__image"
            onError={() => setImageFailed(true)}
          />
        ) : (
          <div className="project-card__placeholder" />
        )}
        <span className="project-card__status">{t(`projects.status.${project.status}`)}</span>
        <h3 className="project-card__title">{title}</h3>
      </div>

      <div className="project-card__body">
        <div className="project-card__summary">
          <span className="project-card__icon" aria-hidden="true">
            <ScrollText size={18} strokeWidth={1.5} />
          </span>
          <p>{description}</p>
        </div>

        <ul className="project-card__technologies">
          {project.technologies.map((technology, index) => (
            <li key={index}>{technology}</li>
          ))}
        </ul>

        <footer className="project-card__footer">
          <span className="project-card__year">
            <Box size={14} strokeWidth={1.5} aria-hidden="true" />
            <span>{project.year}</span>
          </span>
          <span className="project-card__links">
            {project.repoUrl && (
              <a
                href={project.repoUrl}
                target="_blank"
                rel="noopener noreferrer"
                aria-label={t('projects.repository', { title })}
              >
                <LuGithub size={16} aria-hidden="true" />
              </a>
            )}
            {project.demoUrl && (
              <a
                href={project.demoUrl}
                target="_blank"
                rel="noopener noreferrer"
                aria-label={t('projects.demo', { title })}
              >
                <ExternalLink size={16} aria-hidden="true" />
              </a>
            )}
          </span>
        </footer>
      </div>
    </article>
  );
}
