import { useTranslation } from 'react-i18next';
import { ArrowRight, CodeXml, Database, Globe } from 'lucide-react';
import './projects-hero.css';

const STACK = ['Java · Spring Boot', 'React · TypeScript · Tailwind CSS', 'PostgreSQL · Supabase'];

export function ProjectsHero({ onExplore }: { onExplore: () => void }) {
  const { t } = useTranslation();

  return (
    <header className="projects-hero">
      <div>
        <p className="projects-hero__overline">{t('projects.hero.overline')}</p>
        <h2 className="projects-hero__title">{t('projects.navTitle')}</h2>
        <p className="projects-hero__description">{t('projects.hero.description')}</p>
        <button type="button" className="projects-button projects-button--primary" onClick={onExplore}>
          {t('projects.hero.explore')}
          <ArrowRight size={16} aria-hidden="true" />
        </button>
      </div>

      <div className="projects-panel">
        <p className="projects-panel__header">
          <span>{t('projects.hero.panelTitle')}</span>
          <span className="projects-panel__tag">[Full-stack]</span>
        </p>
        <ul className="projects-panel__lines">
          {STACK.map((line) => (
            <li key={line}>{line}</li>
          ))}
        </ul>
        <p className="projects-panel__note">{t('projects.hero.panelNote')}</p>
        <div className="projects-panel__icons" aria-hidden="true">
          <CodeXml size={22} strokeWidth={1.5} />
          <Database size={22} strokeWidth={1.5} />
          <Globe size={22} strokeWidth={1.5} />
        </div>
      </div>
    </header>
  );
}
