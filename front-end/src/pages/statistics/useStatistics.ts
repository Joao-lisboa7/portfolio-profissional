import { useEffect, useState } from 'react';
import { getStatistics } from '@/services/wakatimeService';
import type { Statistics, StatisticsRange } from '@/types/Wakatime';

interface Request {
  range: StatisticsRange;
  attempt: number;
}

interface Result {
  request: Request;
  /** null when the request failed. */
  data: Statistics | null;
}

export function useStatistics() {
  const [request, setRequest] = useState<Request>({ range: 'last_30_days', attempt: 0 });
  const [result, setResult] = useState<Result | null>(null);

  useEffect(() => {
    let superseded = false;
    const settle = (data: Statistics | null) => {
      if (!superseded) setResult({ request, data });
    };
    getStatistics(request.range).then(settle, () => settle(null));
    return () => {
      superseded = true;
    };
  }, [request]);

  // Loading is derived: the stored result has to answer the current request.
  const current = result?.request === request ? result : null;

  return {
    range: request.range,
    data: current?.data ?? null,
    isLoading: current === null,
    isError: current !== null && current.data === null,
    selectRange: (range: StatisticsRange) => setRequest({ range, attempt: 0 }),
    retry: () => setRequest({ range: request.range, attempt: request.attempt + 1 }),
  };
}
