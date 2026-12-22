import { useTranslation } from 'react-i18next';
import { Zap } from 'lucide-react';
import './projects-call-to-action.css';

// Os destinos ainda não foram definidos (AD-011): os botões ficam desabilitados.
export function ProjectsCallToAction() {
  const { t } = useTranslation();

  return (
    <section className="projects-cta">
      <Zap size={48} strokeWidth={1.5} className="projects-cta__icon" aria-hidden="true" />
      <h2 className="projects-cta__title">{t('projects.cta.title')}</h2>
      <p className="projects-cta__text">{t('projects.cta.text')}</p>
      <div className="projects-cta__actions">
        <button type="button" disabled className="projects-button projects-button--primary">
          {t('projects.cta.contact')}
        </button>
        <button type="button" disabled className="projects-button projects-button--outline">
          {t('projects.cta.experience')}
        </button>
      </div>
    </section>
  );
}
