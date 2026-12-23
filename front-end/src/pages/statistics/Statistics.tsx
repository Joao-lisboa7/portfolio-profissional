import { useTranslation } from 'react-i18next';
import Navbar from '@/components/navbar/Navbar';
import { DashboardSkeleton } from '@/components/wakatime/DashboardSkeleton';
import { LanguageBar } from '@/components/wakatime/LanguageBar';
import { RangeSelector } from '@/components/wakatime/RangeSelector';
import { StatCard } from '@/components/wakatime/StatCard';
import { UsageList } from '@/components/wakatime/UsageList';
import { formatDuration } from '@/components/wakatime/format';
import { useStatistics } from './useStatistics';
import { Clock, TrendingUp, Calendar, Code, FolderGit2, Lock, Monitor, RefreshCw } from 'lucide-react';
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
            {/* KPIs */}
            <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
              <StatCard
                icon={Clock}
                label={t('statistics.totalTime')}
                value={formatDuration(stats.overview.totalSeconds, t)}
                subtext={t('statistics.inPeriod')}
              />
              <StatCard
                icon={Calendar}
                label={t('statistics.dailyAverage')}
                value={formatDuration(stats.overview.dailyAverageSeconds, t)}
                subtext={t('statistics.perActiveDay')}
              />
              <StatCard
                icon={TrendingUp}
                label={t('statistics.activeDays')}
                value={String(stats.overview.activeDays)}
                subtext={stats.overview.topProject?.name ?? '—'}
              />
            </div>

            {/* AI-Assisted Engineering (condicional) */}
            {stats.ai.hasAiData && (
              <div className="statistics-panel">
                <h2 className="font-cinzel text-xl text-zinc-100 font-semibold tracking-wide mb-4">
                  {t('statistics.aiHeading')}
                </h2>
                {stats.ai.aiSharePercent !== null && (
                  <p className="text-zinc-400 text-sm mb-4">
                    {t('statistics.aiShare', { percent: stats.ai.aiSharePercent.toFixed(0) })}
                  </p>
                )}
                <div className="grid grid-cols-2 gap-4 text-sm">
                  <div>{t('statistics.aiLines', { lines: stats.ai.aiAdditions })}</div>
                  <div>{t('statistics.humanLines', { lines: stats.ai.humanAdditions })}</div>
                </div>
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