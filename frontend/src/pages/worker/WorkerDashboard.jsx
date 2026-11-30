import { Link } from 'react-router-dom';
import Navbar from '../../components/Navbar';
import { useAuth } from '../../context/AuthContext';

export default function WorkerDashboard() {
  const { user } = useAuth();

  return (
    <div className="app-shell">
      <Navbar />
      <main className="page-content">
        <div className="page-header">
          <h1>Worker Dashboard</h1>
          <p>Welcome, {user?.name}</p>
        </div>
        <div className="dashboard-card">
          <p>Browse open jobs, track applications, and manage active work from here.</p>
          <div className="dashboard-actions">
            <Link className="btn-primary" to="/worker/jobs">
              Browse jobs
            </Link>
            <Link className="btn-secondary" to="/worker/applications">
              My applications
            </Link>
            <Link className="btn-secondary" to="/worker/jobs/active">
              Active jobs
            </Link>
            <Link className="btn-secondary" to="/worker/ratings">
              My ratings
            </Link>
          </div>
        </div>
      </main>
    </div>
  );
}
