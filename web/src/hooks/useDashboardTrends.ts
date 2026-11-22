import { useState, useEffect, useCallback } from 'react';
import type { TrendsResponse } from '../types/dashboard';
import { fetchRecentTrends } from '../services/dashboardService';

export function useDashboardTrends(period: 'weekly' | 'monthly' = 'weekly', limit: number = 8) {
  const [data, setData] = useState<TrendsResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const loadData = useCallback(async () => {
    try {
      setLoading(true);
      setError(null);
      const res = await fetchRecentTrends({ period, limit });
      setData(res);
    } catch (err: any) {
      setError(err?.message || 'Failed to load clinical trends');
    } finally {
      setLoading(false);
    }
  }, [period, limit]);

  useEffect(() => {
    loadData();
  }, [loadData]);

  return { data, loading, error, refetch: loadData };
}
