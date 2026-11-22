import { useState, useEffect, useCallback } from 'react';
import type { RiskSnapshotResponse } from '../types/dashboard';
import { fetchRiskSnapshot } from '../services/dashboardService';

export function useRiskSnapshot() {
  const [data, setData] = useState<RiskSnapshotResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const loadData = useCallback(async () => {
    try {
      setLoading(true);
      setError(null);
      const res = await fetchRiskSnapshot();
      setData(res);
    } catch (err: any) {
      setError(err?.message || 'Failed to load risk snapshot');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadData();
  }, [loadData]);

  return { data, loading, error, refetch: loadData };
}
