import { useTranslation } from 'react-i18next';
import type { Statistics } from '@/types/Wakatime';
import { EmptyMessage } from './EmptyMessage';

export function Frameworks({ frameworks }: Pick<Statistics, 'frameworks'>) {
  const { t } = useTranslation();
  const title = t('statistics.frameworks');

  return (
    <section className="statistics-panel" aria-label={title}>
      <h2 className="font-cinzel text-lg text-zinc-100 font-semibold tracking-wide mb-5">{title}</h2>

      {frameworks.length === 0 ? (
        <EmptyMessage>{t('statistics.noFrameworks')}</EmptyMessage>
      ) : (
        <ul className="grid grid-cols-1 sm:grid-cols-2 gap-x-8">
          {frameworks.map((framework) => (
            <li key={framework.name} className="stat-list-row">
              <span className="stat-list-row__name font-mono text-sm text-zinc-300">{framework.name}</span>
              <span className="stat-list-row__values text-xs font-mono text-zinc-400">
                {t('statistics.frameworkDays', { count: framework.days })}
              </span>
            </li>
          ))}
        </ul>
      )}
    </section>
  );
}
