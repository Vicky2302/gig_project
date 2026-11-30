import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import Navbar from '../../components/Navbar';
import ApplicationCard from '../../components/ApplicationCard';
import LoadingSpinner from '../../components/LoadingSpinner';
import ErrorMessage from '../../components/ErrorMessage';
import EmptyState from '../../components/EmptyState';
import StatusBadge from '../../components/StatusBadge';
import { getJob } from '../../api/jobs';
import {
  acceptApplication,
  getJobApplications,
  rejectApplication,
} from '../../api/applications';

export default function WorkGiverJobApplicationsPage({ jobId }) {
  const [job, setJob] = useState(null);
  const [applications, setApplications] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [busyId, setBusyId] = useState(null);

  const loadData = () => {
    setLoading(true);
    Promise.all([getJob(jobId), getJobApplications(jobId)])
      .then(([jobRes, appsRes]) => {
        setJob(jobRes.data);
        setApplications(appsRes.data);
      })
      .catch((err) => setError(err.response?.data?.message || 'Failed to load applications'))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    loadData();
  }, [jobId]);

  const handleAccept = async (applicationId) => {
    if (!window.confirm('Accept this worker for the job?')) return;
    setBusyId(applicationId);
    setError('');
    setSuccess('');
    try {
      await acceptApplication(applicationId);
      setSuccess('Worker accepted successfully');
      loadData();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to accept application');
    } finally {
      setBusyId(null);
    }
  };

  const handleReject = async (applicationId) => {
    setBusyId(applicationId);
    setError('');
    setSuccess('');
    try {
      await rejectApplication(applicationId);
      setSuccess('Application rejected');
      loadData();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to reject application');
    } finally {
      setBusyId(null);
    }
  };

  return (
    <div className="app-shell">
      <Navbar />
      <main className="page-content page-content-wide">
        <Link to={`/workgiver/jobs/${jobId}`} className="back-link">
          ← Back to job
        </Link>

        {job && (
          <div className="page-header row-header">
            <div>
              <h1>Applications</h1>
              <p>
                {job.title} · <StatusBadge status={job.status} />
              </p>
            </div>
          </div>
        )}

        {error && <ErrorMessage message={error} />}
        {success && <div className="success-message">{success}</div>}
        {job && job.status !== 'OPEN' && (
          <div className="info-banner">
            This job is no longer accepting workers. You can view application history below.
          </div>
        )}
        {loading && <LoadingSpinner label="Loading applications..." />}

        {!loading && applications.length === 0 && (
          <EmptyState
            title="No applications yet"
            message="Workers will appear here when they apply for this job."
          />
        )}

        <div className="application-list">
          {applications.map((application) => (
            <ApplicationCard
              key={application.id}
              application={application}
              viewerRole="ROLE_WORK_GIVER"
              jobAcceptingApplications={job?.status === 'OPEN'}
              onAccept={handleAccept}
              onReject={handleReject}
              busyId={busyId}
            />
          ))}
        </div>
      </main>
    </div>
  );
}
