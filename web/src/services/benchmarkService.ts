/**
 * benchmarkService.ts — Services calling FastAPI /analytics reference benchmarks.
 */
import { apiFetch } from './apiClient';
import type { BenchmarkResponse, StatesResponse } from '../types/dashboard';

export async function fetchBenchmarks(state: string = 'All India'): Promise<BenchmarkResponse> {
  const query = new URLSearchParams({ state });
  return apiFetch<BenchmarkResponse>(`/analytics/benchmarks?${query.toString()}`);
}

export async function fetchAvailableStates(): Promise<StatesResponse> {
  return apiFetch<StatesResponse>('/analytics/states');
}
