import { Monitor } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import type { Statistics } from '@/types/Wakatime';
import { UsageList } from './UsageList';

export function EnvironmentCard({ environment }: Pick<Statistics, 'environment'>) {
  const { t } = useTranslation();
  const title = t('statistics.environments');
  const groups = [
    { label: t('statistics.editors'), items: environment.editors, empty: t('statistics.noEditors') },
    {
      label: t('statistics.operatingSystems'),
      items: environment.operatingSystems,
      empty: t('statistics.noOS'),
    },
  ];

  return (
    <section className="statistics-panel" aria-label={title}>
      <div className="flex items-center gap-3 mb-5">
        <Monitor size={18} className="text-amber-500" aria-hidden="true" />
        <h2 className="font-cinzel text-lg text-zinc-100 font-semibold tracking-wide">{title}</h2>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-x-8 gap-y-5">
        {groups.map((group) => (
          <div key={group.label}>
            <h3 className="font-cinzel text-xs tracking-widest text-zinc-400 uppercase mb-1">
              {group.label}
            </h3>
            <UsageList items={group.items} emptyMessage={group.empty} />
          </div>
        ))}
      </div>
    </section>
  );
}
