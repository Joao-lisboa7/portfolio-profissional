import { useEffect, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { RefreshCw } from 'lucide-react';
import Navbar from '@/components/navbar/Navbar';
import { ProjectCard } from '@/components/projects/ProjectCard';
import { ProjectFilter, type CategoryOption } from '@/components/projects/ProjectFilter';
import { ProjectsCallToAction } from '@/components/projects/ProjectsCallToAction';
import { ProjectsHero } from '@/components/projects/ProjectsHero';
import { getProjects } from '@/services/projectService';
import type { Project, ProjectCategory } from '@/types/Project';
import './projects.css';

// A ordem em que as categorias aparecem no filtro.
const CATEGORIES: ProjectCategory[] = ['FULLSTACK', 'BACKEND', 'FRONTEND', 'DATA_AI'];

export default function Projects() {
  const { t } = useTranslation();
  const [status, setStatus] = useState<'loading' | 'error' | 'ready'>('loading');
  const [projects, setProjects] = useState<Project[]>([]);
  const [selected, setSelected] = useState<CategoryOption>('ALL');
  const listRef = useRef<HTMLElement>(null);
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

  const categories = CATEGORIES.filter((category) => projects.some((p) => p.category === category));
  const visible = projects.filter((p) => selected === 'ALL' || p.category === selected);

  return (
    <div className="projects-page">
      <Navbar title={t('projects.navTitle')} />
      <div className="projects-page__backdrop" aria-hidden="true" />

      <ProjectsHero onExplore={() => listRef.current?.scrollIntoView()} />

      <section ref={listRef} className="projects-page__list">
        {status === 'ready' && projects.length > 0 && (
          <div className="projects-page__filter">
            <ProjectFilter
              categories={categories}
              selected={selected}
              count={visible.length}
              onSelect={setSelected}
            />
          </div>
        )}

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
            <div className="grid grid-cols-1 gap-10 sm:grid-cols-2 lg:grid-cols-3">
              {visible.map((project) => (
                <ProjectCard key={project.id} project={project} />
              ))}
            </div>
          )}
        </div>
      </section>

      <ProjectsCallToAction />
    </div>
  );
}
