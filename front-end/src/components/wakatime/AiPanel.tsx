import { useTranslation } from 'react-i18next';
import type { Statistics } from '@/types/Wakatime';
import { AiDonut } from './AiDonut';
import { EmptyMessage } from './EmptyMessage';

export function AiPanel({ ai }: Pick<Statistics, 'ai'>) {
  const { t } = useTranslation();
  const title = t('statistics.aiHeading');

  return (
    <section className="statistics-panel" aria-label={title}>
      <h2 className="font-cinzel text-xl text-zinc-100 font-semibold tracking-wide mb-4">{title}</h2>

      {ai.hasAiData ? (
        <>
          <AiDonut
            aiLines={ai.aiAdditions}
            humanLines={ai.humanAdditions}
            aiPercent={ai.aiSharePercent ?? 0}
          />
          <p className="text-zinc-300 text-sm mt-4">
            {t('statistics.aiActiveDays', { days: ai.aiActiveDays })}
          </p>
          <p className="text-zinc-500 text-xs mt-1">{t('statistics.aiNote')}</p>
        </>
      ) : (
        <EmptyMessage>{t('statistics.noAddedLines')}</EmptyMessage>
      )}

      <div className="mt-4">
        {ai.tools.length === 0 ? (
          <EmptyMessage>{t('statistics.noAiTools')}</EmptyMessage>
        ) : (
          <ul className="space-y-2">
            {ai.tools.map((tool) => (
              <li key={tool.name} className="flex justify-between text-xs font-mono text-zinc-300">
                <span>{tool.name}</span>
                <span>{tool.percent.toFixed(0)}%</span>
              </li>
            ))}
          </ul>
        )}
      </div>
    </section>
  );
}
