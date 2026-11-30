import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import Navbar from '../../components/Navbar';
import ApplicationCard from '../../components/ApplicationCard';
import LoadingSpinner from '../../components/LoadingSpinner';
import ErrorMessage from '../../components/ErrorMessage';
import EmptyState from '../../components/EmptyState';
import { getMyApplications, withdrawApplication } from '../../api/applications';

export default function WorkerApplicationsPage() {
  const [applications, setApplications] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [busyId, setBusyId] = useState(null);

  const loadApplications = () => {
    setLoading(true);
    getMyApplications()
      .then((res) => setApplications(res.data))
      .catch((err) => setError(err.response?.data?.message || 'Failed to load applications'))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    loadApplications();
  }, []);

  const handleWithdraw = async (applicationId) => {
    if (!window.confirm('Withdraw this application?')) return;
    setBusyId(applicationId);
    setError('');
    try {
      await withdrawApplication(applicationId);
      loadApplications();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to withdraw application');
    } finally {
      setBusyId(null);
    }
  };

  return (
    <div className="app-shell">
      <Navbar />
      <main className="page-content page-content-wide">
        <div className="page-header">
          <h1>My Applications</h1>
          <p>Track jobs you have applied for</p>
        </div>

        {error && <ErrorMessage message={error} />}
        {loading && <LoadingSpinner label="Loading applications..." />}

        {!loading && applications.length === 0 && (
          <EmptyState
            title="No applications yet"
            message="Browse open jobs and submit your first application."
            action={
              <Link className="btn-primary" to="/worker/jobs">
                Browse jobs
              </Link>
            }
          />
        )}

        <div className="application-list">
          {applications.map((application) => (
            <ApplicationCard
              key={application.id}
              application={application}
              viewerRole="ROLE_WORKER"
              onWithdraw={handleWithdraw}
              busyId={busyId}
            />
          ))}
        </div>
      </main>
    </div>
  );
}
