import { useState, useEffect, useCallback } from 'react';
import type { OverviewSummaryResponse } from '../types/dashboard';
import { fetchOverviewSummary } from '../services/dashboardService';

export function useDashboardSummary(period: 'weekly' | 'monthly' | 'all' = 'all') {
  const [data, setData] = useState<OverviewSummaryResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const loadData = useCallback(async () => {
    try {
      setLoading(true);
      setError(null);
      const res = await fetchOverviewSummary({ period });
      setData(res);
    } catch (err: any) {
      setError(err?.message || 'Failed to load overview summary');
    } finally {
      setLoading(false);
    }
  }, [period]);

  useEffect(() => {
    loadData();
  }, [loadData]);

  return { data, loading, error, refetch: loadData };
}
