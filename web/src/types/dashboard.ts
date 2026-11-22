export interface OverviewSummaryResponse {
  total_registered_patients: number;
  patients_requiring_attention: number;
  emergency_patient_count: number;
  urgent_patient_count: number;
  timely_patient_count: number;
  active_asha_count: number;
  assessment_count: number;
  reporting_period: {
    start_date?: string | null;
    end_date?: string | null;
    period?: string | null;
    description?: string;
  };
}

export interface DomainRiskDistribution {
  domain: string;
  categories: Record<string, number>;
  highest_risk_category: string;
  highest_risk_count: number;
  total_assessed: number;
  total_missing: number;
  safety_flags_count?: number | null;
}

export interface RiskSnapshotResponse {
  total_registered_patients: number;
  physical_risk: DomainRiskDistribution;
  contextual_risk: DomainRiskDistribution;
  mental_health: DomainRiskDistribution;
}

export interface PhysicalHealthSnapshot {
  patients_with_vitals: number;
  patients_missing_vitals: number;
  risk_distribution: Record<string, number>;
  elevated_bp_count: number;
  elevated_blood_sugar_count: number;
}

export interface MentalHealthSnapshot {
  patients_screened: number;
  patients_unscreened: number;
  severity_distribution: Record<string, number>;
  at_risk_count: number;
  safety_flags_count: number;
}

export interface NutritionSnapshot {
  patients_assessed: number;
  patients_unassessed: number;
  adequacy_summary: Record<string, number>;
  severe_gaps_count: number;
}

export interface ImmunizationSnapshot {
  td1_status: Record<string, number>;
  td2_status: Record<string, number>;
  td_booster_status: Record<string, number>;
  cohort_status: Record<string, number>;
}

export interface HealthSnapshotResponse {
  total_registered_patients: number;
  physical_health: PhysicalHealthSnapshot;
  mental_health: MentalHealthSnapshot;
  nutrition: NutritionSnapshot;
  immunization: ImmunizationSnapshot;
}

export interface TrendDomainFlags {
  physical_flagged: number;
  contextual_flagged: number;
  mental_health_flagged: number;
}

export interface TrendPeriodBucket {
  period_label: string;
  start_date: string;
  end_date: string;
  qualifying_assessments_count: number;
  distinct_patients_flagged: number;
  domain_flags: TrendDomainFlags;
}

export interface TrendsResponse {
  period_type: string;
  buckets: TrendPeriodBucket[];
}

export interface PriorityPatientItem {
  patient_id: number;
  name: string;
  age?: number | null;
  pregnancy_status: string;
  priority_level: 'emergency' | 'urgent' | 'timely';
  recommendation_title: string;
  action_text: string;
  domain: string;
  assessment_date?: string | null;
  assigned_asha_id?: string | null;
  asha_display_name?: string | null;
  action_id: string;
  navigation_url: string;
}

export interface PriorityPatientsResponse {
  priority_patients: PriorityPatientItem[];
  total_priority_count: number;
}

export interface BenchmarkIndicators {
  anc_4_plus_visits_pct: number;
  maternal_anemia_pct: number;
  td_coverage_pct: number;
  ifa_100_days_pct: number;
  institutional_delivery_pct: number;
  postnatal_check_48h_pct: number;
}

export interface BenchmarkProvenance {
  title: string;
  agency: string;
  url?: string;
  collection_period: string;
  population: string;
  retrieval_date?: string;
  known_limitations?: string;
}

export interface BenchmarkResponse {
  state: string;
  indicators: BenchmarkIndicators;
  provenance: BenchmarkProvenance;
}

export interface StatesResponse {
  states: string[];
  provenance: BenchmarkProvenance;
}
