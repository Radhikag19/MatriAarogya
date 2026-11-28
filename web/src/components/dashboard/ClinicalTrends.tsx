import React, { useState } from 'react';
import type { TrendsResponse } from '../../types/dashboard';
import { Card } from '../ui/Card';
import { Skeleton } from '../ui/Skeleton';
import { EmptyState } from '../ui/EmptyState';

interface ClinicalTrendsProps {
  trendsData: TrendsResponse | null;
  period: 'weekly' | 'monthly';
  onPeriodChange: (p: 'weekly' | 'monthly') => void;
  loading?: boolean;
}

export const ClinicalTrends: React.FC<ClinicalTrendsProps> = ({
  trendsData,
  period,
  onPeriodChange,
  loading = false,
}) => {
  const [activeDomain, setActiveDomain] = useState<'all' | 'physical' | 'contextual' | 'mental'>('all');

  if (loading || !trendsData) {
    return (
      <Card className="mb-8">
        <div className="flex justify-between items-center mb-4">
          <Skeleton className="h-5 w-48" />
          <Skeleton className="h-8 w-32" />
        </div>
        <Skeleton className="h-64 w-full" />
      </Card>
    );
  }

  const buckets = trendsData.buckets || [];

  if (buckets.length === 0) {
    return (
      <Card className="mb-8">
        <EmptyState
          title="No Trend History Found"
          message="No historical assessment or risk records found for the selected reporting interval."
        />
      </Card>
    );
  }

  // Find max value for chart scaling
  const maxVolume = Math.max(
    ...buckets.map((b) => Math.max(b.qualifying_assessments_count, b.distinct_patients_flagged)),
    10
  );

  return (
    <Card className="mb-8 bg-white border border-[#E3EAE7]">
      {/* Header with Period Tabs */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3 mb-6">
        <div>
          <h3 className="text-sm font-semibold text-[#131e1b] tracking-tight">
            Clinical Monitoring Trends
          </h3>
          <p className="text-xs text-[#66716D]">
            Qualifying assessment volume contrasted against distinct patients flagged with elevated risk
          </p>
        </div>

        {/* Period Selector Toggle */}
        <div className="flex items-center gap-2">
          <div className="inline-flex p-1 bg-[#F5F7F6] rounded-lg border border-[#E3EAE7]">
            <button
              onClick={() => onPeriodChange('weekly')}
              className={`px-3 py-1 text-xs font-mono rounded-md transition-colors ${
                period === 'weekly'
                  ? 'bg-white text-[#00695c] font-semibold shadow-sm border border-[#E3EAE7]'
                  : 'text-[#66716D] hover:text-[#252B29]'
              }`}
            >
              Weekly
            </button>
            <button
              onClick={() => onPeriodChange('monthly')}
              className={`px-3 py-1 text-xs font-mono rounded-md transition-colors ${
                period === 'monthly'
                  ? 'bg-white text-[#00695c] font-semibold shadow-sm border border-[#E3EAE7]'
                  : 'text-[#66716D] hover:text-[#252B29]'
              }`}
            >
              Monthly
            </button>
          </div>
        </div>
      </div>

      {/* Domain Sub-filters & Legend */}
      <div className="flex flex-wrap items-center justify-between gap-4 pb-4 mb-6 border-b border-[#E3EAE7] text-xs">
        <div className="flex items-center gap-4">
          <div className="flex items-center gap-2">
            <span className="w-3 h-3 rounded-sm bg-[#00695c]" />
            <span className="text-[#3e4946] font-medium">Qualifying Assessments</span>
          </div>
          <div className="flex items-center gap-2">
            <span className="w-3 h-3 rounded-sm bg-[#C66D6D]" />
            <span className="text-[#3e4946] font-medium">Flagged Patients</span>
          </div>
        </div>

        <div className="flex items-center gap-1.5 font-mono text-[11px]">
          <span className="text-[#87918D]">View Breakdown:</span>
          {(['all', 'physical', 'contextual', 'mental'] as const).map((dom) => (
            <button
              key={dom}
              onClick={() => setActiveDomain(dom)}
              className={`px-2 py-0.5 rounded border transition-colors ${
                activeDomain === dom
                  ? 'bg-[#E6F1EF] text-[#004f45] border-[#b4e0c6] font-semibold'
                  : 'bg-[#F5F7F6] text-[#66716D] border-[#E3EAE7] hover:bg-[#F1F5F3]'
              }`}
            >
              {dom.toUpperCase()}
            </button>
          ))}
        </div>
      </div>

      {/* SVG / Bar Chart Representation */}
      <div className="pt-2 pb-2">
        <div className="grid grid-cols-2 sm:grid-cols-4 md:grid-cols-8 gap-3 items-end h-56 pt-6 px-2">
          {buckets.map((b, idx) => {
            const assessHeight = Math.round((b.qualifying_assessments_count / maxVolume) * 160);
            
            // Domain breakdown selection
            const flaggedCount =
              activeDomain === 'all'
                ? b.distinct_patients_flagged
                : activeDomain === 'physical'
                ? b.domain_flags.physical_flagged
                : activeDomain === 'contextual'
                ? b.domain_flags.contextual_flagged
                : b.domain_flags.mental_health_flagged;

            const flaggedHeight = Math.round((flaggedCount / maxVolume) * 160);

            return (
              <div key={idx} className="flex flex-col items-center h-full justify-end group relative">
                {/* Tooltip Hover Pill */}
                <div className="absolute -top-10 opacity-0 group-hover:opacity-100 transition-opacity pointer-events-none z-10 bg-[#131e1b] text-white text-[10px] font-mono px-2 py-1 rounded shadow-lg whitespace-nowrap">
                  Assessments: {b.qualifying_assessments_count} | Flagged: {flaggedCount}
                </div>

                {/* Bars */}
                <div className="flex items-end gap-1.5 h-44 w-full justify-center">
                  <div
                    className="w-4 sm:w-5 bg-[#00695c] hover:bg-[#00574D] rounded-t transition-all"
                    style={{ height: `${Math.max(assessHeight, 4)}px` }}
                    title={`Assessments: ${b.qualifying_assessments_count}`}
                  />
                  <div
                    className="w-4 sm:w-5 bg-[#C66D6D] hover:bg-[#ba1a1a] rounded-t transition-all"
                    style={{ height: `${Math.max(flaggedHeight, 4)}px` }}
                    title={`Flagged Patients: ${flaggedCount}`}
                  />
                </div>

                {/* X-axis Label */}
                <div className="mt-2 text-center">
                  <span className="block text-[11px] font-mono text-[#66716D] font-medium truncate max-w-[70px]">
                    {b.period_label}
                  </span>
                  <span className="block text-[9px] font-mono text-[#87918D]">
                    {b.start_date.substring(5)}
                  </span>
                </div>
              </div>
            );
          })}
        </div>
      </div>

      <div className="pt-3 mt-2 border-t border-[#E3EAE7] flex flex-col sm:flex-row sm:items-center justify-between text-[11px] text-[#87918D] font-mono">
        <span>Chronological bucket interval: {period.toUpperCase()} • Ascending timeline</span>
        <span>Volume includes visits, nutrition assessments &amp; immunization records</span>
      </div>
    </Card>
  );
};
