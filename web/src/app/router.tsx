import { createBrowserRouter, Navigate } from 'react-router-dom';
import { PublicLayout } from '../components/layout/PublicLayout';
import { DashboardLayout } from '../components/layout/DashboardLayout';
import { LandingPage } from '../pages/LandingPage';
import { LoginPage } from '../pages/LoginPage';
import { PHCOverviewPage } from '../pages/PHCOverviewPage';
import { RiskSurveillancePage } from '../pages/RiskSurveillancePage';
import { PatientDirectoryPage } from '../pages/PatientDirectoryPage';
import { PatientDetailPage } from '../pages/PatientDetailPage';

export const router = createBrowserRouter([
  // Public Routes
  {
    path: '/',
    element: <PublicLayout />,
    children: [
      {
        index: true,
        element: <LandingPage />,
      },
      {
        path: 'login',
        element: <LoginPage />,
      },
    ],
  },

  // Protected Dashboard Routes
  {
    path: '/dashboard',
    element: <DashboardLayout />,
    children: [
      {
        index: true,
        element: <Navigate to="/dashboard/overview" replace />,
      },
      {
        path: 'overview',
        element: <PHCOverviewPage />,
      },
      {
        path: 'risk-surveillance',
        element: <RiskSurveillancePage />,
      },
      {
        path: 'patients',
        element: <PatientDirectoryPage />,
      },
      {
        path: 'patients/:patientId',
        element: <PatientDetailPage />,
      },
    ],
  },

  // Catch-all Redirect
  {
    path: '*',
    element: <Navigate to="/" replace />,
  },
]);
