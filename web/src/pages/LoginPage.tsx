import React, { useState } from 'react';
import { useNavigate, Navigate, Link } from 'react-router-dom';
import {
  Stethoscope,
  ArrowLeft,
  ArrowRight,
  Eye,
  EyeOff,
  Lock,
  UserCheck,
  AlertCircle,
  Sparkles,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { Button } from '../components/ui/Button';
import { Input } from '../components/ui/Input';

export const LoginPage: React.FC = () => {
  const navigate = useNavigate();
  const { isAuthenticated, login } = useAuth();

  const [emailOrId, setEmailOrId] = useState('');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [rememberId, setRememberId] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  // If already logged in, redirect straight to PHC Overview
  if (isAuthenticated) {
    return <Navigate to="/dashboard/overview" replace />;
  }

  const handleFillDemo = () => {
    setEmailOrId('doctor@matriaarogya.demo');
    setPassword('MO2026');
    setError(null);
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);

    if (!emailOrId.trim()) {
      setError('Please enter your Medical Officer ID or Email.');
      return;
    }
    if (!password) {
      setError('Please enter your password.');
      return;
    }

    setLoading(true);
    // Simulate instantaneous validation
    setTimeout(() => {
      const result = login(emailOrId, password);
      setLoading(false);
      if (result.success) {
        navigate('/dashboard/overview');
      } else {
        setError(result.error || 'Invalid credentials.');
      }
    }, 200);
  };

  return (
    <div className="min-h-screen bg-[#f1fcf7] text-[#252B29] flex flex-col font-sans">
      {/* Top Header Bar */}
      <header className="h-16 px-6 border-b border-[#E3EAE7] bg-[#f1fcf7] flex items-center justify-between">
        <Link to="/" className="flex items-center gap-3">
          <div className="w-8 h-8 rounded-lg bg-[#00695c] flex items-center justify-center text-white shadow-sm">
            <Stethoscope className="w-4 h-4 text-white" />
          </div>
          <div>
            <span className="font-semibold text-sm text-[#131e1b] tracking-tight block">
              MatriAarogya
            </span>
            <span className="text-[10px] font-mono uppercase tracking-wider text-[#66716D] block">
              Maternal Surveillance
            </span>
          </div>
        </Link>

        <Link
          to="/"
          className="text-xs font-medium text-[#66716D] hover:text-[#00695c] inline-flex items-center gap-1.5 transition-colors"
        >
          <ArrowLeft className="w-3.5 h-3.5" />
          <span>Back to Home</span>
        </Link>
      </header>

      {/* Main Two-Column Layout */}
      <main className="flex-1 flex items-center justify-center p-6 md:p-12">
        <div className="max-w-5xl w-full grid grid-cols-1 lg:grid-cols-12 gap-8 items-center">
          {/* Left Column: Platform Narrative & Illustration */}
          <div className="lg:col-span-7 space-y-6">
            <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-[#e8f3ee] border border-[#b4e0c6]">
              <span className="w-2 h-2 rounded-full bg-[#00695c]" />
              <span className="text-xs font-mono uppercase tracking-wider text-[#004f45] font-medium">
                PHC Surveillance Network
              </span>
              <span className="text-[#87918D] hidden sm:inline">|</span>
              <span className="text-xs text-[#66716D] hidden sm:inline">
                Continuous maternal care intelligence
              </span>
            </div>

            <div className="space-y-2">
              <span className="text-xs font-mono uppercase text-[#00695c] tracking-wider block font-medium">
                Medical Officer Portal
              </span>
              <h1 className="text-3xl sm:text-4xl font-semibold text-[#131e1b] tracking-tight">
                Welcome back.
              </h1>
              <p className="text-sm text-[#66716D] leading-relaxed max-w-lg">
                Sign in to access your PHC workspace and stay informed about longitudinal maternal health monitoring, patient risk indicators, and triage-ready clinical follow-ups.
              </p>
            </div>

            {/* Illustration Card */}
            <div className="bg-white rounded-2xl p-5 border border-[#E3EAE7] shadow-sm max-w-md">
              <img
                src="/assets/maternal_care_cycle.png"
                alt="Continuous Care Cycle"
                className="w-full h-auto object-contain max-h-[260px] mx-auto"
                onError={(e) => {
                  e.currentTarget.style.display = 'none';
                }}
              />
              <div className="mt-3 pt-3 border-t border-[#E3EAE7] flex justify-between items-center text-xs font-mono text-[#66716D]">
                <span className="flex items-center gap-1.5">
                  <span className="w-2 h-2 rounded-full bg-[#00695c]" />
                  Continuous Care Cycle
                </span>
                <span className="text-[#87918D]">Primary Health Centre</span>
              </div>
            </div>
          </div>

          {/* Right Column: Simulated Login Form Card */}
          <div className="lg:col-span-5">
            <div className="bg-white rounded-2xl p-7 border border-[#CDD8D3] shadow-sm space-y-5">
              <div>
                <h2 className="text-xl font-semibold text-[#131e1b] tracking-tight">
                  Medical Officer Login
                </h2>
                <p className="text-xs text-[#66716D] mt-1">
                  Sign in using your registered Medical Officer credentials.
                </p>
              </div>

              {/* Demo Credentials Pill & Autofill Button */}
              <div className="p-3 rounded-lg bg-[#e8f3ee] border border-[#b4e0c6] space-y-2">
                <div className="flex items-center justify-between">
                  <span className="text-[11px] font-mono uppercase font-semibold text-[#004f45] flex items-center gap-1">
                    <UserCheck className="w-3.5 h-3.5" /> Demo Credentials
                  </span>
                  <button
                    type="button"
                    onClick={handleFillDemo}
                    className="text-[11px] font-medium text-[#00695c] hover:underline inline-flex items-center gap-1"
                  >
                    <Sparkles className="w-3 h-3" /> Auto-fill
                  </button>
                </div>
                <div className="text-xs font-mono text-[#254d39] space-y-0.5">
                  <div>MO ID: <span className="font-semibold">MO-14-7589</span></div>
                  <div>Email: <span className="font-semibold">doctor@matriaarogya.demo</span></div>
                  <div>Password: <span className="font-semibold">MO2026</span></div>
                </div>
              </div>

              {/* Error Alert */}
              {error && (
                <div className="p-3 rounded-lg bg-[#ffdad6]/60 border border-[#ffdad6] flex items-start gap-2.5 text-xs text-[#ba1a1a]">
                  <AlertCircle className="w-4 h-4 flex-shrink-0 mt-0.5" />
                  <span>{error}</span>
                </div>
              )}

              {/* Login Form */}
              <form onSubmit={handleSubmit} className="space-y-4">
                <Input
                  label="Medical Officer ID or Email"
                  placeholder="e.g. MO-14-7589 or doctor@matriaarogya.demo"
                  value={emailOrId}
                  onChange={(e) => setEmailOrId(e.target.value)}
                  leftIcon={<Stethoscope className="w-4 h-4" />}
                  required
                />

                <Input
                  label="Password"
                  type={showPassword ? 'text' : 'password'}
                  placeholder="••••••••••••"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  leftIcon={<Lock className="w-4 h-4" />}
                  rightElement={
                    <button
                      type="button"
                      onClick={() => setShowPassword(!showPassword)}
                      className="text-[#87918D] hover:text-[#252B29] transition-colors p-1"
                    >
                      {showPassword ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
                    </button>
                  }
                  required
                />

                <div className="flex items-center justify-between text-xs pt-1">
                  <label className="flex items-center gap-2 cursor-pointer text-[#66716D]">
                    <input
                      type="checkbox"
                      checked={rememberId}
                      onChange={(e) => setRememberId(e.target.checked)}
                      className="rounded border-[#CDD8D3] text-[#00695c] focus:ring-[#168477]"
                    />
                    <span>Remember ID on this device</span>
                  </label>
                  <span className="text-[#87918D] cursor-not-allowed">
                    Reset access?
                  </span>
                </div>

                <Button
                  type="submit"
                  variant="primary"
                  size="lg"
                  loading={loading}
                  className="w-full mt-2"
                >
                  <span>Sign In to Surveillance</span>
                  <ArrowRight className="w-4 h-4 ml-1" />
                </Button>
              </form>

              <p className="text-[11px] text-[#87918D] text-center pt-2 border-t border-[#E3EAE7]">
                Demonstration-only frontend session gating. No clinical data is altered.
              </p>
            </div>
          </div>
        </div>
      </main>
    </div>
  );
};
