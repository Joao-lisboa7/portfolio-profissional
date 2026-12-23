import { Code } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import type { Statistics } from '@/types/Wakatime';
import { EmptyMessage } from './EmptyMessage';
import { LanguageBar } from './LanguageBar';
import { formatDuration } from './format';

export function LanguagesPanel({ languages }: Pick<Statistics, 'languages'>) {
  const { t } = useTranslation();
  const title = t('statistics.techStack');

  return (
    <section className="statistics-panel" aria-label={title}>
      <div className="flex items-center gap-3 mb-5">
        <Code size={20} className="text-amber-500" aria-hidden="true" />
        <h2 className="font-cinzel text-xl text-zinc-100 font-semibold tracking-wide">{title}</h2>
      </div>

      {languages.length === 0 && <EmptyMessage>{t('statistics.noLanguages')}</EmptyMessage>}

      <div className="space-y-4">
        {languages.map((lang, index) => {
          const name = lang.isOther ? t('statistics.other') : (lang.name ?? '');
          return (
            <LanguageBar
              key={lang.isOther ? 'other' : name}
              name={name}
              percent={lang.percent}
              text={formatDuration(lang.totalSeconds, t)}
              rankIndex={index}
            />
          );
        })}
      </div>
    </section>
  );
}
