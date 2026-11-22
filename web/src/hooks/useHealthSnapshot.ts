import { useState, useEffect, useCallback } from 'react';
import type { HealthSnapshotResponse } from '../types/dashboard';
import { fetchHealthSnapshot } from '../services/dashboardService';

export function useHealthSnapshot() {
  const [data, setData] = useState<HealthSnapshotResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const loadData = useCallback(async () => {
    try {
      setLoading(true);
      setError(null);
      const res = await fetchHealthSnapshot();
      setData(res);
    } catch (err: any) {
      setError(err?.message || 'Failed to load health snapshot');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadData();
  }, [loadData]);

  return { data, loading, error, refetch: loadData };
}
