import { useTranslation } from 'react-i18next';
import type { StatisticsRange } from '@/types/Wakatime';

const OPTIONS: { value: StatisticsRange; label: string }[] = [
  { value: 'last_30_days', label: 'statistics.last30' },
  { value: 'last_year', label: 'statistics.lastYear' },
  { value: 'all_time', label: 'statistics.allTime' },
];

interface RangeSelectorProps {
  value: StatisticsRange;
  onChange: (range: StatisticsRange) => void;
}

export function RangeSelector({ value, onChange }: RangeSelectorProps) {
  const { t } = useTranslation();

  return (
    <div
      className="flex flex-wrap items-center justify-center gap-2 mt-8"
      role="radiogroup"
      aria-label={t('statistics.rangeLabel')}
    >
      {OPTIONS.map((option) => (
        <label key={option.value} className="range-option">
          <input
            type="radio"
            name="statistics-range"
            className="sr-only"
            value={option.value}
            checked={value === option.value}
            onChange={() => onChange(option.value)}
          />
          <span
            className={`range-btn ${value === option.value ? 'range-btn--active' : 'range-btn--inactive'}`}
          >
            {t(option.label)}
          </span>
        </label>
      ))}
    </div>
  );
}
