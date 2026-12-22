import { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';
import Navbar from '@/components/navbar/Navbar';
import { ProjectCard } from '@/components/projects/ProjectCard';
import { getProjects } from '@/services/projectService';
import type { Project } from '@/types/Project';
import './projects.css';

export default function Projects() {
  const { t } = useTranslation();
  const [status, setStatus] = useState<'loading' | 'ready'>('loading');
  const [projects, setProjects] = useState<Project[]>([]);

  useEffect(() => {
    let active = true;
    getProjects().then((data) => {
      if (!active) return;
      setProjects(data);
      setStatus('ready');
    });
    return () => {
      active = false;
    };
  }, []);

  return (
    <div className="projects-page">
      <Navbar title={t('projects.navTitle')} />
      <div className="projects-page__backdrop" aria-hidden="true" />

      <div className="projects-page__content">
        {status === 'loading' && (
          <p className="projects-page__message" role="status">
            {t('projects.loading')}
          </p>
        )}

        {status === 'ready' && (
          <div className="projects-grid">
            {projects.map((project) => (
              <ProjectCard key={project.id} project={project} />
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
