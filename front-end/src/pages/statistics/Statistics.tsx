import { useTranslation } from 'react-i18next';
import Navbar from '@/components/navbar/Navbar';
import { ActivityTimeline } from '@/components/wakatime/ActivityTimeline';
import { AiPanel } from '@/components/wakatime/AiPanel';
import { ConsistencyHeatmap } from '@/components/wakatime/ConsistencyHeatmap';
import { DashboardSkeleton } from '@/components/wakatime/DashboardSkeleton';
import { EnvironmentCard } from '@/components/wakatime/EnvironmentCard';
import { Frameworks } from '@/components/wakatime/Frameworks';
import { KpiCards } from '@/components/wakatime/KpiCards';
import { LanguagesPanel } from '@/components/wakatime/LanguagesPanel';
import { ProjectsList } from '@/components/wakatime/ProjectsList';
import { RangeSelector } from '@/components/wakatime/RangeSelector';
import { usePortfolioProjects } from './usePortfolioProjects';
import { useStatistics } from './useStatistics';
import { RefreshCw } from 'lucide-react';
import './statistics.css';

export default function Statistics() {
  const { t, i18n } = useTranslation();
  const projects = usePortfolioProjects();
  const { range, data: stats, isLoading, isError, selectRange, retry } = useStatistics();

  // An instant, not a calendar date: shown in the visitor's own time zone.
  const updatedAt = (instant: string) =>
    new Intl.DateTimeFormat(i18n.language, { dateStyle: 'medium', timeStyle: 'short' }).format(
      new Date(instant),
    );

  return (
    <div className="statistics-page">
      <Navbar title={t('statistics.navTitle')} />
      <div className="statistics-page__backdrop" aria-hidden="true" />

      <main className="statistics-page__main">
        <header className="text-center mb-12 md:mb-16">
          <h1 className="font-cinzel text-3xl md:text-5xl text-zinc-100 font-bold tracking-wider mb-4">
            {t('statistics.heading')}
          </h1>
          <p className="max-w-2xl mx-auto text-zinc-400 text-sm md:text-base leading-relaxed">
            {t('statistics.subtitle')}
          </p>

          <RangeSelector value={range} onChange={selectRange} />
        </header>

        {isLoading && <DashboardSkeleton />}

        {isError && (
          <div className="max-w-xl mx-auto p-6 border border-red-900/40 bg-red-950/20 text-center rounded-sm">
            <p role="alert" className="text-red-400 text-sm font-sans mb-3">{t('statistics.error')}</p>
            <button
              type="button"
              onClick={retry}
              className="inline-flex items-center gap-2 text-xs font-cinzel text-amber-500 hover:text-amber-400 uppercase tracking-wider"
            >
              <RefreshCw size={14} aria-hidden="true" />
              {t('statistics.retry')}
            </button>
          </div>
        )}

        {stats && (
          <div className="space-y-10">
            {stats.isStale && <p role="status" className="statistics-notice">{t('statistics.stale')}</p>}
            {stats.isSyncing && <p role="status" className="statistics-notice">{t('statistics.syncing')}</p>}

            <KpiCards overview={stats.overview} ai={stats.ai} projects={projects} />

            <ConsistencyHeatmap daily={stats.daily} overview={stats.overview} />

            <ActivityTimeline range={stats.range} daily={stats.daily} monthly={stats.monthly} />

            <AiPanel ai={stats.ai} />

            <LanguagesPanel languages={stats.languages} />

            <ProjectsList items={stats.projects} projects={projects} />

            <Frameworks frameworks={stats.frameworks} />

            <EnvironmentCard environment={stats.environment} />

            <footer className="text-center text-zinc-500 text-xs font-mono">
              <time dateTime={stats.updatedAt}>
                {t('statistics.updatedAt', { date: updatedAt(stats.updatedAt) })}
              </time>
            </footer>
          </div>
        )}
      </main>
    </div>
  );
}