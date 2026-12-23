import type { TFunction } from 'i18next';

export function formatDuration(seconds: number, t: TFunction): string {
  const totalMinutes = Math.floor(seconds / 60);
  const hours = Math.floor(totalMinutes / 60);
  const minutes = totalMinutes % 60;
  return hours > 0
    ? t('statistics.durationHours', { hours, minutes })
    : t('statistics.durationMinutes', { minutes });
}

/**
 * API dates are calendar dates ("YYYY-MM-DD" or "YYYY-MM"). They are built and read in UTC
 * only, so the visitor's time zone can never move them to the previous day.
 */
export function parseCalendarDate(value: string): Date {
  const [year, month, day = 1] = value.split('-').map(Number);
  return new Date(Date.UTC(year, month - 1, day));
}

export function formatCalendarDate(
  date: Date,
  language: string,
  options: Intl.DateTimeFormatOptions,
): string {
  return new Intl.DateTimeFormat(language, { ...options, timeZone: 'UTC' }).format(date);
}
