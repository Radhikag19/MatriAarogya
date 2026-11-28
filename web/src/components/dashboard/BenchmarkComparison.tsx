import React from 'react';
import type { BenchmarkResponse, StatesResponse } from '../../types/dashboard';
import { Card } from '../ui/Card';
import { Skeleton } from '../ui/Skeleton';
import { BookOpen, ExternalLink, Info } from 'lucide-react';

interface BenchmarkComparisonProps {
  benchmarkData: BenchmarkResponse | null;
  statesData: StatesResponse | null;
  selectedState: string;
  onStateChange: (state: string) => void;
  loading?: boolean;
}

export const BenchmarkComparison: React.FC<BenchmarkComparisonProps> = ({
  benchmarkData,
  statesData,
  selectedState,
  onStateChange,
  loading = false,
}) => {
  if (loading || !benchmarkData) {
    return (
      <Card className="mb-8">
        <Skeleton className="h-5 w-56 mb-3" />
        <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-6 gap-4">
          <Skeleton className="h-28 w-full" />
          <Skeleton className="h-28 w-full" />
          <Skeleton className="h-28 w-full" />
          <Skeleton className="h-28 w-full" />
          <Skeleton className="h-28 w-full" />
          <Skeleton className="h-28 w-full" />
        </div>
      </Card>
    );
  }

  const { indicators, provenance } = benchmarkData;
  const states = statesData?.states || ['All India'];

  const benchmarkItems = [
    {
      title: 'Maternal Anemia',
      refPct: indicators.maternal_anemia_pct,
      desc: 'Hemoglobin < 11.0 g/dL in pregnant women',
      color: '#C66D6D',
    },
    {
      title: 'ANC 4+ Visits',
      refPct: indicators.anc_4_plus_visits_pct,
      desc: 'Completed minimum 4 antenatal checkups',
      color: '#00695c',
    },
    {
      title: 'Td Vaccination',
      refPct: indicators.td_coverage_pct,
      desc: 'Received 2 doses of Td or Td booster',
      color: '#2b6480',
    },
    {
      title: 'IFA 100+ Days',
      refPct: indicators.ifa_100_days_pct,
      desc: 'Iron-Folic Acid supplementation consumption',
      color: '#D5A34D',
    },
    {
      title: 'Institutional Births',
      refPct: indicators.institutional_delivery_pct,
      desc: 'Deliveries in healthcare facility',
      color: '#00695c',
    },
    {
      title: 'Postnatal Check 48h',
      refPct: indicators.postnatal_check_48h_pct,
      desc: 'Checkup within 2 days after delivery',
      color: '#254d39',
    },
  ];

  return (
    <Card className="mb-8 bg-white border border-[#E3EAE7]">
      {/* Header with State Selector */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3 mb-4">
        <div>
          <div className="flex items-center gap-2">
            <BookOpen className="w-4 h-4 text-[#00695c]" />
            <h3 className="text-sm font-semibold text-[#131e1b] tracking-tight">
              NFHS-5 Benchmark References ({provenance.collection_period})
            </h3>
          </div>
          <p className="text-xs text-[#66716D] mt-0.5">
            Authoritative maternal health reference indicators from MoHFW &amp; IIPS Mumbai
          </p>
        </div>

        {/* State Selection Dropdown */}
        <div className="flex items-center gap-2">
          {benchmarkData.state !== selectedState && selectedState !== 'All India' && (
            <span className="text-[10px] font-mono text-[#D5A34D] bg-[#fff3db] border border-[#ffe2a8] px-2 py-0.5 rounded">
              State benchmark data unavailable — fallback to All India
            </span>
          )}
          <label htmlFor="state-select" className="text-xs text-[#66716D] font-medium">
            Benchmark Region:
          </label>
          <select
            id="state-select"
            value={selectedState}
            onChange={(e) => onStateChange(e.target.value)}
            className="h-8 px-3 text-xs bg-white border border-[#CDD8D3] rounded-md font-mono text-[#252B29] focus:outline-none focus:ring-2 focus:ring-[#168477]"
          >
            {states.map((s) => (
              <option key={s} value={s}>
                {s}
              </option>
            ))}
          </select>
        </div>
      </div>

      {/* Benchmark Indicator Tiles */}
      <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-6 gap-3 mb-4">
        {benchmarkItems.map((item, idx) => (
          <div
            key={idx}
            className="p-3.5 rounded-lg bg-[#F5F7F6] border border-[#E3EAE7] flex flex-col justify-between"
          >
            <span className="text-xs font-medium text-[#66716D] block mb-1">
              {item.title}
            </span>
            <div className="my-1.5">
              <span className="font-mono text-2xl font-semibold text-[#252B29] leading-none">
                {item.refPct}%
              </span>
            </div>
            <span className="text-[10px] text-[#87918D] leading-tight block">
              {item.desc}
            </span>
          </div>
        ))}
      </div>

      {/* Provenance and Clinical Note */}
      <div className="pt-3 border-t border-[#E3EAE7] flex flex-col sm:flex-row sm:items-center justify-between gap-2 text-[11px] text-[#87918D]">
        <div className="flex items-center gap-1.5">
          <Info className="w-3.5 h-3.5 text-[#477E9B] flex-shrink-0" />
          <span>
            {provenance.agency} • Reference Period: {provenance.collection_period} • {provenance.known_limitations}
          </span>
        </div>
        {provenance.url && (
          <a
            href={provenance.url}
            target="_blank"
            rel="noopener noreferrer"
            className="inline-flex items-center gap-1 text-[#00695c] hover:underline flex-shrink-0"
          >
            <span>Factsheet</span>
            <ExternalLink className="w-3 h-3" />
          </a>
        )}
      </div>
    </Card>
  );
};
