import { Link } from 'react-router-dom';
import Navbar from '../../components/Navbar';
import { useAuth } from '../../context/AuthContext';

export default function WorkGiverDashboard() {
  const { user } = useAuth();

  return (
    <div className="app-shell">
      <Navbar />
      <main className="page-content">
        <div className="page-header">
          <h1>Work Giver Dashboard</h1>
          <p>Welcome, {user?.name}</p>
        </div>
        <div className="dashboard-card">
          <p>Post jobs, review applications, and track active and completed work.</p>
          <div className="dashboard-actions">
            <Link className="btn-primary" to="/workgiver/jobs/create">
              Post a job
            </Link>
            <Link className="btn-secondary" to="/workgiver/jobs">
              My jobs
            </Link>
            <Link className="btn-secondary" to="/workgiver/jobs/active">
              Active jobs
            </Link>
            <Link className="btn-secondary" to="/workgiver/jobs/completed">
              Completed jobs
            </Link>
          </div>
        </div>
      </main>
    </div>
  );
}
