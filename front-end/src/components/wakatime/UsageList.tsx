import { useTranslation } from 'react-i18next';
import { formatDuration } from './format';

interface UsageListProps {
  items: { name: string; totalSeconds: number; percent: number }[];
  emptyMessage: string;
}

export function UsageList({ items, emptyMessage }: UsageListProps) {
  const { t } = useTranslation();

  if (items.length === 0) {
    return <p className="text-zinc-500 text-xs font-mono">{emptyMessage}</p>;
  }

  return (
    <div>
      {items.map((item) => (
        <div key={item.name} className="stat-list-row">
          <span className="stat-list-row__name font-mono text-sm text-zinc-300">{item.name}</span>
          <div className="stat-list-row__values flex items-center gap-2 text-xs font-mono text-zinc-400">
            <span>{formatDuration(item.totalSeconds, t)}</span>
            <span className="text-zinc-600">•</span>
            <span className="text-amber-500/90 font-semibold">{item.percent.toFixed(0)}%</span>
          </div>
        </div>
      ))}
    </div>
  );
}
