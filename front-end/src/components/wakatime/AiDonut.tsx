import { useTranslation } from 'react-i18next';
import { Pie, PieChart, Tooltip } from 'recharts';
import { ChartData } from './ChartData';
import { ChartContainer, ChartTooltipContent, type ChartConfig } from './chart';

interface AiDonutProps {
  aiLines: number;
  humanLines: number;
  /** Share of AI lines, 0 to 100. */
  aiPercent: number;
}

export function AiDonut({ aiLines, humanLines, aiPercent }: AiDonutProps) {
  const { t, i18n } = useTranslation();
  const number = (value: number) => value.toLocaleString(i18n.language);
  // Human is the complement, so the two rounded values always add up to 100.
  const rounded = Math.round(aiPercent);

  const config: ChartConfig = {
    ai: { label: t('statistics.legendAi'), color: 'var(--stat-ai)' },
    human: { label: t('statistics.legendHuman'), color: 'var(--stat-human)' },
  };
  const series = [
    { key: 'ai', lines: aiLines, percent: rounded },
    { key: 'human', lines: humanLines, percent: 100 - rounded },
  ];

  return (
    <>
      <div className="flex flex-col sm:flex-row items-center gap-6">
        <ChartContainer
          config={config}
          className="aspect-square w-48 shrink-0"
          initialDimension={{ width: 192, height: 192 }}
          role="img"
          aria-label={t('statistics.donutLabel')}
        >
          <PieChart>
            <Tooltip content={<ChartTooltipContent config={config} formatValue={number} />} />
            <Pie
              data={series.map((s) => ({ name: s.key, lines: s.lines, fill: `var(--color-${s.key})` }))}
              dataKey="lines"
              nameKey="name"
              innerRadius="64%"
              outerRadius="100%"
              startAngle={90}
              endAngle={-270}
              stroke="var(--stat-surface)"
              strokeWidth={2}
              isAnimationActive={false}
            />
          </PieChart>
        </ChartContainer>

        <ul className="space-y-2 text-sm">
          {series.map((s) => (
            <li key={s.key} className="flex items-center gap-2">
              <span
                className="size-3 rounded-[2px] shrink-0"
                style={{ background: config[s.key].color }}
                aria-hidden="true"
              />
              <span className="text-zinc-200">{config[s.key].label}</span>
              <span className="font-mono text-zinc-400">
                {t('statistics.legendValue', { lines: number(s.lines), percent: s.percent })}
              </span>
            </li>
          ))}
        </ul>
      </div>
      <ChartData
        title={t('statistics.donutLabel')}
        columns={[t('statistics.author'), t('statistics.lines'), t('statistics.share')]}
        rows={series.map((s) => ({
          key: s.key,
          cells: [String(config[s.key].label), number(s.lines), `${s.percent}%`],
        }))}
      />
    </>
  );
}
