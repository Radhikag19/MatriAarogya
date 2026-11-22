import { useState, useEffect, useCallback } from 'react';
import type { BenchmarkResponse, StatesResponse } from '../types/dashboard';
import { fetchBenchmarks, fetchAvailableStates } from '../services/benchmarkService';

export function useBenchmarks(selectedState: string = 'All India') {
  const [benchmarkData, setBenchmarkData] = useState<BenchmarkResponse | null>(null);
  const [statesData, setStatesData] = useState<StatesResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const loadData = useCallback(async () => {
    try {
      setLoading(true);
      setError(null);
      const [bm, st] = await Promise.all([
        fetchBenchmarks(selectedState),
        fetchAvailableStates()
      ]);
      setBenchmarkData(bm);
      setStatesData(st);
    } catch (err: any) {
      setError(err?.message || 'Failed to load benchmarks');
    } finally {
      setLoading(false);
    }
  }, [selectedState]);

  useEffect(() => {
    loadData();
  }, [loadData]);

  return { benchmarkData, statesData, loading, error, refetch: loadData };
}
