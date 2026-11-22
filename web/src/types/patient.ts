/**
 * patient.ts — TypeScript interfaces for patient records, clinical dossiers,
 * visit histories, and multi-domain assessments.
 */

export interface PatientListItem {
  patient_id: number;
  name: string | null;
  age: number | null;
  state: string | null;
  pregnancy_status: string;
  delivery_date: string | null;
  notes: string | null;
  created_at: string;
  client_patient_uuid: string | null;
  assigned_asha_id: string | null;
  total_visits?: number;
  last_visit_date?: string | null;
}

export interface PatientListResponse {
  patients: PatientListItem[];
}

export interface VisitHistoryItem {
  visit_id: number;
  visit_date: string;
  trimester: string;
  gestational_age?: number | null;
  delivery_date?: string | null;
  visit_type: string;
  notes?: string | null;
  // Screening / Mental Health
  screening_type?: string | null;
  total_score?: number | null;
  severity?: string | null;
  at_risk?: number | null;
  urgent_safety_flag?: number | null;
  screening_status?: string | null;
  safety_message?: string | null;
  // Contextual Risk
  model_name?: string | null;
  model_version?: string | null;
  risk_category?: string | null;
  risk_probability?: number | null;
  top_contributing_factors?: string[] | null;
  explanation_text?: string | null;
  // Longitudinal
  visit_count?: number | null;
  trend?: string | null;
  score_change?: number | null;
  risk_probability_change?: number | null;
  num_previous_elevated_screenings?: number | null;
  days_since_last_visit?: number | null;
  // Vitals
  systolic_bp?: number | null;
  diastolic_bp?: number | null;
  blood_sugar?: number | null;
  bmi?: number | null;
  heart_rate?: number | null;
  body_temp?: number | null;
  previous_complications?: number | null;
  preexisting_diabetes?: number | null;
  gestational_diabetes?: number | null;
}

export interface ActionRecommendationItem {
  action_id: string;
  patient_id: number;
  visit_id?: number | null;
  domain: string;
  trigger_observation: string;
  explanation: string;
  action_text: string;
  urgency: 'emergency' | 'urgent' | 'timely' | 'routine';
  responsible_person: string;
  timeframe: string;
  referral_required: number;
  status: string;
  outcome_notes?: string | null;
  completed_at?: string | null;
  rule_source: string;
  rule_version: string;
  created_at: string;
}

export interface PhysicalAssessmentItem {
  assessment_id: string;
  client_assessment_uuid: string;
  patient_id: number;
  visit_id?: number | null;
  age: number;
  systolic_bp: number;
  diastolic_bp: number;
  blood_sugar: number;
  body_temp?: number | null;
  bmi: number;
  heart_rate: number;
  previous_complications: number;
  preexisting_diabetes: number;
  gestational_diabetes: number;
  mental_health: number;
  predicted_risk: number;
  risk_probability: number;
  prediction_label: string;
  prediction_source: string;
  model_name: string;
  model_version: string;
  assessment_timestamp: string;
  created_at: string;
  synced_at: string;
  sync_status: string;
  explanation_status: string;
}

export interface PredictionExplanationItem {
  explanation_id: number;
  patient_id: number;
  visit_id?: number | null;
  assessment_id?: string | null;
  model_name: string;
  model_version: string;
  prediction_class: string;
  prediction_score: number;
  base_value: number;
  shap_values?: Record<string, number> | null;
  top_features?: string[] | null;
  limitations_disclaimer?: string | null;
  created_at: string;
}

export interface NutritionAssessmentItem {
  assessment_id: number;
  patient_id: number;
  visit_id?: number | null;
  assessment_date: string;
  gestational_age?: number | null;
  trimester?: string | null;
  height_cm?: number | null;
  current_weight_kg?: number | null;
  pre_pregnancy_weight_kg?: number | null;
  current_bmi?: number | null;
  pre_pregnancy_bmi?: number | null;
  energy_kcal?: number | null;
  carbohydrates_g?: number | null;
  protein_g?: number | null;
  fat_g?: number | null;
  fibre_g?: number | null;
  iron_mg?: number | null;
  folate_mcg?: number | null;
  calcium_mg?: number | null;
  vitamin_d_iu?: number | null;
  vitamin_b12_mcg?: number | null;
  dietary_pattern?: string | null;
  food_restrictions?: string | null;
  appetite_difficulty?: string | null;
  food_insecurity?: number | null;
  supplements_taken?: string[] | null;
  assessment_completeness?: string | null;
  gaps?: string[] | null;
  recommendations?: string[] | null;
  notes?: string | null;
  created_at: string;
}

export interface ImmunizationRecordItem {
  record_id: number;
  patient_id: number;
  visit_id?: number | null;
  vaccine_name: string;
  dose_number: number;
  status: string;
  administration_date?: string | null;
  confirmation_source?: string | null;
  card_verified?: number | null;
  next_due_date?: string | null;
  notes?: string | null;
  recorded_at: string;
  category?: string | null;
  season_label?: string | null;
}

export interface MaternalScreeningItem {
  screening_id: number;
  patient_id: number;
  visit_id?: number | null;
  screening_type: string;
  screening_date?: string | null;
  screening_status: string;
  screening_result: string;
  verification_source?: string | null;
  referral_status?: string | null;
  referral_date?: string | null;
  follow_up_notes?: string | null;
  clinical_concern_reported?: number | null;
  clinician_review_required?: number | null;
  recorded_at: string;
}

export interface ComprehensiveSummaryResponse {
  patient_id: number;
  name: string | null;
  age: number | null;
  state: string | null;
  pregnancy_status: string;
  gestational_age?: number | null;
  trimester?: string | null;
  total_visits: number;
  latest_visit_date?: string | null;
  generated_at: string;
  overall_health_status: string;
  overall_status_explanation: string;
  physical_health?: {
    has_data: boolean;
    latest_vitals?: {
      Age?: number;
      Systolic_BP?: number;
      Diastolic?: number;
      BS?: number;
      BMI?: number;
      Heart_Rate?: number;
    } | null;
    latest_blood_sugar?: number | null;
    latest_blood_sugar_unit?: string | null;
    latest_systolic_bp?: number | null;
    latest_diastolic_bp?: number | null;
    latest_bmi?: number | null;
    risk_level?: string | null;
    prediction_label?: string | null;
    risk_prediction?: number | null;
    contributing_factors?: string[] | null;
    shap_explanation?: {
      prediction_class?: string;
      prediction_score?: number;
      base_value?: number;
      shap_values?: Record<string, number>;
      top_features?: string[];
      limitations_disclaimer?: string;
    } | null;
    vitals_trajectory_summary?: string | null;
  } | null;
  mental_health?: {
    has_data: boolean;
    total_score?: number | null;
    severity?: string | null;
    urgent_safety_flag?: boolean | null;
    safety_message?: string | null;
    contextual_probability?: number | null;
    contextual_category?: string | null;
    longitudinal_trend?: string | null;
    score_change?: number | null;
    previous_elevated_screenings?: number | null;
  } | null;
  nutrition?: {
    has_data: boolean;
    assessment_date?: string | null;
    current_weight_kg?: number | null;
    current_bmi?: number | null;
    dietary_pattern?: string | null;
    food_insecurity?: boolean | null;
    gaps?: string[] | null;
    recommendations?: string[] | null;
  } | null;
  immunization?: {
    has_data: boolean;
    tetanus_status?: string | null;
    td1_administered?: boolean | null;
    td2_administered?: boolean | null;
    booster_administered?: boolean | null;
    next_action?: string | null;
  } | null;
  action_plan?: ActionRecommendationItem[] | null;
}
