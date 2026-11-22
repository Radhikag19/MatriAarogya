import React, { useState } from 'react';
import {
  Users,
  AlertTriangle,
  Activity,
  RefreshCw,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useDashboardSummary } from '../hooks/useDashboardSummary';
import { useRiskSnapshot } from '../hooks/useRiskSnapshot';
import { useHealthSnapshot } from '../hooks/useHealthSnapshot';
import { useDashboardTrends } from '../hooks/useDashboardTrends';
import { usePriorityPatients } from '../hooks/usePriorityPatients';
import { useBenchmarks } from '../hooks/useBenchmarks';

import { KpiCard } from '../components/dashboard/KpiCard';
import { PriorityPatientsPreview } from '../components/dashboard/PriorityPatientsPreview';
import { MaternalCareSnapshot } from '../components/dashboard/MaternalCareSnapshot';
import { RiskDistribution } from '../components/dashboard/RiskDistribution';
import { ClinicalTrends } from '../components/dashboard/ClinicalTrends';
import { BenchmarkComparison } from '../components/dashboard/BenchmarkComparison';
import { ErrorState } from '../components/ui/ErrorState';

export const PHCOverviewPage: React.FC = () => {
  const { session } = useAuth();

  // Reporting period state for trends
  const [trendsPeriod, setTrendsPeriod] = useState<'weekly' | 'monthly'>('weekly');
  const [selectedState, setSelectedState] = useState<string>('All India');

  // Independent API queries
  const summary = useDashboardSummary('all');
  const risk = useRiskSnapshot();
  const health = useHealthSnapshot();
  const trends = useDashboardTrends(trendsPeriod, 8);
  const priority = usePriorityPatients(5);
  const benchmarks = useBenchmarks(selectedState);

  const [refreshing, setRefreshing] = useState(false);

  const handleRefreshAll = async () => {
    setRefreshing(true);
    await Promise.allSettled([
      summary.refetch(),
      risk.refetch(),
      health.refetch(),
      trends.refetch(),
      priority.refetch(),
      benchmarks.refetch(),
    ]);
    setRefreshing(false);
  };

  return (
    <div className="space-y-8 font-sans">
      {/* ── Page Header / Greeting ──────────────────────────────────────────── */}
      <section className="flex flex-col md:flex-row md:items-end justify-between gap-4 pb-2 border-b border-[#E3EAE7]">
        <div className="space-y-1">
          <div className="flex items-center gap-2">
            <span className="inline-flex w-2 h-2 rounded-full bg-[#668F78]" />
            <span className="text-xs font-mono uppercase tracking-widest text-[#66716D] font-medium">
              Primary Clinical Desk • Single PHC Cohort
            </span>
          </div>
          <h1 className="text-2xl sm:text-3xl font-semibold text-[#131e1b] tracking-tight">
            Greetings, {session?.name ? session.name : 'Medical Officer'}.
          </h1>
          <p className="text-sm text-[#66716D] max-w-2xl">
            An overview of maternal health monitoring, clinical risk indicators and patient-care activity across your registered PHC cohort.
          </p>
        </div>

        {/* Header Controls: Manual Refresh only, Register Intake excluded */}
        <div className="flex items-center gap-2.5 flex-wrap">
          <button
            onClick={handleRefreshAll}
            disabled={refreshing}
            className="h-[38px] px-3.5 rounded-lg bg-white hover:bg-[#F1F5F3] border border-[#CDD8D3] text-xs font-mono text-[#252B29] inline-flex items-center gap-1.5 transition-colors shadow-sm"
          >
            <RefreshCw className={`w-3.5 h-3.5 text-[#66716D] ${refreshing ? 'animate-spin' : ''}`} />
            <span>Refresh Feed</span>
          </button>
        </div>
      </section>

      {/* ── 1. KPI Summary Cards ────────────────────────────────────────────── */}
      <section>
        {summary.error ? (
          <ErrorState
            title="Overview Summary Failed"
            message={summary.error}
            onRetry={summary.refetch}
          />
        ) : (
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-5">
            {/* Card 1: Registered Patients */}
            <KpiCard
              title="Registered Maternal Patients"
              value={summary.data ? summary.data.total_registered_patients : '--'}
              subtitle="Database records in local PHC store"
              icon={<Users className="w-4 h-4" />}
              loading={summary.loading}
            />

            {/* Card 2: Requiring Clinical Attention */}
            <KpiCard
              title="Patients Requiring Attention"
              value={summary.data ? summary.data.patients_requiring_attention : '--'}
              icon={<AlertTriangle className="w-4 h-4 text-[#D5A34D]" />}
              tags={
                summary.data
                  ? [
                      { label: 'Emergency', count: summary.data.emergency_patient_count, variant: 'emergency' },
                      { label: 'Urgent', count: summary.data.urgent_patient_count, variant: 'urgent' },
                      { label: 'Timely', count: summary.data.timely_patient_count, variant: 'timely' },
                    ]
                  : undefined
              }
              loading={summary.loading}
            />

            {/* Card 3: Assessment Activity */}
            <KpiCard
              title="Total Qualifying Assessments"
              value={summary.data ? summary.data.assessment_count : '--'}
              subtitle="All evaluated multi-domain clinical encounters"
              icon={<Activity className="w-4 h-4 text-[#00695c]" />}
              loading={summary.loading}
            />
          </div>
        )}
      </section>

      {/* ── 2. Needs Attention Priority Preview ──────────────────────────────── */}
      <section>
        {priority.error ? (
          <ErrorState
            title="Priority Triage Feed Failed"
            message={priority.error}
            onRetry={priority.refetch}
          />
        ) : (
          <PriorityPatientsPreview
            patients={priority.data?.priority_patients || []}
            totalCount={priority.data?.total_priority_count || 0}
            loading={priority.loading}
          />
        )}
      </section>

      {/* ── 3. Maternal Care Snapshot ────────────────────────────────────────── */}
      <section>
        {health.error ? (
          <ErrorState
            title="Health Snapshot Failed"
            message={health.error}
            onRetry={health.refetch}
          />
        ) : (
          <MaternalCareSnapshot
            health={health.data}
            risk={risk.data}
            loading={health.loading || risk.loading}
          />
        )}
      </section>

      {/* ── 4. Independent Risk Distributions ───────────────────────────────── */}
      <section>
        {risk.error ? (
          <ErrorState
            title="Risk Distributions Failed"
            message={risk.error}
            onRetry={risk.refetch}
          />
        ) : (
          <RiskDistribution
            riskData={risk.data}
            loading={risk.loading}
          />
        )}
      </section>

      {/* ── 5. Clinical Monitoring Trends ───────────────────────────────────── */}
      <section>
        {trends.error ? (
          <ErrorState
            title="Clinical Trends Failed"
            message={trends.error}
            onRetry={trends.refetch}
          />
        ) : (
          <ClinicalTrends
            trendsData={trends.data}
            period={trendsPeriod}
            onPeriodChange={setTrendsPeriod}
            loading={trends.loading}
          />
        )}
      </section>

      {/* ── 6. NFHS-5 Benchmark Comparison ──────────────────────────────────── */}
      <section>
        {benchmarks.error ? (
          <ErrorState
            title="Benchmarks Failed"
            message={benchmarks.error}
            onRetry={benchmarks.refetch}
          />
        ) : (
          <BenchmarkComparison
            benchmarkData={benchmarks.benchmarkData}
            statesData={benchmarks.statesData}
            selectedState={selectedState}
            onStateChange={setSelectedState}
            loading={benchmarks.loading}
          />
        )}
      </section>
    </div>
  );
};
