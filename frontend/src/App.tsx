/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

import { useEffect } from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import { LanguageProvider } from './context/LanguageContext';
import { ErrorBoundary } from './components/ErrorBoundary';
import { AppLayout } from './components/AppLayout';
import { LandingPage } from './pages/LandingPage';
import { LoginPage } from './pages/LoginPage';
import { SetupPasswordPage } from './pages/SetupPasswordPage';
import { Dashboard } from './pages/Dashboard';
import { InvitationManagement } from './pages/InvitationManagement';
import { UserManagement } from './pages/UserManagement';
import { AthleteRegistration } from './pages/AthleteRegistration';

function PrivateRoute({ children }: { children: React.ReactNode }) {
  const { isAuthenticated, sessionExpiresAt, logout } = useAuth();
  const isExpired = sessionExpiresAt !== null && sessionExpiresAt < new Date();

  useEffect(() => {
    if (isAuthenticated && isExpired) logout('expired');
  }, [isAuthenticated, isExpired, logout]);

  if (!isAuthenticated || isExpired) return <Navigate to="/login" />;
  return <>{children}</>;
}

export default function App() {
  return (
    <ErrorBoundary>
      <LanguageProvider>
        <AuthProvider>
          <BrowserRouter>
            <Routes>
              {/* Public */}
              <Route path="/" element={<LandingPage />} />
              <Route path="/login" element={<LoginPage />} />
              <Route path="/setup-password" element={<SetupPasswordPage />} />
              <Route path="/register" element={<AthleteRegistration />} />

              {/* Authenticated */}
              <Route path="/dashboard" element={<PrivateRoute><AppLayout><Dashboard /></AppLayout></PrivateRoute>} />
              <Route path="/invitations" element={<PrivateRoute><AppLayout><InvitationManagement /></AppLayout></PrivateRoute>} />
              <Route path="/users" element={<PrivateRoute><AppLayout><UserManagement /></AppLayout></PrivateRoute>} />

              {/* Fallback */}
              <Route path="*" element={<Navigate to="/" />} />
            </Routes>
          </BrowserRouter>
        </AuthProvider>
      </LanguageProvider>
    </ErrorBoundary>
  );
}
