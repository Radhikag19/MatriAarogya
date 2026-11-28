import React from 'react';
import { Link } from 'react-router-dom';
import { ShieldAlert, AlertTriangle, Clock, ArrowRight } from 'lucide-react';
import type { PriorityPatientItem } from '../../types/dashboard';
import { Card } from '../ui/Card';
import { Badge } from '../ui/Badge';
import { EmptyState } from '../ui/EmptyState';
import { Skeleton } from '../ui/Skeleton';

interface PriorityPatientsPreviewProps {
  patients: PriorityPatientItem[];
  totalCount: number;
  loading?: boolean;
}

export const PriorityPatientsPreview: React.FC<PriorityPatientsPreviewProps> = ({
  patients,
  totalCount,
  loading = false,
}) => {
  if (loading) {
    return (
      <Card className="mb-8">
        <div className="flex items-center justify-between mb-4">
          <Skeleton className="h-5 w-48" />
          <Skeleton className="h-4 w-24" />
        </div>
        <div className="space-y-3">
          <Skeleton className="h-14 w-full" />
          <Skeleton className="h-14 w-full" />
          <Skeleton className="h-14 w-full" />
        </div>
      </Card>
    );
  }

  return (
    <Card className="mb-8 bg-white border border-[#E3EAE7]">
      {/* Section Header */}
      <div className="flex items-center justify-between mb-4 flex-wrap gap-2">
        <div className="flex items-center gap-2.5">
          <span className="w-2 h-2 rounded-full bg-[#C66D6D] animate-ping" />
          <h3 className="text-sm font-semibold text-[#131e1b] tracking-tight">
            Needs Attention Preview
          </h3>
          <span className="text-xs font-mono px-2 py-0.5 rounded bg-[#fff3db] text-[#D5A34D] border border-[#ffe2a8]">
            Showing Top {patients.length} of {totalCount} Prioritized
          </span>
        </div>
        <div className="flex items-center gap-3">
          <span className="text-xs text-[#87918D] font-mono hidden sm:inline">Ranked strictly by clinical urgency</span>
          <Link
            to="/dashboard/risk-surveillance"
            className="text-xs text-[#00695c] font-medium hover:underline inline-flex items-center gap-1"
          >
            <span>Surveillance Desk</span>
            <ArrowRight className="w-3.5 h-3.5" />
          </Link>
        </div>
      </div>

      {patients.length === 0 ? (
        <EmptyState
          title="No Immediate Clinical Alerts"
          message="No patients in the registered cohort currently have active Emergency or Urgent triage flags."
        />
      ) : (
        <div className="space-y-2.5">
          {patients.map((p) => {
            const isEmergency = p.priority_level === 'emergency';
            const isUrgent = p.priority_level === 'urgent';

            const borderClass = isEmergency
              ? 'border-l-4 border-l-[#C66D6D] bg-[#fff8f7]/60'
              : isUrgent
              ? 'border-l-4 border-l-[#D5A34D] bg-[#fffdf7]'
              : 'border-l-4 border-l-[#477E9B] bg-[#f8fbfe]';

            const icon = isEmergency ? (
              <ShieldAlert className="w-4 h-4 text-[#C66D6D]" />
            ) : isUrgent ? (
              <AlertTriangle className="w-4 h-4 text-[#D5A34D]" />
            ) : (
              <Clock className="w-4 h-4 text-[#477E9B]" />
            );

            return (
              <div
                key={p.action_id}
                className={`p-3.5 rounded-lg border border-[#E3EAE7] flex flex-col md:flex-row md:items-center justify-between gap-3 ${borderClass}`}
              >
                {/* Left: Priority + Patient Meta */}
                <div className="flex items-start md:items-center gap-3">
                  <div className="pt-0.5 md:pt-0">{icon}</div>
                  <div>
                    <div className="flex items-center gap-2 flex-wrap">
                      <Badge
                        variant={isEmergency ? 'emergency' : isUrgent ? 'urgent' : 'timely'}
                        size="sm"
                      >
                        {p.priority_level.toUpperCase()}
                      </Badge>
                      <span className="text-xs font-mono font-medium text-[#252B29]">
                        PID-{String(p.patient_id).padStart(4, '0')}
                      </span>
                      <span className="text-xs font-medium text-[#131e1b]">
                        {p.name}
                      </span>
                      {p.age && (
                        <span className="text-xs text-[#66716D]">
                          • Age: {p.age}
                        </span>
                      )}
                      <span className="text-xs text-[#87918D]">
                        • {p.pregnancy_status}
                      </span>
                    </div>
                    <p className="text-xs text-[#3e4946] mt-1 font-medium">
                      {p.recommendation_title}:{' '}
                      <span className="text-[#66716D] font-normal">{p.action_text}</span>
                    </p>
                  </div>
                </div>

                {/* Right: Domain tag + Timestamp/Action indicator */}
                <div className="flex items-center gap-3 self-end md:self-auto flex-shrink-0">
                  <span className="text-[10px] font-mono px-2 py-0.5 rounded bg-[#F5F7F6] text-[#66716D] border border-[#E3EAE7]">
                    {p.domain.replace('_', ' ').toUpperCase()}
                  </span>
                  {p.assessment_date && (
                    <span className="text-[11px] font-mono text-[#87918D]">
                      {p.assessment_date}
                    </span>
                  )}
                  <Link
                    to={`/dashboard/patients/${p.patient_id}`}
                    title={`Open Clinical Dossier for PID-${String(p.patient_id).padStart(4, '0')}`}
                    className="text-xs text-[#00695c] inline-flex items-center gap-1 font-medium hover:underline hover:text-[#004f45]"
                  >
                    <span>Dossier</span>
                    <ArrowRight className="w-3.5 h-3.5" />
                  </Link>
                </div>
              </div>
            );
          })}
        </div>
      )}
    </Card>
  );
};
