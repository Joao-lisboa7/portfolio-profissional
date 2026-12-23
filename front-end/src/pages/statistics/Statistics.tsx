import { useTranslation } from 'react-i18next';
import Navbar from '@/components/navbar/Navbar';
import { ActivityTimeline } from '@/components/wakatime/ActivityTimeline';
import { AiDonut } from '@/components/wakatime/AiDonut';
import { ConsistencyHeatmap } from '@/components/wakatime/ConsistencyHeatmap';
import { DashboardSkeleton } from '@/components/wakatime/DashboardSkeleton';
import { KpiCards } from '@/components/wakatime/KpiCards';
import { LanguageBar } from '@/components/wakatime/LanguageBar';
import { RangeSelector } from '@/components/wakatime/RangeSelector';
import { UsageList } from '@/components/wakatime/UsageList';
import { formatDuration } from '@/components/wakatime/format';
import { useStatistics } from './useStatistics';
import { Code, FolderGit2, Lock, Monitor, RefreshCw } from 'lucide-react';
import './statistics.css';

export default function Statistics() {
  const { t } = useTranslation();
  const { range, data: stats, isLoading, isError, selectRange, retry } = useStatistics();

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
            <KpiCards overview={stats.overview} ai={stats.ai} />

            <ConsistencyHeatmap daily={stats.daily} overview={stats.overview} />

            <ActivityTimeline range={stats.range} daily={stats.daily} monthly={stats.monthly} />

            {/* AI-Assisted Engineering (condicional) */}
            {stats.ai.hasAiData && (
              <div className="statistics-panel">
                <h2 className="font-cinzel text-xl text-zinc-100 font-semibold tracking-wide mb-4">
                  {t('statistics.aiHeading')}
                </h2>
                <AiDonut
                  aiLines={stats.ai.aiAdditions}
                  humanLines={stats.ai.humanAdditions}
                  aiPercent={stats.ai.aiSharePercent ?? 0}
                />
                <p className="text-zinc-300 text-sm mt-4">
                  {t('statistics.aiActiveDays', { days: stats.ai.aiActiveDays })}
                </p>
                <p className="text-zinc-500 text-xs mt-1">{t('statistics.aiNote')}</p>
                <ul className="mt-4 space-y-2">
                  {stats.ai.tools.map((tool) => (
                    <li key={tool.name} className="flex justify-between text-xs font-mono text-zinc-300">
                      <span>{tool.name}</span>
                      <span>{tool.percent.toFixed(0)}%</span>
                    </li>
                  ))}
                </ul>
              </div>
            )}

            {/* Stack Técnica */}
            <div className="statistics-panel">
              <div className="flex items-center gap-3 mb-5">
                <Code size={20} className="text-amber-500" />
                <h2 className="font-cinzel text-xl text-zinc-100 font-semibold tracking-wide">
                  {t('statistics.techStack')}
                </h2>
              </div>
              <div className="space-y-4">
                {stats.languages.map((lang, idx) => {
                  const name = lang.isOther ? t('statistics.other') : (lang.name ?? '');
                  return (
                    <LanguageBar
                      key={lang.isOther ? 'other' : name}
                      name={name}
                      percent={lang.percent}
                      text={formatDuration(lang.totalSeconds, t)}
                      rankIndex={idx}
                    />
                  );
                })}
              </div>
            </div>

            {/* Projetos & Entregas */}
            <div className="statistics-panel">
              <div className="flex items-center gap-3 mb-5">
                <FolderGit2 size={18} className="text-amber-500" />
                <h3 className="font-cinzel text-lg text-zinc-100 font-semibold tracking-wide">
                  {t('statistics.projects')}
                </h3>
              </div>
              <div>
                {stats.projects.length > 0 ? (
                  stats.projects.map((proj) => (
                    <div key={proj.isPrivate ? 'private' : `public-${proj.name}`} className="stat-list-row">
                      <span className="flex items-center gap-2 min-w-0 font-mono text-sm text-zinc-300 pr-4">
                        {proj.isPrivate && <Lock size={12} className="shrink-0" aria-hidden="true" />}
                        <span className="truncate">
                          {proj.isPrivate ? t('statistics.privateProjects') : proj.name}
                        </span>
                      </span>
                      <div className="flex items-center gap-2 text-xs font-mono text-zinc-400">
                        <span>{formatDuration(proj.totalSeconds, t)}</span>
                        <span className="text-zinc-600">•</span>
                        <span className="text-amber-500/90 font-semibold">{proj.percent.toFixed(0)}%</span>
                      </div>
                    </div>
                  ))
                ) : (
                  <p className="text-zinc-500 text-xs font-mono">
                    {t('statistics.noProjects')}
                  </p>
                )}
              </div>
            </div>

            {/* Consistência / Ambiente */}
            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div className="statistics-panel">
                <div className="flex items-center gap-3 mb-5">
                  <Monitor size={18} className="text-amber-500" />
                  <h3 className="font-cinzel text-lg text-zinc-100 font-semibold tracking-wide">
                    {t('statistics.environments')}
                  </h3>
                </div>
                <UsageList items={stats.environment.editors} emptyMessage={t('statistics.noEditors')} />
              </div>
              <div className="statistics-panel">
                <h3 className="font-cinzel text-lg text-zinc-100 font-semibold tracking-wide mb-5">
                  {t('statistics.operatingSystems')}
                </h3>
                <UsageList items={stats.environment.operatingSystems} emptyMessage={t('statistics.noOS')} />
              </div>
            </div>
          </div>
        )}
      </main>
    </div>
  );
}