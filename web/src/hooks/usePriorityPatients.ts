import { useState, useEffect, useCallback } from 'react';
import type { PriorityPatientsResponse } from '../types/dashboard';
import { fetchPriorityPatients } from '../services/dashboardService';

export function usePriorityPatients(limit: number = 5) {
  const [data, setData] = useState<PriorityPatientsResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const loadData = useCallback(async () => {
    try {
      setLoading(true);
      setError(null);
      const res = await fetchPriorityPatients({ limit, status: 'pending' });
      setData(res);
    } catch (err: any) {
      setError(err?.message || 'Failed to load priority patients');
    } finally {
      setLoading(false);
    }
  }, [limit]);

  useEffect(() => {
    loadData();
  }, [loadData]);

  return { data, loading, error, refetch: loadData };
}
