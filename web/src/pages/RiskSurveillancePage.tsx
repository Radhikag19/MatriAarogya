import React, { useState, useMemo } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  ShieldAlert,
  AlertTriangle,
  Clock,
  CheckCircle2,
  Search,
  RefreshCw,
  Eye,
  Activity,
  Brain,
  Sparkles,
} from 'lucide-react';
import { Card } from '../components/ui/Card';
import { Button } from '../components/ui/Button';
import { Skeleton } from '../components/ui/Skeleton';
import { ErrorState } from '../components/ui/ErrorState';
import { EmptyState } from '../components/ui/EmptyState';
import { useDashboardSummary } from '../hooks/useDashboardSummary';
import { useRiskSnapshot } from '../hooks/useRiskSnapshot';
import { usePriorityPatients } from '../hooks/usePriorityPatients';

export const RiskSurveillancePage: React.FC = () => {
  const navigate = useNavigate();

  // Fetch summary and priority patients (limit 100 to get all distinct patients)
  const { data: summary, loading: summaryLoading, error: summaryError, refetch: refetchSummary } = useDashboardSummary();
  const { data: riskSnapshot, loading: riskLoading, refetch: refetchRisk } = useRiskSnapshot();
  const { data: priorityData, loading: priorityLoading, error: priorityError, refetch: refetchPriority } = usePriorityPatients(100);

  // Filters and search states
  const [searchQuery, setSearchQuery] = useState('');
  const [selectedDomain, setSelectedDomain] = useState<string>('all');
  const [selectedUrgency, setSelectedUrgency] = useState<string>('all');
  const [sortBy, setSortBy] = useState<'urgency' | 'date' | 'id'>('urgency');

  const handleRefresh = () => {
    refetchSummary();
    refetchRisk();
    refetchPriority();
  };

  const priorityList = priorityData?.priority_patients || [];
  const totalPriorityCount = priorityData?.total_priority_count || priorityList.length;

  // Filter and sort priority patient list
  const filteredPatients = useMemo(() => {
    let result = [...priorityList];

    // Search query
    if (searchQuery.trim()) {
      const q = searchQuery.toLowerCase().trim();
      result = result.filter(
        (p) =>
          p.name.toLowerCase().includes(q) ||
          String(p.patient_id).includes(q) ||
          p.recommendation_title.toLowerCase().includes(q) ||
          p.action_text.toLowerCase().includes(q)
      );
    }

    // Domain filter
    if (selectedDomain !== 'all') {
      result = result.filter((p) => p.domain.toLowerCase() === selectedDomain.toLowerCase());
    }

    // Urgency filter
    if (selectedUrgency !== 'all') {
      result = result.filter((p) => p.priority_level.toLowerCase() === selectedUrgency.toLowerCase());
    }

    // Sorting
    result.sort((a, b) => {
      if (sortBy === 'urgency') {
        const order: Record<string, number> = { emergency: 1, urgent: 2, timely: 3 };
        const diff = (order[a.priority_level] || 4) - (order[b.priority_level] || 4);
        if (diff !== 0) return diff;
        return (b.assessment_date || '').localeCompare(a.assessment_date || '');
      }
      if (sortBy === 'date') {
        return (b.assessment_date || '').localeCompare(a.assessment_date || '');
      }
      if (sortBy === 'id') {
        return a.patient_id - b.patient_id;
      }
      return 0;
    });

    return result;
  }, [priorityList, searchQuery, selectedDomain, selectedUrgency, sortBy]);

  // Priority badge helper
  const renderPriorityBadge = (urgency: string) => {
    const u = urgency.toLowerCase();
    if (u === 'emergency') {
      return (
        <span className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-xs font-semibold bg-[#ffdad6] text-[#93000a] border border-[#ffb4ab]">
          <span className="w-1.5 h-1.5 rounded-full bg-[#ba1a1a] animate-pulse" />
          Emergency
        </span>
      );
    }
    if (u === 'urgent') {
      return (
        <span className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-xs font-semibold bg-[#ffedd5] text-[#9a3412] border border-[#fed7aa]">
          <span className="w-1.5 h-1.5 rounded-full bg-[#ea580c]" />
          Urgent
        </span>
      );
    }
    return (
      <span className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-xs font-semibold bg-[#e0f2fe] text-[#0369a1] border border-[#bae6fd]">
        <span className="w-1.5 h-1.5 rounded-full bg-[#0284c7]" />
        Timely
      </span>
    );
  };

  if (summaryError && priorityError) {
    return (
      <div className="p-8">
        <ErrorState
          title="Failed to Load Risk Surveillance Data"
          message="Could not connect to the clinical risk API. Please verify the backend service is running."
          onRetry={handleRefresh}
        />
      </div>
    );
  }

  return (
    <div className="p-6 max-w-7xl mx-auto space-y-6">
      {/* Page Header */}
      <div className="flex flex-col md:flex-row md:items-center md:justify-between gap-4">
        <div>
          <div className="flex items-center gap-2 mb-1">
            <span className="px-2 py-0.5 rounded text-[11px] font-mono uppercase tracking-wider bg-[#E6F1EF] text-[#00695c] font-semibold">
              Live Clinical Desk
            </span>
            <span className="text-xs text-[#66716D] font-mono">
              PHC Triaged Registry
            </span>
          </div>
          <h1 className="text-2xl font-bold tracking-tight text-[#131e1b]">
            Risk Surveillance & Clinical Triage
          </h1>
          <p className="text-sm text-[#66716D] mt-0.5">
            Prioritized clinical intervention queues, active clinical alerts, and multi-domain risk distributions across all registered mothers.
          </p>
        </div>

        <div className="flex items-center gap-3 flex-shrink-0 flex-wrap">
          <Button
            variant="outline"
            size="sm"
            onClick={handleRefresh}
            disabled={priorityLoading || summaryLoading}
            icon={<RefreshCw className={`w-3.5 h-3.5 ${priorityLoading ? 'animate-spin' : ''}`} />}
            className="border-[#E3EAE7] text-[#252B29] whitespace-nowrap"
          >
            Refresh Surveillance
          </Button>
          <Button
            size="sm"
            onClick={() => navigate('/dashboard/patients')}
            className="bg-[#00695c] hover:bg-[#005247] text-white whitespace-nowrap"
          >
            Open Patient Directory →
          </Button>
        </div>
      </div>

      {/* KPI Summary Cards */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        {/* Card 1: Total Patients Requiring Attention */}
        <Card className="p-4 bg-white border border-[#E3EAE7] shadow-sm">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold text-[#66716D] uppercase tracking-wider">
              Patients Requiring Attention
            </span>
            <div className="w-8 h-8 rounded-lg bg-[#E6F1EF] flex items-center justify-center text-[#00695c]">
              <ShieldAlert className="w-4 h-4" />
            </div>
          </div>
          <div className="mt-2 flex items-baseline gap-2">
            <span className="text-2xl font-bold text-[#131e1b]">
              {summaryLoading ? (
                <Skeleton className="h-8 w-16" />
              ) : (
                summary?.patients_requiring_attention ?? totalPriorityCount
              )}
            </span>
            <span className="text-xs text-[#66716D]">
              of {summary?.total_registered_patients ?? 0} registered mothers
            </span>
          </div>
          <p className="text-[11px] text-[#66716D] mt-2 flex items-center gap-1.5 pt-2 border-t border-[#F1F5F3]">
            <span className="w-1.5 h-1.5 rounded-full bg-[#00695c]" />
            Deduplicated distinct clinical cases
          </p>
        </Card>

        {/* Card 2: Emergency Triage */}
        <Card className="p-4 bg-white border border-[#ffdad6] shadow-sm">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold text-[#ba1a1a] uppercase tracking-wider">
              Emergency Escalations
            </span>
            <div className="w-8 h-8 rounded-lg bg-[#ffdad6] flex items-center justify-center text-[#ba1a1a]">
              <AlertTriangle className="w-4 h-4" />
            </div>
          </div>
          <div className="mt-2 flex items-baseline gap-2">
            <span className="text-2xl font-bold text-[#93000a]">
              {summaryLoading ? <Skeleton className="h-8 w-12" /> : summary?.emergency_patient_count || 0}
            </span>
            <span className="text-xs font-semibold text-[#ba1a1a]">
              Immediate Referral
            </span>
          </div>
          <p className="text-[11px] text-[#93000a] mt-2 pt-2 border-t border-[#ffdad6]/60">
            Severe hypertension, acute obstetric crisis
          </p>
        </Card>

        {/* Card 3: Urgent Flags */}
        <Card className="p-4 bg-white border border-[#fed7aa] shadow-sm">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold text-[#9a3412] uppercase tracking-wider">
              Urgent Clinical Review
            </span>
            <div className="w-8 h-8 rounded-lg bg-[#ffedd5] flex items-center justify-center text-[#ea580c]">
              <Clock className="w-4 h-4" />
            </div>
          </div>
          <div className="mt-2 flex items-baseline gap-2">
            <span className="text-2xl font-bold text-[#9a3412]">
              {summaryLoading ? <Skeleton className="h-8 w-12" /> : summary?.urgent_patient_count || 0}
            </span>
            <span className="text-xs text-[#9a3412]">
              Within 24-48 Hours
            </span>
          </div>
          <p className="text-[11px] text-[#9a3412] mt-2 pt-2 border-t border-[#fed7aa]/60">
            Hyperglycemia, PHQ-9 safety flags
          </p>
        </Card>

        {/* Card 4: Timely Follow-ups */}
        <Card className="p-4 bg-white border border-[#bae6fd] shadow-sm">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold text-[#0369a1] uppercase tracking-wider">
              Timely Follow-ups
            </span>
            <div className="w-8 h-8 rounded-lg bg-[#e0f2fe] flex items-center justify-center text-[#0284c7]">
              <CheckCircle2 className="w-4 h-4" />
            </div>
          </div>
          <div className="mt-2 flex items-baseline gap-2">
            <span className="text-2xl font-bold text-[#0369a1]">
              {summaryLoading ? <Skeleton className="h-8 w-12" /> : summary?.timely_patient_count || 0}
            </span>
            <span className="text-xs text-[#0369a1]">
              Within 7 Days
            </span>
          </div>
          <p className="text-[11px] text-[#0369a1] mt-2 pt-2 border-t border-[#bae6fd]/60">
            Immunization overdue, nutritional guidance
          </p>
        </Card>
      </div>

      {/* Multi-Domain Risk Snapshot Breakdown */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        {/* Physical Health Domain */}
        <Card className="p-4 bg-white border border-[#E3EAE7] shadow-sm">
          <div className="flex items-center justify-between mb-3">
            <div className="flex items-center gap-2">
              <div className="p-1.5 rounded-md bg-[#E6F1EF] text-[#00695c]">
                <Activity className="w-4 h-4" />
              </div>
              <h3 className="text-sm font-semibold text-[#131e1b]">Physical Health Risk</h3>
            </div>
            <span className="text-xs text-[#66716D] font-mono">ANN v2</span>
          </div>
          {riskLoading ? (
            <Skeleton className="h-24 w-full" />
          ) : (
            <div className="space-y-2 text-xs">
              <div className="flex justify-between items-center py-1 border-b border-[#F1F5F3]">
                <span className="text-[#66716D]">Assessed Mothers:</span>
                <span className="font-semibold text-[#252B29]">{riskSnapshot?.physical_risk.total_assessed || 0}</span>
              </div>
              <div className="flex justify-between items-center py-1 border-b border-[#F1F5F3]">
                <span className="text-[#ba1a1a] font-medium">High Risk:</span>
                <span className="font-bold text-[#ba1a1a]">
                  {riskSnapshot?.physical_risk.categories?.high_risk ??
                    riskSnapshot?.physical_risk.categories?.high ??
                    0}
                </span>
              </div>
              <div className="flex justify-between items-center py-1 border-b border-[#F1F5F3]">
                <span className="text-[#2e7d32] font-medium">Low Risk:</span>
                <span className="font-bold text-[#2e7d32]">
                  {riskSnapshot?.physical_risk.categories?.low_risk ??
                    riskSnapshot?.physical_risk.categories?.low ??
                    0}
                </span>
              </div>
              <div className="flex justify-between items-center py-1">
                <span className="text-[#87918D]">Unassessed / Pending:</span>
                <span className="font-medium text-[#87918D]">{riskSnapshot?.physical_risk.total_missing || 0}</span>
              </div>
            </div>
          )}
        </Card>

        {/* Mental Health Domain */}
        <Card className="p-4 bg-white border border-[#E3EAE7] shadow-sm">
          <div className="flex items-center justify-between mb-3">
            <div className="flex items-center gap-2">
              <div className="p-1.5 rounded-md bg-[#EDE7F6] text-[#673AB7]">
                <Brain className="w-4 h-4" />
              </div>
              <h3 className="text-sm font-semibold text-[#131e1b]">Mental Health (PHQ-9)</h3>
            </div>
            <span className="text-xs text-[#66716D] font-mono">PHQ-9</span>
          </div>
          {riskLoading ? (
            <Skeleton className="h-24 w-full" />
          ) : (
            <div className="space-y-2 text-xs">
              <div className="flex justify-between items-center py-1 border-b border-[#F1F5F3]">
                <span className="text-[#66716D]">Screened Mothers:</span>
                <span className="font-semibold text-[#252B29]">{riskSnapshot?.mental_health.total_assessed || 0}</span>
              </div>
              <div className="flex justify-between items-center py-1 border-b border-[#F1F5F3]">
                <span className="text-[#ba1a1a] font-medium">Severe / Mod Severe:</span>
                <span className="font-bold text-[#ba1a1a]">
                  {(riskSnapshot?.mental_health.categories?.severe || 0) +
                    (riskSnapshot?.mental_health.categories?.moderately_severe || 0)}
                </span>
              </div>
              <div className="flex justify-between items-center py-1 border-b border-[#F1F5F3]">
                <span className="text-[#ea580c] font-medium">Moderate / Mild:</span>
                <span className="font-bold text-[#ea580c]">
                  {(riskSnapshot?.mental_health.categories?.moderate || 0) +
                    (riskSnapshot?.mental_health.categories?.mild || 0)}
                </span>
              </div>
              <div className="flex justify-between items-center py-1">
                <span className="text-[#87918D]">Unscreened:</span>
                <span className="font-medium text-[#87918D]">{riskSnapshot?.mental_health.total_missing || 0}</span>
              </div>
            </div>
          )}
        </Card>

        {/* Contextual Life Factors Domain */}
        <Card className="p-4 bg-white border border-[#E3EAE7] shadow-sm">
          <div className="flex items-center justify-between mb-3">
            <div className="flex items-center gap-2">
              <div className="p-1.5 rounded-md bg-[#E0F2F1] text-[#00796B]">
                <Sparkles className="w-4 h-4" />
              </div>
              <h3 className="text-sm font-semibold text-[#131e1b]">Contextual Risk</h3>
            </div>
            <span className="text-xs text-[#66716D] font-mono">Random Forest</span>
          </div>
          {riskLoading ? (
            <Skeleton className="h-24 w-full" />
          ) : (
            <div className="space-y-2 text-xs">
              <div className="flex justify-between items-center py-1 border-b border-[#F1F5F3]">
                <span className="text-[#66716D]">Evaluated Mothers:</span>
                <span className="font-semibold text-[#252B29]">{riskSnapshot?.contextual_risk.total_assessed || 0}</span>
              </div>
              <div className="flex justify-between items-center py-1 border-b border-[#F1F5F3]">
                <span className="text-[#ba1a1a] font-medium">High Risk:</span>
                <span className="font-bold text-[#ba1a1a]">
                  {riskSnapshot?.contextual_risk.categories?.high ?? 0}
                </span>
              </div>
              <div className="flex justify-between items-center py-1 border-b border-[#F1F5F3]">
                <span className="text-[#ea580c] font-medium">Moderate Risk:</span>
                <span className="font-bold text-[#ea580c]">
                  {riskSnapshot?.contextual_risk.categories?.moderate ?? 0}
                </span>
              </div>
              <div className="flex justify-between items-center py-1 border-b border-[#F1F5F3]">
                <span className="text-[#2e7d32] font-medium">Low Risk:</span>
                <span className="font-bold text-[#2e7d32]">
                  {riskSnapshot?.contextual_risk.categories?.low ?? 0}
                </span>
              </div>
              <div className="flex justify-between items-center py-1">
                <span className="text-[#87918D]">Unassessed:</span>
                <span className="font-medium text-[#87918D]">{riskSnapshot?.contextual_risk.total_missing || 0}</span>
              </div>
            </div>
          )}
        </Card>
      </div>

      {/* Prioritized Patient Queue Table */}
      <Card className="p-5 bg-white border border-[#E3EAE7] shadow-sm">
        {/* Table Header & Search/Filter Controls */}
        <div className="flex flex-col md:flex-row md:items-center justify-between gap-4 pb-4 border-b border-[#E3EAE7]">
          <div>
            <h2 className="text-base font-bold text-[#131e1b] flex items-center gap-2">
              <ShieldAlert className="w-4 h-4 text-[#ba1a1a]" />
              Prioritized Clinical Intervention Queue
            </h2>
            <p className="text-xs text-[#66716D] mt-0.5">
              Showing {filteredPatients.length} of {totalPriorityCount} patients requiring active clinical review.
            </p>
          </div>

          {/* Controls: Search, Filters, Sort */}
          <div className="flex flex-wrap items-center gap-2.5">
            {/* Search Input */}
            <div className="relative">
              <Search className="w-3.5 h-3.5 text-[#87918D] absolute left-2.5 top-1/2 -translate-y-1/2" />
              <input
                type="text"
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                placeholder="Search patient, ID, alert..."
                className="pl-8 pr-3 py-1.5 text-xs bg-[#F5F7F6] border border-[#E3EAE7] rounded-lg text-[#252B29] placeholder-[#87918D] focus:outline-none focus:ring-1 focus:ring-[#00695c] w-48 sm:w-56"
              />
            </div>

            {/* Urgency Filter */}
            <select
              value={selectedUrgency}
              onChange={(e) => setSelectedUrgency(e.target.value)}
              className="text-xs bg-[#F5F7F6] border border-[#E3EAE7] rounded-lg px-2.5 py-1.5 text-[#252B29] focus:outline-none focus:ring-1 focus:ring-[#00695c]"
            >
              <option value="all">All Tiers</option>
              <option value="emergency">Emergency Only</option>
              <option value="urgent">Urgent Only</option>
              <option value="timely">Timely Only</option>
            </select>

            {/* Domain Filter */}
            <select
              value={selectedDomain}
              onChange={(e) => setSelectedDomain(e.target.value)}
              className="text-xs bg-[#F5F7F6] border border-[#E3EAE7] rounded-lg px-2.5 py-1.5 text-[#252B29] focus:outline-none focus:ring-1 focus:ring-[#00695c]"
            >
              <option value="all">All Domains</option>
              <option value="physical_vitals">Physical Vitals</option>
              <option value="mental_health">Mental Health</option>
              <option value="immunization">Immunization</option>
              <option value="nutrition">Nutrition</option>
            </select>

            {/* Sort Filter */}
            <select
              value={sortBy}
              onChange={(e) => setSortBy(e.target.value as any)}
              className="text-xs bg-[#F5F7F6] border border-[#E3EAE7] rounded-lg px-2.5 py-1.5 text-[#252B29] focus:outline-none focus:ring-1 focus:ring-[#00695c]"
            >
              <option value="urgency">Sort by Priority Tier</option>
              <option value="date">Sort by Date</option>
              <option value="id">Sort by Patient ID</option>
            </select>
          </div>
        </div>

        {/* Table Content */}
        {priorityLoading ? (
          <div className="py-8 space-y-3">
            {[1, 2, 3, 4, 5].map((i) => (
              <Skeleton key={i} className="h-12 w-full rounded-lg" />
            ))}
          </div>
        ) : priorityError ? (
          <div className="py-6">
            <ErrorState
              title="Failed to Load Intervention Queue"
              message={priorityError}
              onRetry={refetchPriority}
            />
          </div>
        ) : filteredPatients.length === 0 ? (
          <div className="py-12">
            <EmptyState
              title="No Prioritized Patients Found"
              message={
                searchQuery || selectedDomain !== 'all' || selectedUrgency !== 'all'
                  ? 'No patients match your current filter and search criteria.'
                  : 'There are currently no patients flagged for emergency, urgent, or timely intervention.'
              }
            />
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs border-collapse">
              <thead>
                <tr className="border-b border-[#E3EAE7] text-[#66716D] font-semibold">
                  <th className="py-3 px-3">Patient ID</th>
                  <th className="py-3 px-3">Patient Name</th>
                  <th className="py-3 px-3">Priority Tier</th>
                  <th className="py-3 px-3">Domain</th>
                  <th className="py-3 px-3">Clinical Trigger Observation</th>
                  <th className="py-3 px-3">Recommended Care Action</th>
                  <th className="py-3 px-3">Assessment Date</th>
                  <th className="py-3 px-3 text-right">Action</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-[#F1F5F3]">
                {filteredPatients.map((patient) => (
                  <tr
                    key={`${patient.patient_id}-${patient.action_id}`}
                    onClick={() => navigate(`/dashboard/patients/${patient.patient_id}`)}
                    className="hover:bg-[#F9FBFA] transition-colors cursor-pointer group"
                  >
                    <td className="py-3 px-3 font-mono font-medium text-[#00695c]">
                      #{patient.patient_id}
                    </td>
                    <td className="py-3 px-3">
                      <div className="font-semibold text-[#131e1b] group-hover:text-[#00695c] transition-colors">
                        {patient.name}
                      </div>
                      <div className="text-[11px] text-[#66716D]">
                        {patient.age ? `${patient.age} yrs` : 'Age N/A'} • {patient.pregnancy_status}
                      </div>
                    </td>
                    <td className="py-3 px-3">
                      {renderPriorityBadge(patient.priority_level)}
                    </td>
                    <td className="py-3 px-3">
                      <span className="capitalize font-mono text-[11px] px-2 py-0.5 rounded bg-[#F1F5F3] text-[#252B29]">
                        {patient.domain.replace('_', ' ')}
                      </span>
                    </td>
                    <td className="py-3 px-3 font-medium text-[#252B29] max-w-[220px] truncate" title={patient.recommendation_title}>
                      {patient.recommendation_title}
                    </td>
                    <td className="py-3 px-3 text-[#66716D] max-w-[260px] truncate" title={patient.action_text}>
                      {patient.action_text}
                    </td>
                    <td className="py-3 px-3 font-mono text-[#66716D] whitespace-nowrap">
                      {patient.assessment_date || 'N/A'}
                    </td>
                    <td className="py-3 px-3 text-right whitespace-nowrap">
                      <Button
                        size="sm"
                        variant="ghost"
                        onClick={(e) => {
                          e.stopPropagation();
                          navigate(`/dashboard/patients/${patient.patient_id}`);
                        }}
                        className="text-[#00695c] hover:text-[#004f45] hover:bg-[#E6F1EF] text-xs font-semibold py-1 px-2.5"
                      >
                        <Eye className="w-3.5 h-3.5 mr-1" />
                        Dossier →
                      </Button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </Card>
    </div>
  );
};
