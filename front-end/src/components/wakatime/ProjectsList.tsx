import { FolderGit2, Lock } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import type { Project } from '@/types/Project';
import type { Statistics } from '@/types/Wakatime';
import { EmptyMessage } from './EmptyMessage';
import { ProjectName } from './ProjectName';
import { formatDuration } from './format';

interface ProjectsListProps {
  items: Statistics['projects'];
  /** Portfolio projects, for the links. */
  projects: Project[];
}

export function ProjectsList({ items, projects }: ProjectsListProps) {
  const { t } = useTranslation();
  const title = t('statistics.projects');

  return (
    <section className="statistics-panel" aria-label={title}>
      <div className="flex items-center gap-3 mb-5">
        <FolderGit2 size={18} className="text-amber-500" aria-hidden="true" />
        <h2 className="font-cinzel text-lg text-zinc-100 font-semibold tracking-wide">{title}</h2>
      </div>

      {items.length === 0 && <EmptyMessage>{t('statistics.noProjects')}</EmptyMessage>}

      {items.map((item) => (
        // The prefixes keep a project literally named "private" or "other" apart.
        <div
          key={item.isPrivate ? 'private' : item.isOther ? 'other' : `public-${item.name}`}
          className="stat-list-row"
        >
          <span className="stat-list-row__name flex items-center gap-2 font-mono text-sm text-zinc-300">
            {item.isPrivate && <Lock size={12} className="shrink-0" aria-hidden="true" />}
            <span className="min-w-0">
              {item.isPrivate ? (
                t('statistics.privateProjects')
              ) : item.isOther ? (
                t('statistics.otherProjects')
              ) : (
                <ProjectName name={item.name ?? ''} projects={projects} />
              )}
            </span>
          </span>
          <div className="stat-list-row__values flex items-center gap-2 text-xs font-mono text-zinc-400">
            <span>{formatDuration(item.totalSeconds, t)}</span>
            <span className="text-zinc-600">•</span>
            <span className="text-amber-500/90 font-semibold">{item.percent.toFixed(0)}%</span>
          </div>
        </div>
      ))}
    </section>
  );
}
