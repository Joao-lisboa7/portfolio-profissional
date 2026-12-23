import type { TFunction } from 'i18next';

export function formatDuration(seconds: number, t: TFunction): string {
  const totalMinutes = Math.floor(seconds / 60);
  const hours = Math.floor(totalMinutes / 60);
  const minutes = totalMinutes % 60;
  return hours > 0
    ? t('statistics.durationHours', { hours, minutes })
    : t('statistics.durationMinutes', { minutes });
}
