import React, { useState, useEffect, useCallback } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import {
  ArrowLeft,
  Calendar,
  MapPin,
  Activity,
  Brain,
  Sparkles,
  ShieldAlert,
  Syringe,
  Apple,
  RefreshCw,
  ChevronDown,
  ChevronUp,
  Info,
} from 'lucide-react';
import { Card } from '../components/ui/Card';
import { Button } from '../components/ui/Button';
import { Skeleton } from '../components/ui/Skeleton';
import { ErrorState } from '../components/ui/ErrorState';
import { EmptyState } from '../components/ui/EmptyState';
import {
  fetchPatient,
  fetchPatientHistory,
  fetchPatientSummary,
  fetchPatientActions,
  fetchPatientPhysicalAssessments,
  fetchPatientExplanations,
  fetchPatientNutrition,
  fetchPatientImmunizationRecords,
  fetchPatientScreenings,
} from '../services/patientService';
import type {
  PatientListItem,
  VisitHistoryItem,
  ComprehensiveSummaryResponse,
  ActionRecommendationItem,
  PhysicalAssessmentItem,
  PredictionExplanationItem,
  NutritionAssessmentItem,
  ImmunizationRecordItem,
  MaternalScreeningItem,
} from '../types/patient';

export const PatientDetailPage: React.FC = () => {
  const { patientId } = useParams<{ patientId: string }>();
  const navigate = useNavigate();
  const pid = Number(patientId);

  // Clinical data states
  const [patient, setPatient] = useState<PatientListItem | null>(null);
  const [history, setHistory] = useState<VisitHistoryItem[]>([]);
  const [summary, setSummary] = useState<ComprehensiveSummaryResponse | null>(null);
  const [actions, setActions] = useState<ActionRecommendationItem[]>([]);
  const [physicalAssessments, setPhysicalAssessments] = useState<PhysicalAssessmentItem[]>([]);
  const [explanations, setExplanations] = useState<PredictionExplanationItem[]>([]);
  const [nutrition, setNutrition] = useState<NutritionAssessmentItem[]>([]);
  const [immunizations, setImmunizations] = useState<ImmunizationRecordItem[]>([]);
  const [screenings, setScreenings] = useState<MaternalScreeningItem[]>([]);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  // Active dossier tab
  const [activeTab, setActiveTab] = useState<'overview' | 'visits' | 'mental_health' | 'shap' | 'physical' | 'nutrition' | 'immunization'>('overview');
  // Expanded visit IDs in history tab
  const [expandedVisits, setExpandedVisits] = useState<Record<number, boolean>>({});

  const toggleVisitExpand = (vid: number) => {
    setExpandedVisits((prev) => ({ ...prev, [vid]: !prev[vid] }));
  };

  const loadAllPatientData = useCallback(async () => {
    if (isNaN(pid) || pid <= 0) {
      setError(`Invalid patient identifier "${patientId}". Please return to the directory.`);
      setLoading(false);
      return;
    }

    try {
      setLoading(true);
      setError(null);

      // Fetch all patient-linked clinical records in parallel
      const [
        pData,
        hData,
        sData,
        aData,
        paData,
        eData,
        nData,
        iData,
        scData,
      ] = await Promise.all([
        fetchPatient(pid).catch(() => null),
        fetchPatientHistory(pid).catch(() => []),
        fetchPatientSummary(pid).catch(() => null),
        fetchPatientActions(pid).catch(() => []),
        fetchPatientPhysicalAssessments(pid).catch(() => []),
        fetchPatientExplanations(pid).catch(() => []),
        fetchPatientNutrition(pid).catch(() => []),
        fetchPatientImmunizationRecords(pid).catch(() => []),
        fetchPatientScreenings(pid).catch(() => []),
      ]);

      if (!pData) {
        throw new Error(`Patient #${pid} was not found in the primary healthcare database.`);
      }

      setPatient(pData);
      setHistory(hData || []);
      setSummary(sData);
      setActions(aData || []);
      setPhysicalAssessments(paData || []);
      setExplanations(eData || []);
      setNutrition(nData || []);
      setImmunizations(iData || []);
      setScreenings(scData || []);

      // Auto-expand latest visit
      if (hData && hData.length > 0) {
        setExpandedVisits({ [hData[0].visit_id]: true });
      }
    } catch (err: any) {
      setError(err?.message || `Failed to retrieve clinical dossier for patient #${pid}`);
    } finally {
      setLoading(false);
    }
  }, [pid, patientId]);

  useEffect(() => {
    loadAllPatientData();
  }, [loadAllPatientData]);

  if (loading) {
    return (
      <div className="p-6 max-w-7xl mx-auto space-y-6">
        <Skeleton className="h-6 w-48" />
        <Skeleton className="h-32 w-full rounded-xl" />
        <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
          <Skeleton className="h-28 w-full rounded-xl" />
          <Skeleton className="h-28 w-full rounded-xl" />
          <Skeleton className="h-28 w-full rounded-xl" />
          <Skeleton className="h-28 w-full rounded-xl" />
        </div>
        <Skeleton className="h-64 w-full rounded-xl" />
      </div>
    );
  }

  if (error || !patient) {
    return (
      <div className="p-8 max-w-3xl mx-auto">
        <ErrorState
          title="Patient Clinical Dossier Error"
          message={error || 'Patient not found.'}
          onRetry={loadAllPatientData}
        />
        <div className="mt-4 text-center">
          <Button variant="outline" size="sm" onClick={() => navigate('/dashboard/patients')}>
            ← Back to Patient Directory
          </Button>
        </div>
      </div>
    );
  }

  // Derive latest clinical values
  const latestVisit = history.length > 0 ? history[0] : null;
  const latestNutrition = nutrition.length > 0 ? nutrition[0] : null;

  return (
    <div className="p-6 max-w-7xl mx-auto space-y-6">
      {/* Top Navigation & Breadcrumb */}
      <div className="flex items-center justify-between">
        <button
          onClick={() => navigate('/dashboard/patients')}
          className="inline-flex items-center gap-1.5 text-xs font-semibold text-[#00695c] hover:text-[#004f45] transition-colors"
        >
          <ArrowLeft className="w-4 h-4" />
          Back to Patient Directory
        </button>

        <div className="flex items-center gap-2">
          <Button
            variant="outline"
            size="sm"
            onClick={loadAllPatientData}
            className="flex items-center gap-1.5 text-xs border-[#E3EAE7]"
          >
            <RefreshCw className="w-3.5 h-3.5" />
            Refresh Dossier
          </Button>
        </div>
      </div>

      {/* Patient Header Identity Card */}
      <Card className="p-6 bg-white border border-[#E3EAE7] shadow-sm">
        <div className="flex flex-col md:flex-row md:items-start justify-between gap-6">
          <div className="flex items-start gap-4">
            <div className="w-14 h-14 rounded-2xl bg-[#00695c] text-white flex items-center justify-center font-bold text-xl flex-shrink-0 shadow-sm">
              {(patient.name || 'M')[0].toUpperCase()}
            </div>
            <div>
              <div className="flex flex-wrap items-center gap-2 mb-1">
                <h1 className="text-2xl font-bold tracking-tight text-[#131e1b]">
                  {patient.name || 'Anonymous Mother'}
                </h1>
                <span className="font-mono text-xs px-2 py-0.5 rounded bg-[#E6F1EF] text-[#00695c] font-semibold">
                  PID #{patient.patient_id}
                </span>
                <span className="capitalize text-xs px-2.5 py-0.5 rounded-full font-medium bg-[#F1F5F3] text-[#252B29]">
                  {patient.pregnancy_status || 'pregnant'}
                </span>
                {patient.client_patient_uuid && (
                  <span className="text-[10px] font-mono px-2 py-0.5 rounded bg-[#F5F7F6] text-[#87918D] border border-[#E3EAE7]" title={patient.client_patient_uuid}>
                    UUID: {patient.client_patient_uuid.substring(0, 8)}...
                  </span>
                )}
              </div>

              <div className="flex flex-wrap items-center gap-y-1 gap-x-4 text-xs text-[#66716D] mt-2">
                <span>
                  <strong>Age:</strong> {patient.age ? `${patient.age} yrs` : 'Age Unspecified'}
                </span>
                <span>•</span>
                <span className="flex items-center gap-1">
                  <MapPin className="w-3.5 h-3.5 text-[#87918D]" />
                  {patient.state || 'State Unassigned'}
                </span>
                <span>•</span>
                <span>
                  <strong>Encounters:</strong> {history.length} {history.length === 1 ? 'Visit' : 'Visits'}
                </span>
                <span>•</span>
                <span>
                  <strong>Registered:</strong> {patient.created_at ? patient.created_at.substring(0, 10) : 'N/A'}
                </span>
              </div>
            </div>
          </div>

          {/* Overall Health Status Flag */}
          {summary?.overall_health_status && (
            <div className="md:max-w-xs p-3.5 rounded-xl bg-[#F5F7F6] border border-[#E3EAE7] text-xs">
              <span className="text-[10px] uppercase font-mono tracking-wider font-semibold text-[#87918D] block mb-1">
                Overall Triage Assessment
              </span>
              <p className="font-bold text-[#131e1b] flex items-center gap-1.5">
                <ShieldAlert className="w-4 h-4 text-[#ba1a1a] flex-shrink-0" />
                {summary.overall_health_status}
              </p>
              {summary.overall_status_explanation && (
                <p className="text-[11px] text-[#66716D] mt-1 leading-relaxed">
                  {summary.overall_status_explanation}
                </p>
              )}
            </div>
          )}
        </div>
      </Card>

      {/* Navigation Tabs for Dossier Domains */}
      <div className="flex items-center gap-1 border-b border-[#E3EAE7] overflow-x-auto text-xs font-semibold">
        <button
          onClick={() => setActiveTab('overview')}
          className={`py-3 px-4 border-b-2 transition-colors whitespace-nowrap ${
            activeTab === 'overview'
              ? 'border-[#00695c] text-[#00695c]'
              : 'border-transparent text-[#66716D] hover:text-[#252B29]'
          }`}
        >
          Overview & Care Directives ({actions.length})
        </button>
        <button
          onClick={() => setActiveTab('visits')}
          className={`py-3 px-4 border-b-2 transition-colors whitespace-nowrap ${
            activeTab === 'visits'
              ? 'border-[#00695c] text-[#00695c]'
              : 'border-transparent text-[#66716D] hover:text-[#252B29]'
          }`}
        >
          Visit History & Timeline ({history.length})
        </button>
        <button
          onClick={() => setActiveTab('mental_health')}
          className={`py-3 px-4 border-b-2 transition-colors whitespace-nowrap ${
            activeTab === 'mental_health'
              ? 'border-[#00695c] text-[#00695c]'
              : 'border-transparent text-[#66716D] hover:text-[#252B29]'
          }`}
        >
          Mental Health & PHQ-9
        </button>
        <button
          onClick={() => setActiveTab('shap')}
          className={`py-3 px-4 border-b-2 transition-colors whitespace-nowrap ${
            activeTab === 'shap'
              ? 'border-[#00695c] text-[#00695c]'
              : 'border-transparent text-[#66716D] hover:text-[#252B29]'
          }`}
        >
          SHAP Explainability ({explanations.length})
        </button>
        <button
          onClick={() => setActiveTab('physical')}
          className={`py-3 px-4 border-b-2 transition-colors whitespace-nowrap ${
            activeTab === 'physical'
              ? 'border-[#00695c] text-[#00695c]'
              : 'border-transparent text-[#66716D] hover:text-[#252B29]'
          }`}
        >
          Physical Vitals & Assessments ({physicalAssessments.length})
        </button>
        <button
          onClick={() => setActiveTab('nutrition')}
          className={`py-3 px-4 border-b-2 transition-colors whitespace-nowrap ${
            activeTab === 'nutrition'
              ? 'border-[#00695c] text-[#00695c]'
              : 'border-transparent text-[#66716D] hover:text-[#252B29]'
          }`}
        >
          Nutrition ({nutrition.length})
        </button>
        <button
          onClick={() => setActiveTab('immunization')}
          className={`py-3 px-4 border-b-2 transition-colors whitespace-nowrap ${
            activeTab === 'immunization'
              ? 'border-[#00695c] text-[#00695c]'
              : 'border-transparent text-[#66716D] hover:text-[#252B29]'
          }`}
        >
          Immunization ({immunizations.length})
        </button>
      </div>

      {/* TAB 1: OVERVIEW & ACTIVE CARE DIRECTIVES */}
      {activeTab === 'overview' && (
        <div className="space-y-6">
          {/* Active Clinical Action Directives */}
          <Card className="p-5 bg-white border border-[#E3EAE7] shadow-sm">
            <h2 className="text-base font-bold text-[#131e1b] flex items-center gap-2 mb-3">
              <ShieldAlert className="w-4 h-4 text-[#00695c]" />
              Active Clinical Recommendations & Follow-up Plan ({actions.length})
            </h2>

            {actions.length === 0 ? (
              <EmptyState
                title="No Active Action Directives"
                message="This mother currently has no urgent clinical flags or pending action recommendations."
              />
            ) : (
              <div className="space-y-3">
                {actions.map((act) => (
                  <div
                    key={act.action_id}
                    className={`p-4 rounded-xl border text-xs transition-all ${
                      act.urgency === 'emergency'
                        ? 'bg-[#fff5f5] border-[#ffb4ab] text-[#93000a]'
                        : act.urgency === 'urgent'
                        ? 'bg-[#fffbf5] border-[#fed7aa] text-[#9a3412]'
                        : 'bg-[#f7fafc] border-[#bae6fd] text-[#0369a1]'
                    }`}
                  >
                    <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-2 mb-1.5">
                      <div className="flex items-center gap-2">
                        <span
                          className={`font-mono text-[10px] font-bold uppercase tracking-wider px-2 py-0.5 rounded ${
                            act.urgency === 'emergency'
                              ? 'bg-[#ba1a1a] text-white'
                              : act.urgency === 'urgent'
                              ? 'bg-[#ea580c] text-white'
                              : 'bg-[#0284c7] text-white'
                          }`}
                        >
                          {act.urgency}
                        </span>
                        <span className="font-bold text-sm text-[#131e1b]">
                          {act.trigger_observation}
                        </span>
                      </div>
                      <div className="flex items-center gap-2 text-[11px] text-[#66716D] font-mono">
                        <span>Timeframe: <strong>{act.timeframe}</strong></span>
                        <span>•</span>
                        <span>Responsible: <strong>{act.responsible_person}</strong></span>
                      </div>
                    </div>

                    <p className="text-xs font-medium text-[#252B29] mt-1 mb-2 leading-relaxed">
                      {act.action_text}
                    </p>

                    <div className="flex flex-wrap items-center justify-between gap-2 text-[11px] pt-2 border-t border-black/5 text-[#66716D]">
                      <span className="italic">"{act.explanation}"</span>
                      <span className="font-mono text-[10px]">
                        Guideline: {act.rule_source} ({act.rule_version})
                      </span>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </Card>

          {/* Quick Domain Summary Cards */}
          <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
            {/* Physical Vitals Summary */}
            <Card className="p-4 bg-white border border-[#E3EAE7]">
              <h3 className="text-xs font-semibold text-[#66716D] uppercase tracking-wider flex items-center gap-1.5 mb-2">
                <Activity className="w-3.5 h-3.5 text-[#00695c]" />
                Latest Physical Vitals
              </h3>
              {latestVisit?.systolic_bp ? (
                <div className="space-y-1 text-xs">
                  <div className="flex justify-between py-1 border-b border-[#F1F5F3]">
                    <span className="text-[#66716D]">Blood Pressure:</span>
                    <strong className="text-[#131e1b]">
                      {latestVisit.systolic_bp}/{latestVisit.diastolic_bp} mmHg
                    </strong>
                  </div>
                  <div className="flex justify-between py-1 border-b border-[#F1F5F3]">
                    <span className="text-[#66716D]">Blood Sugar:</span>
                    <strong className="text-[#131e1b]">
                      {latestVisit.blood_sugar !== null ? `${latestVisit.blood_sugar} mg/dL` : 'Not recorded'}
                    </strong>
                  </div>
                  <div className="flex justify-between py-1">
                    <span className="text-[#66716D]">BMI:</span>
                    <strong className="text-[#131e1b]">{latestVisit.bmi || 'N/A'}</strong>
                  </div>
                </div>
              ) : (
                <p className="text-xs text-[#87918D] italic py-2">No vitals recorded yet.</p>
              )}
            </Card>

            {/* Mental Health Summary */}
            <Card className="p-4 bg-white border border-[#E3EAE7]">
              <h3 className="text-xs font-semibold text-[#66716D] uppercase tracking-wider flex items-center gap-1.5 mb-2">
                <Brain className="w-3.5 h-3.5 text-[#673AB7]" />
                Latest PHQ-9 Screening
              </h3>
              {latestVisit?.total_score !== undefined && latestVisit?.total_score !== null ? (
                <div className="space-y-1 text-xs">
                  <div className="flex justify-between py-1 border-b border-[#F1F5F3]">
                    <span className="text-[#66716D]">PHQ-9 Score:</span>
                    <strong className="text-[#131e1b]">{latestVisit.total_score} / 27</strong>
                  </div>
                  <div className="flex justify-between py-1 border-b border-[#F1F5F3]">
                    <span className="text-[#66716D]">Severity:</span>
                    <strong className="text-[#673AB7]">{latestVisit.severity || 'Minimal'}</strong>
                  </div>
                  <div className="flex justify-between py-1">
                    <span className="text-[#66716D]">Safety Flag:</span>
                    <strong className={latestVisit.urgent_safety_flag ? 'text-[#ba1a1a]' : 'text-[#00695c]'}>
                      {latestVisit.urgent_safety_flag ? 'Positive (Q9 Flag)' : 'Negative (No Safety Flag)'}
                    </strong>
                  </div>
                </div>
              ) : (
                <p className="text-xs text-[#87918D] italic py-2">No PHQ-9 screening recorded.</p>
              )}
            </Card>

            {/* Nutrition & Immunization Summary */}
            <Card className="p-4 bg-white border border-[#E3EAE7]">
              <h3 className="text-xs font-semibold text-[#66716D] uppercase tracking-wider flex items-center gap-1.5 mb-2">
                <Apple className="w-3.5 h-3.5 text-[#00796B]" />
                Nutrition & Immunization
              </h3>
              <div className="space-y-1 text-xs">
                <div className="flex justify-between py-1 border-b border-[#F1F5F3]">
                  <span className="text-[#66716D]">Dietary Pattern:</span>
                  <strong className="capitalize text-[#131e1b]">
                    {latestNutrition?.dietary_pattern || 'Not assessed'}
                  </strong>
                </div>
                <div className="flex justify-between py-1 border-b border-[#F1F5F3]">
                  <span className="text-[#66716D]">Energy Adequacy:</span>
                  <strong className="text-[#131e1b]">
                    {latestNutrition?.energy_kcal ? `${latestNutrition.energy_kcal} kcal` : 'N/A'}
                  </strong>
                </div>
                <div className="flex justify-between py-1">
                  <span className="text-[#66716D]">Tetanus Doses:</span>
                  <strong className="text-[#131e1b]">
                    {immunizations.length > 0 ? `${immunizations.length} recorded` : 'Unrecorded'}
                  </strong>
                </div>
              </div>
            </Card>
          </div>
        </div>
      )}

      {/* TAB 2: VISIT HISTORY & LONGITUDINAL TIMELINE */}
      {activeTab === 'visits' && (
        <Card className="p-5 bg-white border border-[#E3EAE7] shadow-sm">
          <div className="flex items-center justify-between mb-4">
            <div>
              <h2 className="text-base font-bold text-[#131e1b] flex items-center gap-2">
                <Calendar className="w-4 h-4 text-[#00695c]" />
                Chronological Visit History & Longitudinal Encounters ({history.length})
              </h2>
              <p className="text-xs text-[#66716D] mt-0.5">
                Full antenatal and postpartum encounters logged by frontline healthcare workers.
              </p>
            </div>
          </div>

          {history.length === 0 ? (
            <EmptyState
              title="No Visits Recorded"
              message="This patient does not currently have any logged clinical visits or checkups in the database."
            />
          ) : (
            <div className="space-y-4">
              {history.map((v, idx) => {
                const isExpanded = !!expandedVisits[v.visit_id];
                return (
                  <div
                    key={v.visit_id}
                    className="border border-[#E3EAE7] rounded-xl overflow-hidden bg-white shadow-xs"
                  >
                    {/* Collapsible Visit Header */}
                    <div
                      onClick={() => toggleVisitExpand(v.visit_id)}
                      className="p-4 bg-[#FAFCFB] flex items-center justify-between cursor-pointer hover:bg-[#F5F7F6] transition-colors"
                    >
                      <div className="flex items-center gap-3">
                        <span className="w-7 h-7 rounded-full bg-[#E6F1EF] text-[#00695c] font-bold text-xs flex items-center justify-center font-mono">
                          #{history.length - idx}
                        </span>
                        <div>
                          <div className="flex items-center gap-2">
                            <span className="font-bold text-sm text-[#131e1b]">
                              Visit on {v.visit_date}
                            </span>
                            <span className="font-mono text-xs px-2 py-0.5 rounded bg-[#F1F5F3] text-[#252B29] capitalize">
                              {v.visit_type}
                            </span>
                            <span className="text-xs text-[#66716D]">
                              {v.trimester} {v.gestational_age ? `(Week ${v.gestational_age})` : ''}
                            </span>
                          </div>
                        </div>
                      </div>

                      <div className="flex items-center gap-4 text-xs">
                        {v.systolic_bp && (
                          <span className="font-mono font-medium text-[#252B29]">
                            BP: {v.systolic_bp}/{v.diastolic_bp} mmHg
                          </span>
                        )}
                        {v.total_score !== undefined && (
                          <span className="font-mono text-[#673AB7]">
                            PHQ-9: {v.total_score}/27 ({v.severity})
                          </span>
                        )}
                        {isExpanded ? (
                          <ChevronUp className="w-4 h-4 text-[#87918D]" />
                        ) : (
                          <ChevronDown className="w-4 h-4 text-[#87918D]" />
                        )}
                      </div>
                    </div>

                    {/* Expanded Detail Body */}
                    {isExpanded && (
                      <div className="p-4 border-t border-[#E3EAE7] space-y-4 text-xs">
                        {/* Vitals Grid */}
                        <div>
                          <h4 className="font-semibold text-[#66716D] uppercase tracking-wider text-[10px] mb-2">
                            Physical Measurements & Vitals
                          </h4>
                          <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 bg-[#F9FBFA] p-3 rounded-lg border border-[#E3EAE7]">
                            <div>
                              <span className="text-[#87918D] block">Blood Pressure:</span>
                              <strong className="text-[#131e1b]">
                                {v.systolic_bp ? `${v.systolic_bp}/${v.diastolic_bp} mmHg` : 'N/A'}
                              </strong>
                            </div>
                            <div>
                              <span className="text-[#87918D] block">Blood Sugar:</span>
                              <strong className="text-[#131e1b]">
                                {v.blood_sugar !== null ? `${v.blood_sugar} mg/dL` : 'N/A'}
                              </strong>
                            </div>
                            <div>
                              <span className="text-[#87918D] block">BMI:</span>
                              <strong className="text-[#131e1b]">{v.bmi || 'N/A'}</strong>
                            </div>
                            <div>
                              <span className="text-[#87918D] block">Heart Rate:</span>
                              <strong className="text-[#131e1b]">
                                {v.heart_rate ? `${v.heart_rate} bpm` : 'N/A'}
                              </strong>
                            </div>
                          </div>
                        </div>

                        {/* Mental Health & Contextual */}
                        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                          <div className="p-3 bg-[#EDE7F6]/40 rounded-lg border border-[#D1C4E9]">
                            <h4 className="font-bold text-[#512DA8] mb-1">
                              Mental Health Screening (PHQ-9)
                            </h4>
                            <p className="text-[#252B29]">
                              Score: <strong>{v.total_score} / 27</strong> • Severity: <strong>{v.severity}</strong>
                            </p>
                            <p className="text-[11px] text-[#512DA8] mt-1">
                              Safety status: {v.safety_message || 'Negative'}
                            </p>
                          </div>

                          <div className="p-3 bg-[#E0F2F1]/50 rounded-lg border border-[#B2DFDB]">
                            <h4 className="font-bold text-[#00695c] mb-1">
                              Contextual Risk Model (Random Forest)
                            </h4>
                            <p className="text-[#252B29]">
                              Risk Tier: <strong>{v.risk_category || 'Unassessed'}</strong> • Probability: <strong>{v.risk_probability ? `${(v.risk_probability * 100).toFixed(1)}%` : 'N/A'}</strong>
                            </p>
                            {v.explanation_text && (
                              <p className="text-[11px] text-[#004D40] mt-1 leading-relaxed">
                                {v.explanation_text}
                              </p>
                            )}
                          </div>
                        </div>
                      </div>
                    )}
                  </div>
                );
              })}
            </div>
          )}
        </Card>
      )}

      {/* TAB 3: MENTAL HEALTH & PHQ-9 */}
      {activeTab === 'mental_health' && (
        <Card className="p-5 bg-white border border-[#E3EAE7] shadow-sm space-y-5">
          <div>
            <h2 className="text-base font-bold text-[#131e1b] flex items-center gap-2">
              <Brain className="w-4 h-4 text-[#673AB7]" />
              Standardized PHQ-9 Maternal Mental Health Evaluation
            </h2>
            <p className="text-xs text-[#66716D] mt-0.5">
              Administered during frontline home visits to monitor depressive symptoms and acute safety flags.
            </p>
          </div>

          {/* Clinical Disclaimer Alert */}
          <div className="p-3.5 rounded-xl bg-[#EDE7F6] border border-[#D1C4E9] text-xs text-[#512DA8] flex items-start gap-2.5">
            <Info className="w-4 h-4 flex-shrink-0 mt-0.5" />
            <p className="leading-relaxed">
              <strong>Clinical Protocol Notice:</strong> The PHQ-9 is a standardized screening tool designed to alert frontline health workers to maternal emotional distress. It is a clinical decision aid, not a definitive psychiatric diagnosis. Positive findings require Medical Officer review.
            </p>
          </div>

          {/* Scores Overview */}
          {latestVisit?.total_score !== undefined ? (
            <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
              <div className="p-4 rounded-xl bg-[#FAFCFB] border border-[#E3EAE7]">
                <span className="text-xs font-semibold text-[#66716D] block">Latest PHQ-9 Total Score</span>
                <span className="text-3xl font-bold text-[#673AB7] block mt-1">
                  {latestVisit.total_score} <span className="text-xs text-[#87918D]">/ 27</span>
                </span>
                <span className="text-xs text-[#66716D] mt-1 block">
                  Severity Band: <strong>{latestVisit.severity}</strong>
                </span>
              </div>

              <div className="p-4 rounded-xl bg-[#FAFCFB] border border-[#E3EAE7]">
                <span className="text-xs font-semibold text-[#66716D] block">Acute Safety Flag (Q9)</span>
                <span className={`text-xl font-bold block mt-1 ${latestVisit.urgent_safety_flag ? 'text-[#ba1a1a]' : 'text-[#00695c]'}`}>
                  {latestVisit.urgent_safety_flag ? 'POSITIVE' : 'NEGATIVE'}
                </span>
                <span className="text-xs text-[#66716D] mt-1 block">
                  {latestVisit.safety_message || 'No acute safety flag'}
                </span>
              </div>

              <div className="p-4 rounded-xl bg-[#FAFCFB] border border-[#E3EAE7]">
                <span className="text-xs font-semibold text-[#66716D] block">Longitudinal Trajectory</span>
                <span className="text-xl font-bold text-[#252B29] block mt-1 capitalize">
                  {latestVisit.trend ? latestVisit.trend.replace('_', ' ') : 'Baseline'}
                </span>
                <span className="text-xs text-[#66716D] mt-1 block">
                  Score delta: {latestVisit.score_change !== null ? `${latestVisit.score_change} pts` : 'Initial screen'}
                </span>
              </div>
            </div>
          ) : (
            <EmptyState
              title="No PHQ-9 Screenings Recorded"
              message="This mother has not completed a PHQ-9 screening in the system."
            />
          )}
        </Card>
      )}

      {/* TAB 4: SHAP EXPLAINABILITY */}
      {activeTab === 'shap' && (
        <Card className="p-5 bg-white border border-[#E3EAE7] shadow-sm space-y-5">
          <div>
            <h2 className="text-base font-bold text-[#131e1b] flex items-center gap-2">
              <Sparkles className="w-4 h-4 text-[#00695c]" />
              Persisted TreeSHAP Explainability & Attribution Weights
            </h2>
            <p className="text-xs text-[#66716D] mt-0.5">
              Individual mathematical attributions explaining how vital signs influenced the maternal risk classifier.
            </p>
          </div>

          {/* Model Disclaimer */}
          <div className="p-3.5 rounded-xl bg-[#F5F7F6] border border-[#E3EAE7] text-xs text-[#66716D] flex items-start gap-2.5">
            <Info className="w-4 h-4 text-[#00695c] flex-shrink-0 mt-0.5" />
            <p className="leading-relaxed">
              <strong>Attribution Notice:</strong> SHAP values indicate how each feature shifted the AI model prediction relative to the baseline population average. They reflect mathematical contributions within the classifier, not biological causality.
            </p>
          </div>

          {explanations.length === 0 ? (
            <EmptyState
              title="No SHAP Explanations Persisted"
              message="No individual SHAP explanation records have been persisted for this patient's assessments. Explanations are generated when high-risk physical assessments are evaluated."
            />
          ) : (
            <div className="space-y-6">
              {explanations.map((expl) => {
                const shapValues = expl.shap_values || {};
                const entries = Object.entries(shapValues);
                // Sort by absolute attribution magnitude
                entries.sort((a, b) => Math.abs(b[1]) - Math.abs(a[1]));

                return (
                  <div key={expl.explanation_id} className="p-5 rounded-xl border border-[#E3EAE7] bg-[#FAFCFB] space-y-4">
                    <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-2 pb-3 border-b border-[#E3EAE7]">
                      <div>
                        <span className="font-bold text-sm text-[#131e1b]">
                          {expl.model_name} ({expl.model_version})
                        </span>
                        <div className="text-xs text-[#66716D] mt-0.5">
                          Predicted Class: <strong className={expl.prediction_class === 'High Risk' ? 'text-[#ba1a1a]' : 'text-[#00695c]'}>{expl.prediction_class}</strong> • Score: <strong>{(expl.prediction_score * 100).toFixed(1)}%</strong> • Base Value: <strong>{expl.base_value}</strong>
                        </div>
                      </div>
                      <span className="text-[11px] font-mono text-[#87918D]">
                        Computed: {expl.created_at.substring(0, 10)}
                      </span>
                    </div>

                    {/* SHAP Feature Waterfall / Bar representation */}
                    <div className="space-y-2">
                      <h4 className="text-xs font-semibold text-[#66716D] uppercase tracking-wider">
                        Feature Contributions to Risk Probability
                      </h4>
                      <div className="space-y-1.5">
                        {entries.map(([feature, val]) => {
                          const isPositive = val > 0;
                          const pctWidth = Math.min(100, Math.abs(val) * 300); // Scaled bar width
                          return (
                            <div key={feature} className="flex items-center gap-3 text-xs">
                              <span className="w-44 font-mono text-[#252B29] truncate" title={feature}>
                                {feature.replace('_', ' ')}
                              </span>
                              <div className="flex-1 flex items-center gap-2">
                                <div className="w-full bg-[#E3EAE7] h-2.5 rounded-full overflow-hidden flex">
                                  <div
                                    style={{ width: `${pctWidth}%` }}
                                    className={`h-full rounded-full ${
                                      isPositive ? 'bg-[#ba1a1a]' : 'bg-[#00695c]'
                                    }`}
                                  />
                                </div>
                                <span className={`w-14 font-mono text-right font-semibold ${isPositive ? 'text-[#ba1a1a]' : 'text-[#00695c]'}`}>
                                  {val > 0 ? `+${val.toFixed(4)}` : val.toFixed(4)}
                                </span>
                              </div>
                            </div>
                          );
                        })}
                      </div>
                    </div>

                    {/* Top features listed */}
                    {expl.top_features && expl.top_features.length > 0 && (
                      <div className="pt-2 text-xs text-[#66716D]">
                        <strong>Dominant Indicators:</strong> {expl.top_features.join(', ')}
                      </div>
                    )}
                  </div>
                );
              })}
            </div>
          )}
        </Card>
      )}

      {/* TAB 5: PHYSICAL HEALTH & ASSESSMENTS */}
      {activeTab === 'physical' && (
        <Card className="p-5 bg-white border border-[#E3EAE7] shadow-sm space-y-5">
          <div>
            <h2 className="text-base font-bold text-[#131e1b] flex items-center gap-2">
              <Activity className="w-4 h-4 text-[#00695c]" />
              Physical Vitals & Synced Offline Mobile Assessments ({physicalAssessments.length})
            </h2>
            <p className="text-xs text-[#66716D] mt-0.5">
              Records synced from mobile client with cryptographic UUID verification.
            </p>
          </div>

          {physicalAssessments.length === 0 ? (
            <EmptyState
              title="No Standalone Physical Assessments"
              message="No standalone physical assessment payloads have been synced for this patient."
            />
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full text-left text-xs border-collapse">
                <thead>
                  <tr className="border-b border-[#E3EAE7] text-[#66716D] font-semibold bg-[#FAFCFB]">
                    <th className="py-2.5 px-3">Date</th>
                    <th className="py-2.5 px-3">Blood Pressure</th>
                    <th className="py-2.5 px-3">Blood Sugar</th>
                    <th className="py-2.5 px-3">BMI</th>
                    <th className="py-2.5 px-3">Heart Rate</th>
                    <th className="py-2.5 px-3">Predicted Risk</th>
                    <th className="py-2.5 px-3">Source & Status</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-[#F1F5F3]">
                  {physicalAssessments.map((pa) => (
                    <tr key={pa.assessment_id} className="hover:bg-[#F9FBFA]">
                      <td className="py-2.5 px-3 font-mono">{pa.assessment_timestamp?.substring(0, 10)}</td>
                      <td className="py-2.5 px-3 font-bold text-[#131e1b]">
                        {pa.systolic_bp}/{pa.diastolic_bp} mmHg
                      </td>
                      <td className="py-2.5 px-3 font-mono">
                        {pa.blood_sugar} mg/dL
                      </td>
                      <td className="py-2.5 px-3">{pa.bmi}</td>
                      <td className="py-2.5 px-3">{pa.heart_rate} bpm</td>
                      <td className="py-2.5 px-3">
                        <span className={`px-2 py-0.5 rounded font-semibold ${
                          pa.prediction_label === 'High Risk' ? 'bg-[#ffdad6] text-[#93000a]' : 'bg-[#E6F1EF] text-[#00695c]'
                        }`}>
                          {pa.prediction_label} ({(pa.risk_probability * 100).toFixed(1)}%)
                        </span>
                      </td>
                      <td className="py-2.5 px-3 font-mono text-[10px] text-[#87918D]">
                        {pa.prediction_source} • {pa.sync_status}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </Card>
      )}

      {/* TAB 6: NUTRITION */}
      {activeTab === 'nutrition' && (
        <Card className="p-5 bg-white border border-[#E3EAE7] shadow-sm space-y-5">
          <div>
            <h2 className="text-base font-bold text-[#131e1b] flex items-center gap-2">
              <Apple className="w-4 h-4 text-[#00796B]" />
              Nutritional Assessments & ICMR-NIN 2020 Dietary Adequacy ({nutrition.length})
            </h2>
            <p className="text-xs text-[#66716D] mt-0.5">
              24-hour dietary intake evaluations, nutrient gap analysis, and maternal nutrition action plans.
            </p>
          </div>

          {nutrition.length === 0 ? (
            <EmptyState
              title="No Nutrition Assessments Recorded"
              message="This mother does not have any 24-hr recall nutrition evaluations recorded in the system."
            />
          ) : (
            <div className="space-y-6">
              {nutrition.map((nut) => (
                <div key={nut.assessment_id} className="p-4 rounded-xl border border-[#E3EAE7] bg-[#FAFCFB] space-y-4">
                  <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-2 pb-3 border-b border-[#E3EAE7]">
                    <div>
                      <span className="font-bold text-sm text-[#131e1b]">
                        Assessment Date: {nut.assessment_date}
                      </span>
                      <span className="text-xs text-[#66716D] ml-2 font-mono">
                        {nut.trimester} {nut.gestational_age ? `(Week ${nut.gestational_age})` : ''}
                      </span>
                    </div>
                    <span className="capitalize text-xs font-mono px-2 py-0.5 rounded bg-[#E6F1EF] text-[#00695c] font-semibold">
                      Pattern: {nut.dietary_pattern || 'Standard'}
                    </span>
                  </div>

                  {/* Nutrients Breakdown */}
                  <div className="grid grid-cols-2 sm:grid-cols-5 gap-3 bg-white p-3 rounded-lg border border-[#E3EAE7] text-xs">
                    <div>
                      <span className="text-[#87918D] block">Energy:</span>
                      <strong className="text-[#131e1b]">{nut.energy_kcal || 'N/A'} kcal</strong>
                    </div>
                    <div>
                      <span className="text-[#87918D] block">Protein:</span>
                      <strong className="text-[#131e1b]">{nut.protein_g || 'N/A'} g</strong>
                    </div>
                    <div>
                      <span className="text-[#87918D] block">Iron:</span>
                      <strong className="text-[#131e1b]">{nut.iron_mg || 'N/A'} mg</strong>
                    </div>
                    <div>
                      <span className="text-[#87918D] block">Folate:</span>
                      <strong className="text-[#131e1b]">{nut.folate_mcg || 'N/A'} mcg</strong>
                    </div>
                    <div>
                      <span className="text-[#87918D] block">Calcium:</span>
                      <strong className="text-[#131e1b]">{nut.calcium_mg || 'N/A'} mg</strong>
                    </div>
                  </div>

                  {/* Nutritional Gaps */}
                  {nut.gaps && nut.gaps.length > 0 && (
                    <div>
                      <h4 className="text-xs font-semibold text-[#ba1a1a] uppercase tracking-wider mb-1.5">
                        Identified Dietary Deficits
                      </h4>
                      <ul className="list-disc list-inside space-y-1 text-xs text-[#93000a] bg-[#fff5f5] p-3 rounded-lg border border-[#ffdad6]">
                        {nut.gaps.map((g, idx) => (
                          <li key={idx}>{g}</li>
                        ))}
                      </ul>
                    </div>
                  )}

                  {/* Recommendations */}
                  {nut.recommendations && nut.recommendations.length > 0 && (
                    <div>
                      <h4 className="text-xs font-semibold text-[#00695c] uppercase tracking-wider mb-1.5">
                        Prescribed Nutritional Interventions
                      </h4>
                      <ul className="space-y-1 text-xs text-[#252B29] bg-white p-3 rounded-lg border border-[#E3EAE7]">
                        {nut.recommendations.map((r, idx) => (
                          <li key={idx} className="flex items-start gap-1.5">
                            <span className="text-[#00695c] font-bold">•</span>
                            <span>{r}</span>
                          </li>
                        ))}
                      </ul>
                    </div>
                  )}
                </div>
              ))}
            </div>
          )}
        </Card>
      )}

      {/* TAB 7: IMMUNIZATION */}
      {activeTab === 'immunization' && (
        <Card className="p-5 bg-white border border-[#E3EAE7] shadow-sm space-y-5">
          <div>
            <h2 className="text-base font-bold text-[#131e1b] flex items-center gap-2">
              <Syringe className="w-4 h-4 text-[#00695c]" />
              Universal Immunization Programme (UIP) & Maternal Screenings ({immunizations.length + screenings.length})
            </h2>
            <p className="text-xs text-[#66716D] mt-0.5">
              Verification of maternal tetanus-diphtheria immunization milestones and mandatory infectious screenings.
            </p>
          </div>

          {immunizations.length === 0 && screenings.length === 0 ? (
            <EmptyState
              title="No Immunization or Screening Records"
              message="No vaccine administrations or screening tests have been logged for this patient."
            />
          ) : (
            <div className="space-y-6">
              {/* Vaccine Administrations */}
              {immunizations.length > 0 && (
                <div>
                  <h3 className="text-xs font-semibold text-[#66716D] uppercase tracking-wider mb-2">
                    Maternal Vaccine Administration Logs
                  </h3>
                  <div className="overflow-x-auto">
                    <table className="w-full text-left text-xs border-collapse">
                      <thead>
                        <tr className="border-b border-[#E3EAE7] text-[#66716D] font-semibold bg-[#FAFCFB]">
                          <th className="py-2.5 px-3">Vaccine Name</th>
                          <th className="py-2.5 px-3">Dose Number</th>
                          <th className="py-2.5 px-3">Status</th>
                          <th className="py-2.5 px-3">Date Administered</th>
                          <th className="py-2.5 px-3">Verification Source</th>
                          <th className="py-2.5 px-3">Next Due Date</th>
                        </tr>
                      </thead>
                      <tbody className="divide-y divide-[#F1F5F3]">
                        {immunizations.map((imm) => (
                          <tr key={imm.record_id} className="hover:bg-[#F9FBFA]">
                            <td className="py-2.5 px-3 font-bold text-[#131e1b]">{imm.vaccine_name}</td>
                            <td className="py-2.5 px-3">Dose {imm.dose_number}</td>
                            <td className="py-2.5 px-3">
                              <span className="capitalize px-2 py-0.5 rounded bg-[#E6F1EF] text-[#00695c] font-semibold">
                                {imm.status}
                              </span>
                            </td>
                            <td className="py-2.5 px-3 font-mono">{imm.administration_date || 'N/A'}</td>
                            <td className="py-2.5 px-3 capitalize">{imm.confirmation_source || 'MCP Card'}</td>
                            <td className="py-2.5 px-3 font-mono text-[#66716D]">{imm.next_due_date || 'N/A'}</td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                </div>
              )}

              {/* Maternal Infectious Screenings */}
              {screenings.length > 0 && (
                <div>
                  <h3 className="text-xs font-semibold text-[#66716D] uppercase tracking-wider mb-2">
                    Maternal Laboratory Screenings (HBsAg, Syphilis, Blood Group)
                  </h3>
                  <div className="overflow-x-auto">
                    <table className="w-full text-left text-xs border-collapse">
                      <thead>
                        <tr className="border-b border-[#E3EAE7] text-[#66716D] font-semibold bg-[#FAFCFB]">
                          <th className="py-2.5 px-3">Screening Type</th>
                          <th className="py-2.5 px-3">Status</th>
                          <th className="py-2.5 px-3">Result</th>
                          <th className="py-2.5 px-3">Screening Date</th>
                          <th className="py-2.5 px-3">Referral Status</th>
                        </tr>
                      </thead>
                      <tbody className="divide-y divide-[#F1F5F3]">
                        {screenings.map((sc) => (
                          <tr key={sc.screening_id} className="hover:bg-[#F9FBFA]">
                            <td className="py-2.5 px-3 font-bold text-[#131e1b]">{sc.screening_type}</td>
                            <td className="py-2.5 px-3 capitalize">{sc.screening_status}</td>
                            <td className="py-2.5 px-3 font-semibold text-[#00695c]">{sc.screening_result}</td>
                            <td className="py-2.5 px-3 font-mono">{sc.screening_date || 'N/A'}</td>
                            <td className="py-2.5 px-3 capitalize">{sc.referral_status || 'Not Required'}</td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                </div>
              )}
            </div>
          )}
        </Card>
      )}
    </div>
  );
};
