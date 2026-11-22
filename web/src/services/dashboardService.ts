/**
 * dashboardService.ts — Services calling FastAPI /dashboard/overview endpoints.
 */
import { apiFetch } from './apiClient';
import type {
  OverviewSummaryResponse,
  RiskSnapshotResponse,
  HealthSnapshotResponse,
  TrendsResponse,
  PriorityPatientsResponse,
} from '../types/dashboard';

export async function fetchOverviewSummary(params?: {
  start_date?: string;
  end_date?: string;
  period?: 'weekly' | 'monthly' | 'all';
}): Promise<OverviewSummaryResponse> {
  const query = new URLSearchParams();
  if (params?.start_date) query.append('start_date', params.start_date);
  if (params?.end_date) query.append('end_date', params.end_date);
  if (params?.period) query.append('period', params.period);

  const qs = query.toString();
  return apiFetch<OverviewSummaryResponse>(`/dashboard/overview/summary${qs ? `?${qs}` : ''}`);
}

export async function fetchRiskSnapshot(): Promise<RiskSnapshotResponse> {
  return apiFetch<RiskSnapshotResponse>('/dashboard/overview/risk-snapshot');
}

export async function fetchHealthSnapshot(): Promise<HealthSnapshotResponse> {
  return apiFetch<HealthSnapshotResponse>('/dashboard/overview/health-snapshot');
}

export async function fetchRecentTrends(params?: {
  period?: 'weekly' | 'monthly';
  limit?: number;
  start_date?: string;
  end_date?: string;
}): Promise<TrendsResponse> {
  const query = new URLSearchParams();
  query.append('period', params?.period || 'weekly');
  query.append('limit', String(params?.limit || 8));
  if (params?.start_date) query.append('start_date', params.start_date);
  if (params?.end_date) query.append('end_date', params.end_date);

  return apiFetch<TrendsResponse>(`/dashboard/overview/trends?${query.toString()}`);
}

export async function fetchPriorityPatients(params?: {
  limit?: number;
  status?: 'pending' | 'all';
}): Promise<PriorityPatientsResponse> {
  const query = new URLSearchParams();
  query.append('limit', String(params?.limit || 5));
  query.append('status', params?.status || 'pending');

  return apiFetch<PriorityPatientsResponse>(`/dashboard/overview/priority-patients?${query.toString()}`);
}
