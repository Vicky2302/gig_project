import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import Navbar from '../../components/Navbar';
import LoadingSpinner from '../../components/LoadingSpinner';
import ErrorMessage from '../../components/ErrorMessage';
import EmptyState from '../../components/EmptyState';
import StatusBadge from '../../components/StatusBadge';
import { completeJob, getMyWorkerJobs, startJob } from '../../api/jobs';

export default function WorkerActiveJobsPage() {
  const [jobs, setJobs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [busyId, setBusyId] = useState(null);

  const loadJobs = () => {
    setLoading(true);
    getMyWorkerJobs('active')
      .then((res) => setJobs(res.data))
      .catch((err) => setError(err.response?.data?.message || 'Failed to load active jobs'))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    loadJobs();
  }, []);

  const handleStart = async (jobId) => {
    setBusyId(jobId);
    setError('');
    setSuccess('');
    try {
      await startJob(jobId);
      setSuccess('Work started successfully');
      loadJobs();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to start job');
    } finally {
      setBusyId(null);
    }
  };

  const handleComplete = async (jobId) => {
    if (!window.confirm('Mark this job as completed?')) return;
    setBusyId(jobId);
    setError('');
    setSuccess('');
    try {
      await completeJob(jobId);
      setSuccess('Job completed successfully');
      loadJobs();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to complete job');
    } finally {
      setBusyId(null);
    }
  };

  return (
    <div className="app-shell">
      <Navbar />
      <main className="page-content page-content-wide">
        <div className="page-header">
          <h1>Active Jobs</h1>
          <p>Start and complete work for jobs you have been selected for</p>
        </div>

        {error && <ErrorMessage message={error} />}
        {success && <div className="success-message">{success}</div>}
        {loading && <LoadingSpinner label="Loading active jobs..." />}

        {!loading && jobs.length === 0 && (
          <EmptyState
            title="No active jobs"
            message="Once a work giver accepts your application, the job will appear here."
            action={
              <Link className="btn-primary" to="/worker/applications">
                View applications
              </Link>
            }
          />
        )}

        <div className="job-list">
          {jobs.map((job) => (
            <article key={job.id} className="job-card">
              <div className="job-card-header">
                <div>
                  <h3>{job.title}</h3>
                  <p className="job-meta">
                    {job.category} · {job.location}
                  </p>
                </div>
                <StatusBadge status={job.status} />
              </div>
              <div className="job-card-footer">
                <span>₹{job.budget}</span>
                <span>{job.durationHours} hrs</span>
                <Link to={`/worker/jobs/${job.id}`} className="btn-secondary">
                  Details
                </Link>
                {job.status === 'WORKER_SELECTED' && (
                  <button
                    type="button"
                    className="btn-primary"
                    disabled={busyId === job.id}
                    onClick={() => handleStart(job.id)}
                  >
                    Start work
                  </button>
                )}
                {job.status === 'IN_PROGRESS' && (
                  <button
                    type="button"
                    className="btn-primary"
                    disabled={busyId === job.id}
                    onClick={() => handleComplete(job.id)}
                  >
                    Complete work
                  </button>
                )}
              </div>
            </article>
          ))}
        </div>
      </main>
    </div>
  );
}
