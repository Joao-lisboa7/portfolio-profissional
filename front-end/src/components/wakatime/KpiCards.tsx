import { Calendar, Clock, Sparkles, Target } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import type { Project } from '@/types/Project';
import type { Statistics } from '@/types/Wakatime';
import { ProjectName } from './ProjectName';
import { StatCard } from './StatCard';
import { formatDuration } from './format';

type KpiCardsProps = Pick<Statistics, 'overview' | 'ai'> & { projects: Project[] };

export function KpiCards({ overview, ai, projects }: KpiCardsProps) {
  const { t, i18n } = useTranslation();
  const number = (value: number) => value.toLocaleString(i18n.language);
  // Without added lines there is no share to show, which is not the same as 0%.
  const share = ai.hasAiData ? ai.aiSharePercent : null;
  const focus = overview.topProject;

  return (
    <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6">
      <StatCard
        icon={Clock}
        label={t('statistics.totalTime')}
        value={formatDuration(overview.totalSeconds, t)}
        subtext={t('statistics.activeDaysOfTotal', {
          active: overview.activeDays,
          total: overview.totalDays,
        })}
      />
      <StatCard
        icon={Calendar}
        label={t('statistics.dailyAverage')}
        value={formatDuration(overview.dailyAverageSeconds, t)}
        subtext={t('statistics.perActiveDay')}
      />
      <StatCard
        icon={Sparkles}
        label={t('statistics.aiShareLabel')}
        value={share === null ? t('statistics.unavailable') : `${share.toFixed(0)}%`}
        subtext={
          share === null
            ? t('statistics.noAddedLines')
            : t('statistics.linesComparison', {
                ai: number(ai.aiAdditions),
                human: number(ai.humanAdditions),
              })
        }
      />
      <StatCard
        icon={Target}
        label={t('statistics.focusProject')}
        value={
          focus ? (
            // Project names are long and have no spaces: a smaller size keeps them readable.
            <span className="block text-lg md:text-xl [overflow-wrap:anywhere]">
              <ProjectName name={focus.name} projects={projects} />
            </span>
          ) : (
            '—'
          )
        }
        subtext={focus ? formatDuration(focus.totalSeconds, t) : undefined}
      />
    </div>
  );
}
