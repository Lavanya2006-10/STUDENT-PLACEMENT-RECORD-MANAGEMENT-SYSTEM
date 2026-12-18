import React from 'react';
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import { AppLayout } from './components/AppLayout';
import { LoadingSpinner } from './components/LoadingSpinner';
import { LoginPage } from './pages/LoginPage';
import { RegisterPage } from './pages/RegisterPage';
import { DashboardPage } from './pages/DashboardPage';
import { StudentsPage } from './pages/StudentsPage';
import { CompaniesPage } from './pages/CompaniesPage';
import { DrivesPage } from './pages/DrivesPage';
import { ApplicationsPage } from './pages/ApplicationsPage';
import { StudentApplicationsPage } from './pages/StudentApplicationsPage';
import { StudentProfilePage } from './pages/StudentProfilePage';
import { ReportsPage } from './pages/ReportsPage';
import { NotificationsPage } from './pages/NotificationsPage';
import { AdminUsersAndLogsPage } from './pages/AdminUsersAndLogsPage';

function ProtectedRoute({ allowedRoles, children }) {
  const { user, loading } = useAuth();
  if (loading) return <LoadingSpinner label="Verifying session..." />;
  if (!user) return <Navigate to="/login" replace />;
  if (allowedRoles && !allowedRoles.includes(user.role)) {
    return <Navigate to="/dashboard" replace />;
  }
  return children;
}

function PublicOnlyRoute({ children }) {
  const { user, loading } = useAuth();
  if (loading) return <LoadingSpinner />;
  if (user) return <Navigate to="/dashboard" replace />;
  return children;
}

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route
            path="/login"
            element={
              <PublicOnlyRoute>
                <LoginPage />
              </PublicOnlyRoute>
            }
          />
          <Route
            path="/register"
            element={
              <PublicOnlyRoute>
                <RegisterPage />
              </PublicOnlyRoute>
            }
          />

          <Route
            path="/"
            element={
              <ProtectedRoute>
                <AppLayout />
              </ProtectedRoute>
            }
          >
            <Route index element={<Navigate to="/dashboard" replace />} />
            <Route path="dashboard" element={<DashboardPage />} />

            <Route
              path="students"
              element={
                <ProtectedRoute allowedRoles={['ADMIN', 'PLACEMENT_OFFICER']}>
                  <StudentsPage />
                </ProtectedRoute>
              }
            />
            <Route path="companies" element={<CompaniesPage />} />
            <Route path="drives" element={<DrivesPage />} />
            <Route
              path="applications"
              element={
                <ProtectedRoute allowedRoles={['ADMIN', 'PLACEMENT_OFFICER']}>
                  <ApplicationsPage />
                </ProtectedRoute>
              }
            />
            <Route
              path="reports"
              element={
                <ProtectedRoute allowedRoles={['ADMIN', 'PLACEMENT_OFFICER']}>
                  <ReportsPage />
                </ProtectedRoute>
              }
            />
            <Route
              path="admin"
              element={
                <ProtectedRoute allowedRoles={['ADMIN']}>
                  <AdminUsersAndLogsPage />
                </ProtectedRoute>
              }
            />

            <Route
              path="student/profile"
              element={
                <ProtectedRoute allowedRoles={['STUDENT']}>
                  <StudentProfilePage />
                </ProtectedRoute>
              }
            />
            <Route
              path="student/applications"
              element={
                <ProtectedRoute allowedRoles={['STUDENT']}>
                  <StudentApplicationsPage />
                </ProtectedRoute>
              }
            />

            <Route path="notifications" element={<NotificationsPage />} />
          </Route>

          <Route path="*" element={<Navigate to="/dashboard" replace />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}
