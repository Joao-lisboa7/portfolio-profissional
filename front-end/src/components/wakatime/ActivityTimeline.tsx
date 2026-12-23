import { useTranslation } from 'react-i18next';
import { Bar, BarChart, CartesianGrid, Tooltip, XAxis, YAxis } from 'recharts';
import type { Bucket, Statistics } from '@/types/Wakatime';
import { ChartContainer, ChartTooltipContent, type ChartConfig } from './chart';
import { ChartData } from './ChartData';
import { EmptyMessage } from './EmptyMessage';
import { formatCalendarDate, formatDuration, parseCalendarDate } from './format';

const HOUR = 3600;
const STEPS_IN_HOURS = [0.5, 1, 2, 5, 10, 20, 25, 50, 100, 200, 250, 500];

/** At most five gridlines, on round numbers of hours, expressed in seconds. */
function hourTicks(maxSeconds: number): number[] {
  const maxHours = maxSeconds / HOUR;
  const step = STEPS_IN_HOURS.find((s) => maxHours / s <= 4) ?? Math.ceil(maxHours / 4);
  const count = Math.max(1, Math.ceil(maxHours / step));
  return Array.from({ length: count + 1 }, (_, i) => i * step * HOUR);
}

export function ActivityTimeline({ range, daily, monthly }: Pick<Statistics, 'range' | 'daily' | 'monthly'>) {
  const { t, i18n } = useTranslation();
  const byDay = range === 'last_30_days';

  const points: (Bucket & { period: string })[] = byDay
    ? daily.map((point) => ({ ...point, period: point.date }))
    : monthly.map((point) => ({ ...point, period: point.month }));
  const label = (period: string, detailed: boolean) =>
    formatCalendarDate(
      parseCalendarDate(period),
      i18n.language,
      byDay
        ? detailed
          ? { dateStyle: 'medium' }
          : { day: '2-digit', month: '2-digit' }
        : { month: 'short', year: detailed ? 'numeric' : '2-digit' },
    );

  const config: ChartConfig = {
    codingSeconds: { label: t('statistics.coding'), color: 'var(--stat-coding)' },
    aiCodingSeconds: { label: t('statistics.aiCoding'), color: 'var(--stat-ai)' },
    otherSeconds: { label: t('statistics.otherTime'), color: 'var(--stat-other)' },
  };
  const keys = ['codingSeconds', 'aiCodingSeconds', 'otherSeconds'] as const;
  const max = Math.max(0, ...points.map((point) => point.totalSeconds));
  const ticks = hourTicks(max);
  const title = t(byDay ? 'statistics.timelineByDay' : 'statistics.timelineByMonth');

  return (
    <section className="statistics-panel" aria-label={title}>
      <h2 className="font-cinzel text-xl text-zinc-100 font-semibold tracking-wide mb-3">{title}</h2>

      {max === 0 ? (
        <EmptyMessage>{t('statistics.noTimeline')}</EmptyMessage>
      ) : (
        <>
          <ul className="flex flex-wrap gap-x-4 gap-y-1 text-xs text-zinc-300 mb-3">
            {keys.map((key) => (
              <li key={key} className="flex items-center gap-2">
                <span className="size-3 rounded-[2px]" style={{ background: config[key].color }} aria-hidden="true" />
                {config[key].label}
              </li>
            ))}
          </ul>

          <ChartContainer
            config={config}
            className="aspect-auto h-64 w-full mb-2"
            initialDimension={{ width: 600, height: 256 }}
            role="img"
            aria-label={title}
          >
            <BarChart data={points} margin={{ top: 8, right: 4, bottom: 0, left: 0 }} accessibilityLayer={false}>
              <CartesianGrid vertical={false} stroke="rgba(255,255,255,0.07)" />
              <XAxis
                dataKey="period"
                tickFormatter={(period: string) => label(period, false)}
                tick={{ fill: '#a1a1aa' }}
                tickLine={false}
                axisLine={{ stroke: 'rgba(255,255,255,0.15)' }}
                minTickGap={12}
              />
              <YAxis
                ticks={ticks}
                domain={[0, ticks[ticks.length - 1]]}
                tickFormatter={(seconds: number) =>
                  t('statistics.axisHours', { hours: (seconds / HOUR).toLocaleString(i18n.language) })
                }
                tick={{ fill: '#a1a1aa' }}
                tickLine={false}
                axisLine={false}
                width={48}
              />
              <Tooltip
                cursor={{ fill: 'rgba(255,255,255,0.05)' }}
                content={
                  <ChartTooltipContent
                    config={config}
                    formatValue={(seconds) => formatDuration(seconds, t)}
                    formatLabel={(period) => label(period, true)}
                  />
                }
              />
              {keys.map((key) => (
                <Bar
                  key={key}
                  dataKey={key}
                  stackId="time"
                  fill={`var(--color-${key})`}
                  stroke="var(--stat-surface)"
                  strokeWidth={1}
                  maxBarSize={24}
                  isAnimationActive={false}
                />
              ))}
            </BarChart>
          </ChartContainer>

          <ChartData
            title={title}
            columns={[
              t(byDay ? 'statistics.date' : 'statistics.month'),
              ...keys.map((key) => String(config[key].label)),
              t('statistics.total'),
            ]}
            rows={points.map((point) => ({
              key: point.period,
              cells: [
                label(point.period, true),
                ...keys.map((key) => formatDuration(point[key], t)),
                formatDuration(point.totalSeconds, t),
              ],
            }))}
          />
        </>
      )}
    </section>
  );
}
