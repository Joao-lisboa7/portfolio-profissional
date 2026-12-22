import { useTranslation } from 'react-i18next';
import { Funnel } from 'lucide-react';
import type { ProjectCategory } from '@/types/Project';
import './project-filter.css';

export type CategoryOption = ProjectCategory | 'ALL';

interface ProjectFilterProps {
  categories: ProjectCategory[];
  selected: CategoryOption;
  count: number;
  onSelect: (option: CategoryOption) => void;
}

export function ProjectFilter({ categories, selected, count, onSelect }: ProjectFilterProps) {
  const { t } = useTranslation();
  const options: CategoryOption[] = ['ALL', ...categories];

  return (
    <div className="project-filter">
      <Funnel size={16} strokeWidth={1.5} className="project-filter__icon" aria-hidden="true" />
      <div className="project-filter__options" role="group" aria-label={t('projects.filterLabel')}>
        {options.map((option) => (
          <button
            key={option}
            type="button"
            aria-pressed={option === selected}
            className="project-filter__option"
            onClick={() => onSelect(option)}
          >
            {t(`projects.category.${option}`)}
          </button>
        ))}
      </div>
      <p className="project-filter__count" aria-live="polite">
        {t('projects.count', { count })}
      </p>
    </div>
  );
}
