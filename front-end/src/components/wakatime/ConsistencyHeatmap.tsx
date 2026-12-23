import { useLayoutEffect, useRef, type CSSProperties } from 'react';
import { useTranslation } from 'react-i18next';
import type { Statistics } from '@/types/Wakatime';
import { ChartData } from './ChartData';
import { EmptyMessage } from './EmptyMessage';
import { formatCalendarDate, formatDuration, parseCalendarDate } from './format';

/** Level 0 is a day without activity; 1 to 4 are quarters of the busiest day shown. */
function levelOf(seconds: number, max: number): number {
  return seconds > 0 ? Math.min(4, Math.ceil((seconds / max) * 4)) : 0;
}

export function ConsistencyHeatmap({ daily, overview }: Pick<Statistics, 'daily' | 'overview'>) {
  const { t, i18n } = useTranslation();
  const date = (value: Date, options: Intl.DateTimeFormatOptions) =>
    formatCalendarDate(value, i18n.language, options);

  // A narrow window opens the calendar on the most recent week, not on the oldest.
  const scroller = useRef<HTMLDivElement>(null);
  useLayoutEffect(() => {
    const element = scroller.current;
    if (element) element.scrollLeft = element.scrollWidth;
  }, [daily]);

  const max = Math.max(0, ...daily.map((day) => day.totalSeconds));
  const days = daily.map((day) => ({ ...day, at: parseCalendarDate(day.date) }));
  // Columns are Sunday-to-Saturday weeks, so the first one may start with blanks.
  const lead = days[0]?.at.getUTCDay() ?? 0;
  const slots = [...Array<null>(lead).fill(null), ...days];
  const weeks = Array.from({ length: Math.ceil(slots.length / 7) }, (_, i) =>
    slots.slice(i * 7, i * 7 + 7),
  );
  // A month is named over the week that holds its first day, and over the first week
  // only when the next label is far enough not to collide with it.
  const months = weeks.map((week) => {
    const first = week.find((day) => day?.at.getUTCDate() === 1);
    return first ? date(first.at, { month: 'short' }) : '';
  });
  if (days.length > 0 && months.slice(0, 3).every((label) => !label)) {
    months[0] = date(days[0].at, { month: 'short' });
  }
  // 2023-01-01 was a Sunday.
  const weekdays = Array.from({ length: 7 }, (_, i) =>
    i % 2 === 1 ? date(new Date(Date.UTC(2023, 0, 1 + i)), { weekday: 'short' }) : '',
  );

  // Few weeks leave room for bigger cells; a year keeps the small ones to fit a desktop.
  const cellSize = weeks.length <= 8 ? 28 : weeks.length <= 20 ? 20 : 12;

  const title = t('statistics.heatmapHeading');

  return (
    <section className="statistics-panel" aria-label={title}>
      <h2 className="font-cinzel text-xl text-zinc-100 font-semibold tracking-wide mb-3">{title}</h2>

      <ul className="flex flex-wrap gap-x-6 gap-y-1 text-sm text-zinc-300 mb-4">
        <li>
          {t('statistics.activeDaysCounter', {
            active: overview.activeDays,
            total: overview.totalDays,
          })}
        </li>
        <li>{t('statistics.currentStreak', { count: overview.currentStreak })}</li>
        <li>{t('statistics.longestStreak', { count: overview.longestStreak })}</li>
      </ul>

      {max === 0 ? (
        <EmptyMessage>{t('statistics.noActivity')}</EmptyMessage>
      ) : (
        <>
          {daily.length < overview.totalDays && (
            <p className="text-zinc-500 text-xs mb-3">
              {t('statistics.heatmapWindow', { days: daily.length })}
            </p>
          )}

          <div ref={scroller} className="heatmap__scroll" tabIndex={0} role="group" aria-label={t('statistics.heatmapLabel')}>
            <div
              className="heatmap"
              style={{ '--heat-cell': `${cellSize}px` } as CSSProperties}
              aria-hidden="true"
            >
              <div className="heatmap__weekdays">
                <span />
                {weekdays.map((label, i) => (
                  <span key={i}>{label}</span>
                ))}
              </div>
              {weeks.map((week, i) => (
                <div key={i} className="heatmap__week">
                  <span className="heatmap__month">{months[i]}</span>
                  {week.map((day, j) =>
                    day ? (
                      <span
                        key={day.date}
                        className="heatmap__cell"
                        data-date={day.date}
                        data-level={levelOf(day.totalSeconds, max)}
                        title={`${date(day.at, { dateStyle: 'medium' })}: ${formatDuration(day.totalSeconds, t)}`}
                      />
                    ) : (
                      <span key={`blank-${j}`} />
                    ),
                  )}
                </div>
              ))}
            </div>
          </div>

          <div className="flex items-center justify-end gap-1 mt-3 mb-2 text-xs text-zinc-500">
            <span className="mr-1">{t('statistics.less')}</span>
            {[0, 1, 2, 3, 4].map((level) => (
              <span key={level} className="heatmap__cell" data-level={level} aria-hidden="true" />
            ))}
            <span className="ml-1">{t('statistics.more')}</span>
          </div>

          <ChartData
            title={title}
            columns={[t('statistics.date'), t('statistics.total')]}
            rows={days.map((day) => ({
              key: day.date,
              cells: [date(day.at, { dateStyle: 'medium' }), formatDuration(day.totalSeconds, t)],
            }))}
          />
        </>
      )}
    </section>
  );
}
