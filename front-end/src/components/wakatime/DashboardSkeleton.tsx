import { useTranslation } from 'react-i18next';

const block = 'bg-zinc-800/50 animate-pulse rounded-sm';

/** Same blocks, in the same order and grid, as the loaded dashboard. */
export function DashboardSkeleton() {
  const { t } = useTranslation();

  return (
    <div className="space-y-10" role="status" aria-label={t('statistics.loading')}>
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6">
        {[0, 1, 2, 3].map((i) => (
          <div key={i} data-skeleton="kpi" className={`h-32 ${block}`} />
        ))}
      </div>
      <div data-skeleton="panel" className={`h-72 ${block}`} />
      <div data-skeleton="panel" className={`h-96 ${block}`} />
      <div data-skeleton="panel" className={`h-48 ${block}`} />
      <div data-skeleton="panel" className={`h-80 ${block}`} />
      <div data-skeleton="panel" className={`h-64 ${block}`} />
      <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
        <div data-skeleton="panel" className={`h-48 ${block}`} />
        <div data-skeleton="panel" className={`h-48 ${block}`} />
      </div>
    </div>
  );
}
