import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import LoadingSpinner from './LoadingSpinner';

export default function ProtectedRoute({ children, allowedRole }) {
  const { isAuthenticated, user, loading } = useAuth();
  const location = useLocation();

  if (loading) {
    return <LoadingSpinner label="Checking session..." />;
  }

  if (!isAuthenticated) {
    return <Navigate to="/login" replace state={{ from: location }} />;
  }

  if (allowedRole && user?.role !== allowedRole) {
    const redirect =
      user?.role === 'ROLE_WORKER' ? '/worker/dashboard' : '/workgiver/dashboard';
    return <Navigate to={redirect} replace />;
  }

  return children;
}
