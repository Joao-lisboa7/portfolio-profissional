import { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { RefreshCw } from 'lucide-react';
import Navbar from '@/components/navbar/Navbar';
import { ProjectCard } from '@/components/projects/ProjectCard';
import { getProjects } from '@/services/projectService';
import type { Project } from '@/types/Project';
import './projects.css';

export default function Projects() {
  const { t } = useTranslation();
  const [status, setStatus] = useState<'loading' | 'error' | 'ready'>('loading');
  const [projects, setProjects] = useState<Project[]>([]);
  const [attempt, setAttempt] = useState(0);

  useEffect(() => {
    let active = true;
    getProjects()
      .then((data) => {
        if (!active) return;
        setProjects(data);
        setStatus('ready');
      })
      .catch(() => {
        if (active) setStatus('error');
      });
    return () => {
      active = false;
    };
  }, [attempt]);

  const retry = () => {
    setStatus('loading');
    setAttempt((current) => current + 1);
  };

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

        {status === 'error' && (
          <div className="projects-page__error" role="alert">
            <p>{t('projects.error')}</p>
            <button type="button" onClick={retry}>
              <RefreshCw size={14} aria-hidden="true" />
              {t('projects.retry')}
            </button>
          </div>
        )}

        {status === 'ready' && projects.length === 0 && (
          <p className="projects-page__message">{t('projects.empty')}</p>
        )}

        {status === 'ready' && projects.length > 0 && (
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
