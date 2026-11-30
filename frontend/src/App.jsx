import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import ProtectedRoute from './components/ProtectedRoute';
import HomePage from './pages/HomePage';
import LoginPage from './pages/LoginPage';
import RegisterPage from './pages/RegisterPage';
import WorkerDashboard from './pages/worker/WorkerDashboard';
import WorkerProfilePage from './pages/worker/WorkerProfilePage';
import WorkerJobsPage from './pages/worker/WorkerJobsPage';
import WorkerJobDetailRoute from './pages/worker/WorkerJobDetailRoute';
import WorkerApplicationsPage from './pages/worker/WorkerApplicationsPage';
import WorkerActiveJobsPage from './pages/worker/WorkerActiveJobsPage';
import WorkerCompletedJobsPage from './pages/worker/WorkerCompletedJobsPage';
import WorkerRatingsPage from './pages/worker/WorkerRatingsPage';
import WorkGiverDashboard from './pages/workgiver/WorkGiverDashboard';
import WorkGiverProfilePage from './pages/workgiver/WorkGiverProfilePage';
import WorkGiverJobsPage from './pages/workgiver/WorkGiverJobsPage';
import CreateJobPage from './pages/workgiver/CreateJobPage';
import WorkGiverJobDetailRoute from './pages/workgiver/WorkGiverJobDetailRoute';
import WorkGiverJobApplicationsRoute from './pages/workgiver/WorkGiverJobApplicationsRoute';
import WorkGiverActiveJobsPage from './pages/workgiver/WorkGiverActiveJobsPage';
import WorkGiverCompletedJobsPage from './pages/workgiver/WorkGiverCompletedJobsPage';
import './App.css';

function RootRedirect() {
  const { isAuthenticated, user, loading } = useAuth();
  if (loading) return null;
  if (!isAuthenticated) return <Navigate to="/login" replace />;
  return (
    <Navigate
      to={user.role === 'ROLE_WORKER' ? '/worker/dashboard' : '/workgiver/dashboard'}
      replace
    />
  );
}

function AppRoutes() {
  return (
    <Routes>
      <Route path="/" element={<HomePage />} />
      <Route path="/login" element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage />} />
      <Route
        path="/worker/dashboard"
        element={
          <ProtectedRoute allowedRole="ROLE_WORKER">
            <WorkerDashboard />
          </ProtectedRoute>
        }
      />
      <Route
        path="/worker/profile"
        element={
          <ProtectedRoute allowedRole="ROLE_WORKER">
            <WorkerProfilePage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/worker/jobs"
        element={
          <ProtectedRoute allowedRole="ROLE_WORKER">
            <WorkerJobsPage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/worker/jobs/active"
        element={
          <ProtectedRoute allowedRole="ROLE_WORKER">
            <WorkerActiveJobsPage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/worker/jobs/completed"
        element={
          <ProtectedRoute allowedRole="ROLE_WORKER">
            <WorkerCompletedJobsPage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/worker/jobs/:id"
        element={
          <ProtectedRoute allowedRole="ROLE_WORKER">
            <WorkerJobDetailRoute />
          </ProtectedRoute>
        }
      />
      <Route
        path="/worker/ratings"
        element={
          <ProtectedRoute allowedRole="ROLE_WORKER">
            <WorkerRatingsPage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/worker/applications"
        element={
          <ProtectedRoute allowedRole="ROLE_WORKER">
            <WorkerApplicationsPage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/workgiver/dashboard"
        element={
          <ProtectedRoute allowedRole="ROLE_WORK_GIVER">
            <WorkGiverDashboard />
          </ProtectedRoute>
        }
      />
      <Route
        path="/workgiver/profile"
        element={
          <ProtectedRoute allowedRole="ROLE_WORK_GIVER">
            <WorkGiverProfilePage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/workgiver/jobs"
        element={
          <ProtectedRoute allowedRole="ROLE_WORK_GIVER">
            <WorkGiverJobsPage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/workgiver/jobs/create"
        element={
          <ProtectedRoute allowedRole="ROLE_WORK_GIVER">
            <CreateJobPage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/workgiver/jobs/active"
        element={
          <ProtectedRoute allowedRole="ROLE_WORK_GIVER">
            <WorkGiverActiveJobsPage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/workgiver/jobs/completed"
        element={
          <ProtectedRoute allowedRole="ROLE_WORK_GIVER">
            <WorkGiverCompletedJobsPage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/workgiver/jobs/:id/applications"
        element={
          <ProtectedRoute allowedRole="ROLE_WORK_GIVER">
            <WorkGiverJobApplicationsRoute />
          </ProtectedRoute>
        }
      />
      <Route
        path="/workgiver/jobs/:id"
        element={
          <ProtectedRoute allowedRole="ROLE_WORK_GIVER">
            <WorkGiverJobDetailRoute />
          </ProtectedRoute>
        }
      />
      <Route path="/dashboard" element={<RootRedirect />} />
    </Routes>
  );
}

function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <AppRoutes />
      </AuthProvider>
    </BrowserRouter>
  );
}

export default App;
