import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import Navbar from '../../components/Navbar';
import LoadingSpinner from '../../components/LoadingSpinner';
import ErrorMessage from '../../components/ErrorMessage';
import StatusBadge from '../../components/StatusBadge';
import { useAuth } from '../../context/AuthContext';
import { completeJob, getJob, startJob } from '../../api/jobs';
import { applyForJob, getMyApplications } from '../../api/applications';

export default function WorkerJobDetailPage({ jobId }) {
  const { user } = useAuth();
  const [job, setJob] = useState(null);
  const [existingApplication, setExistingApplication] = useState(null);
  const [form, setForm] = useState({ proposedPrice: '', message: '' });
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const loadJob = () => {
    Promise.all([getJob(jobId), getMyApplications()])
      .then(([jobRes, appsRes]) => {
        setJob(jobRes.data);
        const existing = appsRes.data.find((app) => app.jobId === Number(jobId));
        setExistingApplication(existing || null);
        if (existing) {
          setForm({
            proposedPrice: existing.proposedPrice,
            message: existing.message || '',
          });
        }
      })
      .catch((err) => setError(err.response?.data?.message || 'Failed to load job'))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    loadJob();
  }, [jobId]);
  const handleChange = (e) => {
    setForm((prev) => ({ ...prev, [e.target.name]: e.target.value }));
  };

  const handleApply = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    setError('');
    setSuccess('');
    try {
      const { data } = await applyForJob(jobId, {
        proposedPrice: Number(form.proposedPrice),
        message: form.message,
      });
      setExistingApplication(data);
      setSuccess('Application submitted successfully');
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to submit application');
    } finally {
      setSubmitting(false);
    }
  };

  const canApply = job?.status === 'OPEN' && !existingApplication;
  const isSelectedWorker = job?.selectedWorkerId === user?.id;
  const canStart = isSelectedWorker && job?.status === 'WORKER_SELECTED';
  const canComplete = isSelectedWorker && job?.status === 'IN_PROGRESS';

  const handleStart = async () => {
    setSubmitting(true);
    setError('');
    setSuccess('');
    try {
      await startJob(jobId);
      setSuccess('Work started successfully');
      loadJob();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to start job');
    } finally {
      setSubmitting(false);
    }
  };

  const handleComplete = async () => {
    if (!window.confirm('Mark this job as completed?')) return;
    setSubmitting(true);
    setError('');
    setSuccess('');
    try {
      await completeJob(jobId);
      setSuccess('Job completed successfully');
      loadJob();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to complete job');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="app-shell">
      <Navbar />
      <main className="page-content">
        <Link to="/worker/jobs" className="back-link">
          ← Back to jobs
        </Link>

        {loading && <LoadingSpinner label="Loading job..." />}
        {error && <ErrorMessage message={error} />}
        {success && <div className="success-message">{success}</div>}

        {job && (
          <>
            <article className="job-detail-card">
              <div className="job-detail-header">
                <div>
                  <h1>{job.title}</h1>
                  <p className="job-meta">
                    {job.category} · {job.location}
                  </p>
                </div>
                <StatusBadge status={job.status} />
              </div>

              <div className="job-detail-stats">
                <div>
                  <span>Budget</span>
                  <strong>₹{job.budget}</strong>
                </div>
                <div>
                  <span>Duration</span>
                  <strong>{job.durationHours} hours</strong>
                </div>
                <div>
                  <span>Posted by</span>
                  <strong>{job.businessName || job.workGiverName}</strong>
                </div>
              </div>

              <section>
                <h2>Description</h2>
                <p>{job.description}</p>
              </section>
            </article>

            {existingApplication && (
              <section className="profile-section">
                <h2>Your application</h2>
                <p>
                  Status: <StatusBadge status={existingApplication.status} />
                </p>
                <p>Proposed price: ₹{existingApplication.proposedPrice}</p>
                {existingApplication.message && <p>{existingApplication.message}</p>}
                <Link to="/worker/applications">View all applications →</Link>
              </section>
            )}

            {canApply && (
              <section className="profile-section">
                <h2>Apply for this job</h2>
                <form className="profile-form" onSubmit={handleApply}>
                  <label>
                    Proposed price (₹)
                    <input
                      type="number"
                      name="proposedPrice"
                      min="1"
                      step="0.01"
                      value={form.proposedPrice}
                      onChange={handleChange}
                      required
                    />
                  </label>
                  <label>
                    Message
                    <textarea
                      name="message"
                      rows={4}
                      value={form.message}
                      onChange={handleChange}
                      placeholder="Tell the work giver why you're a good fit..."
                    />
                  </label>
                  <button type="submit" className="btn-primary" disabled={submitting}>
                    {submitting ? 'Submitting...' : 'Submit application'}
                  </button>
                </form>
              </section>
            )}

            {(canStart || canComplete) && (
              <section className="profile-section">
                <h2>Job actions</h2>
                <div className="application-actions">
                  {canStart && (
                    <button
                      type="button"
                      className="btn-primary"
                      disabled={submitting}
                      onClick={handleStart}
                    >
                      Start work
                    </button>
                  )}
                  {canComplete && (
                    <button
                      type="button"
                      className="btn-primary"
                      disabled={submitting}
                      onClick={handleComplete}
                    >
                      Complete work
                    </button>
                  )}
                  <Link className="btn-secondary" to="/worker/jobs/active">
                    View active jobs
                  </Link>
                </div>
              </section>
            )}
          </>
        )}
      </main>
    </div>
  );
}
