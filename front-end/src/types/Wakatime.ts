export type StatisticsRange = 'last_30_days' | 'last_year' | 'all_time';

export interface Slice {
  totalSeconds: number;
  percent: number;
}

export interface Bucket {
  totalSeconds: number;
  codingSeconds: number;
  aiCodingSeconds: number;
  otherSeconds: number;
}

export interface Statistics {
  range: StatisticsRange;
  updatedAt: string;
  isStale: boolean;
  isSyncing: boolean;
  overview: {
    totalSeconds: number;
    dailyAverageSeconds: number;
    activeDays: number;
    totalDays: number;
    currentStreak: number;
    longestStreak: number;
    topProject: (Slice & { name: string }) | null;
  };
  ai: {
    hasAiData: boolean;
    aiAdditions: number;
    humanAdditions: number;
    aiSharePercent: number | null;
    aiActiveDays: number;
    tools: { name: string; aiAdditions: number; percent: number }[];
  };
  languages: (Slice & { name: string | null; isOther: boolean })[];
  /** name is null on the private item and on the one that sums what does not fit. */
  projects: (Slice & { name: string | null; isPrivate: boolean; isOther: boolean })[];
  frameworks: { name: string; days: number }[];
  /** Heatmap window. */
  daily: ({ date: string } & Bucket)[];
  /** Empty for last_30_days. */
  monthly: ({ month: string } & Bucket)[];
  environment: {
    editors: (Slice & { name: string })[];
    operatingSystems: (Slice & { name: string })[];
  };
}
