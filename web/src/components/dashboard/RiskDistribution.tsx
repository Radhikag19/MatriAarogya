import React from 'react';
import type { RiskSnapshotResponse, DomainRiskDistribution } from '../../types/dashboard';
import { Card } from '../ui/Card';
import { Skeleton } from '../ui/Skeleton';

interface RiskDistributionProps {
  riskData: RiskSnapshotResponse | null;
  loading?: boolean;
}

const CategoryBar: React.FC<{
  label: string;
  count: number;
  total: number;
  color: string;
}> = ({ label, count, total, color }) => {
  const pct = total > 0 ? ((count / total) * 100).toFixed(1) : '0.0';
  const widthPct = total > 0 ? Math.min(Math.round((count / total) * 100), 100) : 0;

  return (
    <div className="space-y-1">
      <div className="flex justify-between items-center text-xs">
        <span className="text-[#3e4946] font-medium">{label}</span>
        <span className="font-mono text-[#66716D]">
          {count} <span className="text-[#87918D]">({pct}%)</span>
        </span>
      </div>
      <div className="w-full h-2 rounded-full bg-[#F5F7F6] overflow-hidden">
        <div
          className="h-full rounded-full transition-all duration-300"
          style={{ width: `${widthPct}%`, backgroundColor: color }}
        />
      </div>
    </div>
  );
};

const formatCategoryLabel = (key: string): string => {
  const map: Record<string, string> = {
    high_risk: 'High Risk',
    low_risk: 'Low Risk',
    high: 'High Risk',
    moderate: 'Moderate Risk',
    low: 'Low Risk',
    severe: 'Severe (Score 20-27)',
    moderately_severe: 'Moderately Severe (15-19)',
    mild: 'Mild (Score 5-9)',
    minimal: 'Minimal (Score 0-4)',
  };
  return map[key.toLowerCase()] || key.replace(/_/g, ' ').replace(/\b\w/g, (c) => c.toUpperCase());
};

const DomainCard: React.FC<{
  title: string;
  subtitle: string;
  domain: DomainRiskDistribution;
  colorMap: Record<string, string>;
  totalPatients: number;
}> = ({ title, subtitle, domain, colorMap, totalPatients }) => {
  // Filter out any redundant 'missing' entry from categories to eliminate duplication
  const assessedEntries = Object.entries(domain.categories || {}).filter(
    ([cat]) => cat.toLowerCase() !== 'missing'
  );

  return (
    <Card className="flex flex-col justify-between bg-white border border-[#E3EAE7]">
      <div>
        <div className="flex items-start justify-between mb-1">
          <h4 className="text-sm font-semibold text-[#131e1b]">{title}</h4>
          <span className="text-[11px] font-mono px-2 py-0.5 rounded bg-[#F5F7F6] text-[#66716D] border border-[#E3EAE7]">
            {domain.total_assessed} Assessed ({totalPatients > 0 ? ((domain.total_assessed / totalPatients) * 100).toFixed(1) : 0}%)
          </span>
        </div>
        <p className="text-xs text-[#87918D] mb-4">{subtitle}</p>

        <div className="space-y-3">
          {/* Assessed risk categories */}
          {assessedEntries.map(([cat, count]) => {
            const formattedLabel = formatCategoryLabel(cat);
            const color = colorMap[cat.toLowerCase()] || colorMap[formattedLabel] || '#87918D';
            return (
              <CategoryBar
                key={cat}
                label={formattedLabel}
                count={count}
                total={totalPatients}
                color={color}
              />
            );
          })}

          {/* Exactly ONE missing/unassessed category per risk model */}
          {domain.total_missing > 0 && (
            <CategoryBar
              label="Unassessed / Missing"
              count={domain.total_missing}
              total={totalPatients}
              color="#CDD8D3"
            />
          )}
        </div>
      </div>

      <div className="pt-4 mt-4 border-t border-[#E3EAE7] flex justify-between items-center text-[11px] font-mono text-[#87918D]">
        <span>
          Highest Tier: {formatCategoryLabel(domain.highest_risk_category) || 'N/A'}
        </span>
        <span>Count: {domain.highest_risk_count}</span>
      </div>
    </Card>
  );
};

export const RiskDistribution: React.FC<RiskDistributionProps> = ({
  riskData,
  loading = false,
}) => {
  if (loading || !riskData) {
    return (
      <div className="mb-8">
        <Skeleton className="h-5 w-48 mb-3" />
        <div className="grid grid-cols-1 md:grid-cols-3 gap-5">
          <Skeleton className="h-64 w-full" />
          <Skeleton className="h-64 w-full" />
          <Skeleton className="h-64 w-full" />
        </div>
      </div>
    );
  }

  const { physical_risk, contextual_risk, mental_health, total_registered_patients } = riskData;

  const physicalColors: Record<string, string> = {
    high_risk: '#C66D6D',
    'high risk': '#C66D6D',
    low_risk: '#668F78',
    'low risk': '#668F78',
  };

  const contextualColors: Record<string, string> = {
    high: '#C66D6D',
    'high risk': '#C66D6D',
    moderate: '#D5A34D',
    'moderate risk': '#D5A34D',
    low: '#668F78',
    'low risk': '#668F78',
  };

  const mentalColors: Record<string, string> = {
    severe: '#C66D6D',
    'severe (score 20-27)': '#C66D6D',
    moderately_severe: '#D5A34D',
    'moderately severe (15-19)': '#D5A34D',
    moderate: '#D5A34D',
    'moderate (score 10-14)': '#D5A34D',
    mild: '#477E9B',
    'mild (score 5-9)': '#477E9B',
    minimal: '#668F78',
    'minimal (score 0-4)': '#668F78',
  };

  return (
    <div className="mb-8">
      <div className="flex items-center justify-between mb-4">
        <div>
          <h3 className="text-sm font-semibold text-[#131e1b] tracking-tight">
            Independent Risk Distributions
          </h3>
          <p className="text-xs text-[#66716D]">
            Population breakdowns across 3 isolated clinical models (uncombined triage)
          </p>
        </div>
        <span className="text-xs font-mono text-[#87918D]">
          Cohort Denominator: {total_registered_patients} Patients
        </span>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-3 gap-5">
        <DomainCard
          title="Physical Health Risk"
          subtitle="Trained physiological Keras classifier"
          domain={physical_risk}
          colorMap={physicalColors}
          totalPatients={total_registered_patients}
        />

        <DomainCard
          title="Contextual Life Risk"
          subtitle="Random Forest socio-demographic model"
          domain={contextual_risk}
          colorMap={contextualColors}
          totalPatients={total_registered_patients}
        />

        <DomainCard
          title="Mental Health Severity"
          subtitle="Standardized PHQ-9 maternal screening"
          domain={mental_health}
          colorMap={mentalColors}
          totalPatients={total_registered_patients}
        />
      </div>
    </div>
  );
};
