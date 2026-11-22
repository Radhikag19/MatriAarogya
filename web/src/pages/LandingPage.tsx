import React from 'react';
import { Link } from 'react-router-dom';
import {
  Stethoscope,
  HeartPulse,
  Brain,
  Network,
  Apple,
  Syringe,
  ClipboardList,
  ArrowRight,
  ShieldCheck,
  CheckCircle2,
  ChevronDown,
} from 'lucide-react';

export const LandingPage: React.FC = () => {
  const scrollToSection = (id: string) => {
    const el = document.getElementById(id);
    if (el) {
      el.scrollIntoView({ behavior: 'smooth' });
    }
  };

  const capabilities = [
    {
      title: 'Physical Health Monitoring',
      desc: 'Maternal vitals tracking, blood pressure & glucose surveillance, and physiological risk prediction model.',
      icon: <HeartPulse className="w-5 h-5 text-[#00695c]" />,
      domain: 'Domain 01',
    },
    {
      title: 'Mental Health Screening',
      desc: 'Standardized PHQ-9 depression screening protocol, longitudinal score tracking, and acute Question 9 safety flags.',
      icon: <Brain className="w-5 h-5 text-[#2b6480]" />,
      domain: 'Domain 02',
    },
    {
      title: 'Contextual Risk Assessment',
      desc: 'Random Forest socio-demographic model evaluating living determinants, obstetric history, and baseline vulnerability.',
      icon: <Network className="w-5 h-5 text-[#254d39]" />,
      domain: 'Domain 03',
    },
    {
      title: 'Nutrition Assessment',
      desc: '24-hour dietary intake monitoring, ICMR-NIN 2020 RDA adequacy evaluation, and micronutrient gap identification.',
      icon: <Apple className="w-5 h-5 text-[#00695c]" />,
      domain: 'Domain 04',
    },
    {
      title: 'Immunization Tracking',
      desc: 'Td-1, Td-2, and Td-Booster maternal vaccination schedules, eligibility validation, and screening registers.',
      icon: <Syringe className="w-5 h-5 text-[#2b6480]" />,
      domain: 'Domain 05',
    },
    {
      title: 'Clinical Follow-up & Triage',
      desc: 'Evidence-based action recommendations, prioritized care plans, and longitudinal maternal welfare tracking.',
      icon: <ClipboardList className="w-5 h-5 text-[#254d39]" />,
      domain: 'Workflow Capability',
    },
  ];

  const workflowSteps = [
    {
      step: '01',
      title: 'Patient Intake & Registration',
      role: 'Frontline Level',
      desc: 'Frontline recording of maternal identification, obstetric baseline, and demographic parameters.',
    },
    {
      step: '02',
      title: 'Multi-Domain Assessments',
      role: 'Data Collection',
      desc: 'Capturing maternal vitals, standardized PHQ-9 responses, dietary intake, and immunization records.',
    },
    {
      step: '03',
      title: 'Clinical Risk Evaluation',
      role: 'Decision Support',
      desc: 'Independent evaluation by trained physical and contextual predictive models without black-box opacity.',
    },
    {
      step: '04',
      title: 'PHC Medical Officer Review',
      role: 'Clinical Oversight',
      desc: 'Primary clinical dashboard monitoring, urgency triage, and evidence-based recommendation approval.',
    },
    {
      step: '05',
      title: 'Informed Interventions',
      role: 'Follow-up Care',
      desc: 'Targeted home visits, clinical referrals, and timely interventions to safeguard mother and infant.',
    },
  ];

  return (
    <div className="min-h-screen bg-[#f1fcf7] text-[#252B29] flex flex-col font-sans">
      {/* ── A. Navigation / Header ────────────────────────────────────────────── */}
      <header className="sticky top-0 z-30 bg-[#f1fcf7]/95 backdrop-blur-sm border-b border-[#E3EAE7]">
        <div className="max-w-7xl mx-auto px-6 h-16 flex items-center justify-between">
          {/* Logo & Brand */}
          <Link to="/" className="flex items-center gap-3">
            <div className="w-9 h-9 rounded-lg bg-[#00695c] flex items-center justify-center text-white shadow-sm">
              <Stethoscope className="w-5 h-5 text-white" />
            </div>
            <div>
              <span className="font-semibold text-base text-[#131e1b] tracking-tight block">
                MatriAarogya
              </span>
              <span className="text-[10px] font-mono uppercase tracking-wider text-[#66716D] block">
                Maternal Healthcare Surveillance
              </span>
            </div>
          </Link>

          {/* Navigation Links */}
          <nav className="hidden md:flex items-center gap-8 text-sm font-medium text-[#66716D]">
            <button
              onClick={() => scrollToSection('about')}
              className="hover:text-[#00695c] transition-colors"
            >
              About Platform
            </button>
            <button
              onClick={() => scrollToSection('capabilities')}
              className="hover:text-[#00695c] transition-colors"
            >
              Clinical Capabilities
            </button>
            <button
              onClick={() => scrollToSection('workflow')}
              className="hover:text-[#00695c] transition-colors"
            >
              Surveillance Workflow
            </button>
          </nav>

          {/* Medical Officer Login CTA */}
          <Link
            to="/login"
            className="h-[38px] px-4 rounded-md bg-[#00695c] hover:bg-[#00574D] active:bg-[#004C43] text-white text-sm font-medium transition-colors inline-flex items-center gap-2 shadow-sm"
          >
            <span>Medical Officer Login</span>
            <ArrowRight className="w-4 h-4" />
          </Link>
        </div>
      </header>

      {/* ── B. Hero Section ─────────────────────────────────────────────────── */}
      <section id="about" className="pt-16 pb-20 px-6 max-w-7xl mx-auto w-full">
        <div className="grid grid-cols-1 lg:grid-cols-12 gap-12 items-center">
          {/* Hero Left Copy */}
          <div className="lg:col-span-7 space-y-6">
            <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-[#e8f3ee] border border-[#b4e0c6]">
              <span className="w-2 h-2 rounded-full bg-[#00695c]" />
              <span className="text-xs font-mono uppercase tracking-wider text-[#004f45] font-medium">
                Maternal &amp; Mental Healthcare Platform
              </span>
            </div>

            <h1 className="text-3xl sm:text-4xl lg:text-5xl font-semibold text-[#131e1b] tracking-tight leading-[1.15]">
              Smarter Maternal Healthcare Monitoring
            </h1>

            <p className="text-base sm:text-lg text-[#66716D] leading-relaxed max-w-2xl">
              A unified platform for maternal health assessment, risk monitoring and clinical follow-up,
              bringing physical, mental and nutritional health information together into one connected surveillance workflow.
            </p>

            {/* CTAs */}
            <div className="flex flex-wrap items-center gap-4 pt-2">
              <Link
                to="/login"
                className="h-11 px-6 rounded-md bg-[#00695c] hover:bg-[#00574D] text-white font-medium text-sm transition-colors inline-flex items-center gap-2 shadow-sm"
              >
                <span>Medical Officer Login</span>
                <ArrowRight className="w-4 h-4" />
              </Link>
              <button
                onClick={() => scrollToSection('capabilities')}
                className="h-11 px-6 rounded-md bg-white hover:bg-[#F1F5F3] text-[#252B29] font-medium text-sm transition-colors border border-[#CDD8D3] inline-flex items-center gap-2"
              >
                <span>Explore Platform</span>
                <ChevronDown className="w-4 h-4 text-[#87918D]" />
              </button>
            </div>

            <div className="pt-4 flex items-center gap-6 text-xs text-[#87918D] font-mono">
              <span className="flex items-center gap-1.5">
                <CheckCircle2 className="w-4 h-4 text-[#668F78]" /> 5 Clinical Domains + Follow-up Triage Workflow
              </span>
              <span className="flex items-center gap-1.5">
                <ShieldCheck className="w-4 h-4 text-[#668F78]" /> Evidence-Based Care
              </span>
            </div>
          </div>

          {/* Hero Right Visual: Continuous Care Cycle */}
          <div className="lg:col-span-5 flex justify-center">
            <div className="w-full max-w-md bg-white rounded-2xl p-6 border border-[#E3EAE7] shadow-sm relative overflow-hidden text-center">
              <img
                src="/assets/maternal_care_cycle.png"
                alt="Continuous Maternal Care Cycle"
                className="w-full h-auto object-contain max-h-[340px] mx-auto"
                onError={(e) => {
                  // Fallback if image path fails
                  e.currentTarget.style.display = 'none';
                }}
              />
              <div className="mt-4 pt-3 border-t border-[#E3EAE7] flex justify-between items-center text-xs font-mono text-[#66716D]">
                <span className="flex items-center gap-1.5">
                  <span className="w-2 h-2 rounded-full bg-[#00695c]" />
                  Continuous Care Cycle
                </span>
                <span className="text-[#87918D]">Primary Health Centre</span>
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* ── C. Clinical Capabilities ────────────────────────────────────────── */}
      <section id="capabilities" className="py-16 px-6 bg-white border-y border-[#E3EAE7]">
        <div className="max-w-7xl mx-auto space-y-10">
          <div className="text-center max-w-2xl mx-auto space-y-2">
            <span className="text-xs font-mono uppercase tracking-wider text-[#00695c] font-medium">
              Holistic Care Model
            </span>
            <h2 className="text-2xl sm:text-3xl font-semibold text-[#131e1b] tracking-tight">
              Care that looks beyond individual check-ups
            </h2>
            <p className="text-sm text-[#66716D]">
              Maternal wellbeing involves multiple interconnected dimensions. MatriAarogya provides a unified view of these dimensions to support timely clinical attention.
            </p>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            {capabilities.map((cap, idx) => (
              <div
                key={idx}
                className="p-6 rounded-xl bg-[#F5F7F6]/60 border border-[#E3EAE7] hover:border-[#CDD8D3] hover:bg-white transition-all space-y-3"
              >
                <div className="flex items-center justify-between">
                  <div className="w-9 h-9 rounded-lg bg-white border border-[#E3EAE7] flex items-center justify-center">
                    {cap.icon}
                  </div>
                  <span className="text-[11px] font-mono text-[#87918D] uppercase tracking-wider">
                    {cap.domain}
                  </span>
                </div>
                <h3 className="text-base font-semibold text-[#131e1b]">{cap.title}</h3>
                <p className="text-xs text-[#66716D] leading-relaxed">{cap.desc}</p>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* ── D. Platform Surveillance Workflow ───────────────────────────────── */}
      <section id="workflow" className="py-20 px-6 max-w-7xl mx-auto w-full space-y-12">
        <div className="text-center max-w-2xl mx-auto space-y-2">
          <span className="text-xs font-mono uppercase tracking-wider text-[#00695c] font-medium">
            Continuous Surveillance Layer
          </span>
          <h2 className="text-2xl sm:text-3xl font-semibold text-[#131e1b] tracking-tight">
            Connected from field visits to clinical oversight
          </h2>
          <p className="text-sm text-[#66716D]">
            How frontline data collection connects seamlessly to medical officer assessment and timely intervention across the public health hierarchy.
          </p>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-5 gap-4">
          {workflowSteps.map((step, idx) => (
            <div
              key={idx}
              className="p-5 rounded-xl bg-white border border-[#E3EAE7] flex flex-col justify-between space-y-3 relative"
            >
              <div>
                <div className="flex items-center justify-between mb-2">
                  <span className="text-xs font-mono font-bold text-[#00695c] px-2 py-0.5 rounded bg-[#e8f3ee] border border-[#b4e0c6]">
                    {step.step}
                  </span>
                  <span className="text-[10px] font-mono text-[#87918D] uppercase">
                    {step.role}
                  </span>
                </div>
                <h4 className="text-sm font-semibold text-[#131e1b] mb-1">{step.title}</h4>
                <p className="text-xs text-[#66716D] leading-relaxed">{step.desc}</p>
              </div>
            </div>
          ))}
        </div>
      </section>

      {/* ── Callout Banner ─────────────────────────────────────────────────── */}
      <section className="py-12 px-6 max-w-4xl mx-auto w-full">
        <div className="rounded-2xl p-8 sm:p-10 bg-white border border-[#CDD8D3] shadow-sm text-center space-y-4">
          <span className="text-xs font-mono uppercase tracking-wider text-[#00695c] font-medium">
            Primary Health Centre Architecture
          </span>
          <h3 className="text-2xl sm:text-3xl font-semibold text-[#131e1b] tracking-tight">
            Supporting better-informed maternal healthcare.
          </h3>
          <p className="text-sm text-[#66716D] max-w-xl mx-auto leading-relaxed">
            A connected platform for monitoring maternal wellbeing and supporting frontline healthcare teams with verifiable surveillance.
          </p>
          <div className="pt-2">
            <Link
              to="/login"
              className="h-11 px-6 rounded-md bg-[#00695c] hover:bg-[#00574D] text-white font-medium text-sm transition-colors inline-flex items-center gap-2 shadow-sm"
            >
              <span>Continue to Medical Officer Login</span>
              <ArrowRight className="w-4 h-4" />
            </Link>
          </div>
        </div>
      </section>

      {/* ── E. Footer ───────────────────────────────────────────────────────── */}
      <footer className="mt-auto py-8 px-6 bg-white border-t border-[#E3EAE7] text-xs text-[#87918D]">
        <div className="max-w-7xl mx-auto flex flex-col sm:flex-row items-center justify-between gap-4">
          <div className="flex items-center gap-2">
            <span className="font-semibold text-[#252B29]">MatriAarogya</span>
            <span>• Maternal Healthcare Monitoring &amp; Clinical Decision Support</span>
          </div>
          <div className="flex items-center gap-6">
            <button
              onClick={() => window.scrollTo({ top: 0, behavior: 'smooth' })}
              className="hover:text-[#00695c] transition-colors"
            >
              Back to top
            </button>
            <Link to="/login" className="text-[#00695c] font-medium hover:underline">
              Medical Officer Login
            </Link>
          </div>
        </div>
      </footer>
    </div>
  );
};
