import React from 'react';
import {
  HeartPulse,
  Brain,
  Network,
  Apple,
  Syringe,
  AlertCircle,
} from 'lucide-react';
import type { HealthSnapshotResponse, RiskSnapshotResponse } from '../../types/dashboard';
import { Card } from '../ui/Card';
import { Skeleton } from '../ui/Skeleton';

interface MaternalCareSnapshotProps {
  health: HealthSnapshotResponse | null;
  risk: RiskSnapshotResponse | null;
  loading?: boolean;
}

export const MaternalCareSnapshot: React.FC<MaternalCareSnapshotProps> = ({
  health,
  risk,
  loading = false,
}) => {
  if (loading || !health) {
    return (
      <div className="mb-8">
        <Skeleton className="h-5 w-60 mb-3" />
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-5 gap-4">
          <Skeleton className="h-44 w-full" />
          <Skeleton className="h-44 w-full" />
          <Skeleton className="h-44 w-full" />
          <Skeleton className="h-44 w-full" />
          <Skeleton className="h-44 w-full" />
        </div>
      </div>
    );
  }

  const { physical_health, mental_health, nutrition, immunization } = health;

  return (
    <div className="mb-8">
      <div className="flex items-center justify-between mb-4">
        <div>
          <h3 className="text-sm font-semibold text-[#131e1b] tracking-tight">
            Maternal Care Snapshot
          </h3>
          <p className="text-xs text-[#66716D]">
            Multi-domain clinical indicators evaluated across the active cohort
          </p>
        </div>
        <span className="text-xs font-mono text-[#87918D]">5 Monitored Domains</span>
      </div>

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-5 gap-4">
        {/* Domain 1: Physical Health */}
        <Card className="flex flex-col justify-between bg-white border border-[#E3EAE7] hover:border-[#CDD8D3] transition-colors">
          <div>
            <div className="flex items-center justify-between mb-3">
              <span className="text-[11px] font-mono uppercase text-[#00695c] font-medium tracking-wider">
                Domain 01
              </span>
              <div className="w-7 h-7 rounded-md bg-[#e8f3ee] text-[#00695c] flex items-center justify-center">
                <HeartPulse className="w-4 h-4" />
              </div>
            </div>
            <h4 className="text-sm font-semibold text-[#131e1b] mb-1">Physical Health</h4>
            <p className="text-[11px] text-[#66716D] mb-3">
              Maternal vitals, blood pressure, glucose
            </p>
          </div>

          <div className="space-y-1.5 pt-3 border-t border-[#E3EAE7] font-mono text-xs">
            <div className="flex justify-between items-center">
              <span className="text-[#66716D]">Elevated BP:</span>
              <span className={`font-semibold ${physical_health.elevated_bp_count > 0 ? 'text-[#C66D6D]' : 'text-[#252B29]'}`}>
                {physical_health.elevated_bp_count}
              </span>
            </div>
            <div className="flex justify-between items-center">
              <span className="text-[#66716D]">High Glucose:</span>
              <span className={`font-semibold ${physical_health.elevated_blood_sugar_count > 0 ? 'text-[#D5A34D]' : 'text-[#252B29]'}`}>
                {physical_health.elevated_blood_sugar_count}
              </span>
            </div>
            <div className="flex justify-between items-center text-[10px] text-[#87918D]">
              <span>With Vitals:</span>
              <span>{physical_health.patients_with_vitals}</span>
            </div>
          </div>
        </Card>

        {/* Domain 2: Mental Health & Safety */}
        <Card className="flex flex-col justify-between bg-white border border-[#E3EAE7] hover:border-[#CDD8D3] transition-colors">
          <div>
            <div className="flex items-center justify-between mb-3">
              <span className="text-[11px] font-mono uppercase text-[#2b6480] font-medium tracking-wider">
                Domain 02
              </span>
              <div className="w-7 h-7 rounded-md bg-[#eaf4fa] text-[#2b6480] flex items-center justify-center">
                <Brain className="w-4 h-4" />
              </div>
            </div>
            <h4 className="text-sm font-semibold text-[#131e1b] mb-1">Mental Health</h4>
            <p className="text-[11px] text-[#66716D] mb-3">
              PHQ-9 screening &amp; safety surveillance
            </p>
          </div>

          <div className="space-y-1.5 pt-3 border-t border-[#E3EAE7] font-mono text-xs">
            {mental_health.safety_flags_count > 0 ? (
              <div className="flex justify-between items-center px-1.5 py-0.5 rounded bg-[#ffdad6]/60 border border-[#ffdad6]">
                <span className="text-[#ba1a1a] flex items-center gap-1 font-sans text-[11px] font-semibold">
                  <AlertCircle className="w-3 h-3" /> Q9 Flag:
                </span>
                <span className="font-bold text-[#ba1a1a]">
                  {mental_health.safety_flags_count}
                </span>
              </div>
            ) : (
              <div className="flex justify-between items-center">
                <span className="text-[#66716D]">Q9 Safety Flag:</span>
                <span className="text-[#668F78] font-semibold">0</span>
              </div>
            )}
            <div className="flex justify-between items-center">
              <span className="text-[#66716D]">Elevated PHQ-9:</span>
              <span className="font-semibold text-[#252B29]">
                {mental_health.at_risk_count}
              </span>
            </div>
            <div className="flex justify-between items-center text-[10px] text-[#87918D]">
              <span>Screened:</span>
              <span>{mental_health.patients_screened}</span>
            </div>
          </div>
        </Card>

        {/* Domain 3: Contextual Risk */}
        <Card className="flex flex-col justify-between bg-white border border-[#E3EAE7] hover:border-[#CDD8D3] transition-colors">
          <div>
            <div className="flex items-center justify-between mb-3">
              <span className="text-[11px] font-mono uppercase text-[#254d39] font-medium tracking-wider">
                Domain 03
              </span>
              <div className="w-7 h-7 rounded-md bg-[#e8f3ee] text-[#254d39] flex items-center justify-center">
                <Network className="w-4 h-4" />
              </div>
            </div>
            <h4 className="text-sm font-semibold text-[#131e1b] mb-1">Contextual Risk</h4>
            <p className="text-[11px] text-[#66716D] mb-3">
              Random Forest socio-demographic model
            </p>
          </div>

          <div className="space-y-1.5 pt-3 border-t border-[#E3EAE7] font-mono text-xs">
            {(() => {
              const ctxHigh =
                risk?.contextual_risk.categories?.['high'] ??
                risk?.contextual_risk.categories?.['High'] ??
                risk?.contextual_risk.categories?.['elevated'] ??
                0;
              const ctxMod =
                risk?.contextual_risk.categories?.['moderate'] ??
                risk?.contextual_risk.categories?.['Moderate'] ??
                0;
              return (
                <>
                  <div className="flex justify-between items-center">
                    <span className="text-[#66716D]">High Risk:</span>
                    <span className={`font-semibold ${ctxHigh > 0 ? 'text-[#C66D6D]' : 'text-[#252B29]'}`}>
                      {ctxHigh}
                    </span>
                  </div>
                  <div className="flex justify-between items-center">
                    <span className="text-[#66716D]">Moderate Risk:</span>
                    <span className={`font-semibold ${ctxMod > 0 ? 'text-[#D5A34D]' : 'text-[#252B29]'}`}>
                      {ctxMod}
                    </span>
                  </div>
                  <div className="flex justify-between items-center text-[10px] text-[#87918D]">
                    <span>Assessed:</span>
                    <span>{risk?.contextual_risk.total_assessed || 0}</span>
                  </div>
                </>
              );
            })()}
          </div>
        </Card>

        {/* Domain 4: Nutrition Assessment */}
        <Card className="flex flex-col justify-between bg-white border border-[#E3EAE7] hover:border-[#CDD8D3] transition-colors">
          <div>
            <div className="flex items-center justify-between mb-3">
              <span className="text-[11px] font-mono uppercase text-[#00695c] font-medium tracking-wider">
                Domain 04
              </span>
              <div className="w-7 h-7 rounded-md bg-[#F0F7F5] text-[#00695c] flex items-center justify-center">
                <Apple className="w-4 h-4" />
              </div>
            </div>
            <h4 className="text-sm font-semibold text-[#131e1b] mb-1">Nutrition</h4>
            <p className="text-[11px] text-[#66716D] mb-3">
              24-h recall &amp; ICMR-NIN RDA adequacy
            </p>
          </div>

          <div className="space-y-1.5 pt-3 border-t border-[#E3EAE7] font-mono text-xs">
            <div className="flex justify-between items-center">
              <span className="text-[#66716D]">Severe Deficit:</span>
              <span className={`font-semibold ${nutrition.severe_gaps_count > 0 ? 'text-[#C66D6D]' : 'text-[#252B29]'}`}>
                {nutrition.severe_gaps_count}
              </span>
            </div>
            <div className="flex justify-between items-center">
              <span className="text-[#66716D]">Assessed:</span>
              <span className="font-semibold text-[#252B29]">
                {nutrition.patients_assessed}
              </span>
            </div>
            <div className="flex justify-between items-center text-[10px] text-[#87918D]">
              <span>Unassessed:</span>
              <span>{nutrition.patients_unassessed}</span>
            </div>
          </div>
        </Card>

        {/* Domain 5: Immunization Tracking */}
        <Card className="flex flex-col justify-between bg-white border border-[#E3EAE7] hover:border-[#CDD8D3] transition-colors">
          <div>
            <div className="flex items-center justify-between mb-3">
              <span className="text-[11px] font-mono uppercase text-[#2b6480] font-medium tracking-wider">
                Domain 05
              </span>
              <div className="w-7 h-7 rounded-md bg-[#eaf4fa] text-[#2b6480] flex items-center justify-center">
                <Syringe className="w-4 h-4" />
              </div>
            </div>
            <h4 className="text-sm font-semibold text-[#131e1b] mb-1">Immunization</h4>
            <p className="text-[11px] text-[#66716D] mb-3">
              Td-1, Td-2 &amp; booster maternal coverage
            </p>
          </div>

          <div className="space-y-1.5 pt-3 border-t border-[#E3EAE7] font-mono text-xs">
            <div className="flex justify-between items-center">
              <span className="text-[#66716D]">Td-1 Given:</span>
              <span className="font-semibold text-[#252B29]">
                {immunization.td1_status?.['administered'] ??
                  immunization.td1_status?.['Administered'] ??
                  immunization.td1_status?.['Received'] ??
                  0}
              </span>
            </div>
            <div className="flex justify-between items-center">
              <span className="text-[#66716D]">Td-2 Given:</span>
              <span className="font-semibold text-[#252B29]">
                {immunization.td2_status?.['administered'] ??
                  immunization.td2_status?.['Administered'] ??
                  immunization.td2_status?.['Received'] ??
                  0}
              </span>
            </div>
            <div className="flex justify-between items-center text-[10px] text-[#87918D]">
              <span>Booster Given:</span>
              <span>
                {immunization.td_booster_status?.['administered'] ??
                  immunization.td_booster_status?.['Administered'] ??
                  0}
              </span>
            </div>
          </div>
        </Card>
      </div>
    </div>
  );
};
