/**
 * patientService.ts — API service client for Patient Directory and Patient Clinical Dossier.
 */
import { apiFetch } from './apiClient';
import type {
  PatientListItem,
  PatientListResponse,
  VisitHistoryItem,
  ActionRecommendationItem,
  PhysicalAssessmentItem,
  PredictionExplanationItem,
  NutritionAssessmentItem,
  ImmunizationRecordItem,
  MaternalScreeningItem,
  ComprehensiveSummaryResponse,
} from '../types/patient';

export async function fetchPatients(): Promise<PatientListItem[]> {
  const res = await apiFetch<PatientListResponse>('/mental-health/patients');
  return res.patients || [];
}

export async function fetchPatient(patientId: number): Promise<PatientListItem> {
  return apiFetch<PatientListItem>(`/mental-health/patients/${patientId}`);
}

export async function fetchPatientHistory(patientId: number): Promise<VisitHistoryItem[]> {
  const res = await apiFetch<VisitHistoryItem[] | { visits: VisitHistoryItem[] }>(`/mental-health/patients/${patientId}/history`);
  if (Array.isArray(res)) return res;
  if (res && Array.isArray(res.visits)) return res.visits;
  return [];
}

export async function fetchPatientSummary(patientId: number): Promise<ComprehensiveSummaryResponse> {
  return apiFetch<ComprehensiveSummaryResponse>(`/summary/patients/${patientId}`);
}

export async function fetchPatientActions(patientId: number): Promise<ActionRecommendationItem[]> {
  const res = await apiFetch<ActionRecommendationItem[] | { actions: ActionRecommendationItem[] }>(`/guidance/patients/${patientId}/actions`);
  if (Array.isArray(res)) return res;
  if (res && Array.isArray(res.actions)) return res.actions;
  return [];
}

export async function fetchPatientPhysicalAssessments(patientId: number): Promise<PhysicalAssessmentItem[]> {
  const res = await apiFetch<PhysicalAssessmentItem[] | { assessments: PhysicalAssessmentItem[] }>(`/physical-health/patients/${patientId}/assessments`);
  if (Array.isArray(res)) return res;
  if (res && Array.isArray(res.assessments)) return res.assessments;
  return [];
}

export async function fetchPatientExplanations(patientId: number): Promise<PredictionExplanationItem[]> {
  const res = await apiFetch<PredictionExplanationItem[] | { explanations: PredictionExplanationItem[] }>(`/explainability/patients/${patientId}/explanations`);
  if (Array.isArray(res)) return res;
  if (res && Array.isArray(res.explanations)) return res.explanations;
  return [];
}

export async function fetchPatientNutrition(patientId: number): Promise<NutritionAssessmentItem[]> {
  const res = await apiFetch<NutritionAssessmentItem[] | { assessments: NutritionAssessmentItem[] }>(`/nutrition/patients/${patientId}/assessments`);
  if (Array.isArray(res)) return res;
  if (res && Array.isArray(res.assessments)) return res.assessments;
  return [];
}

export async function fetchPatientImmunizationRecords(patientId: number): Promise<ImmunizationRecordItem[]> {
  const res = await apiFetch<ImmunizationRecordItem[] | { records: ImmunizationRecordItem[] }>(`/immunization/patients/${patientId}/records`);
  if (Array.isArray(res)) return res;
  if (res && Array.isArray(res.records)) return res.records;
  return [];
}

export async function fetchPatientScreenings(patientId: number): Promise<MaternalScreeningItem[]> {
  const res = await apiFetch<MaternalScreeningItem[] | { screenings: MaternalScreeningItem[] }>(`/immunization/patients/${patientId}/screenings`);
  if (Array.isArray(res)) return res;
  if (res && Array.isArray(res.screenings)) return res.screenings;
  return [];
}
