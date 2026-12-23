import type { Statistics, StatisticsRange } from '@/types/Wakatime';

const API_BASE_URL = 'http://localhost:8080/api/wakatime';

export async function getStatistics(range: StatisticsRange): Promise<Statistics> {
  const response = await fetch(`${API_BASE_URL}?range=${encodeURIComponent(range)}`);
  if (!response.ok) {
    throw new Error(`GET /api/wakatime failed (${response.status})`);
  }
  return response.json() as Promise<Statistics>;
}
