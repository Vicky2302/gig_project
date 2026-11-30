import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import Navbar from '../../components/Navbar';
import LoadingSpinner from '../../components/LoadingSpinner';
import ErrorMessage from '../../components/ErrorMessage';
import StatusBadge from '../../components/StatusBadge';
import JobForm from '../../components/JobForm';
import RatingForm, { RatingCard } from '../../components/RatingForm';
import { cancelJob, getJob, updateJob } from '../../api/jobs';
import { getJobRatings, rateWorker } from '../../api/ratings';

export default function WorkGiverJobDetailPage({ jobId }) {
  const navigate = useNavigate();
  const [job, setJob] = useState(null);
  const [form, setForm] = useState(null);
  const [jobRatings, setJobRatings] = useState([]);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [ratingSubmitting, setRatingSubmitting] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const loadJob = () => {
    setLoading(true);
    getJob(jobId)
      .then((res) => {
        setJob(res.data);
        setForm({
          title: res.data.title,
          description: res.data.description,
          category: res.data.category,
          location: res.data.location,
          budget: res.data.budget,
          durationHours: res.data.durationHours,
        });
        if (res.data.status === 'COMPLETED') {
          return getJobRatings(jobId).then((ratingsRes) => setJobRatings(ratingsRes.data));
        }
        setJobRatings([]);
        return null;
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

  const handleSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    setError('');
    setSuccess('');
    try {
      const payload = {
        ...form,
        budget: Number(form.budget),
        durationHours: Number(form.durationHours),
      };
      const { data } = await updateJob(jobId, payload);
      setJob(data);
      setSuccess('Job updated successfully');
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to update job');
    } finally {
      setSaving(false);
    }
  };

  const handleCancel = async () => {
    if (!window.confirm('Cancel this job?')) return;
    setError('');
    try {
      await cancelJob(jobId);
      navigate('/workgiver/jobs');
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to cancel job');
    }
  };

  const canEdit = job?.status === 'OPEN';
  const canRate = job?.status === 'COMPLETED' && job?.selectedWorkerId;
  const existingRating = jobRatings[0] || null;

  const handleRate = async ({ rating, review }) => {
    setRatingSubmitting(true);
    setError('');
    setSuccess('');
    try {
      const { data } = await rateWorker(jobId, { rating, review });
      setJobRatings([data]);
      setSuccess('Rating submitted successfully');
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to submit rating');
    } finally {
      setRatingSubmitting(false);
    }
  };

  return (
    <div className="app-shell">
      <Navbar />
      <main className="page-content">
        <Link to="/workgiver/jobs" className="back-link">
          ← Back to my jobs
        </Link>

        {loading && <LoadingSpinner label="Loading job..." />}
        {error && <ErrorMessage message={error} />}
        {success && <div className="success-message">{success}</div>}

        {job && form && (
          <>
            <div className="job-detail-header">
              <div>
                <h1>{job.title}</h1>
                <p className="job-meta">Posted {new Date(job.createdAt).toLocaleString()}</p>
              </div>
              <StatusBadge status={job.status} />
            </div>

            {canEdit ? (
              <>
                <JobForm
                  form={form}
                  onChange={handleChange}
                  onSubmit={handleSave}
                  submitting={saving}
                  submitLabel="Save changes"
                />
                <div className="job-detail-actions">
                  <Link className="btn-primary" to={`/workgiver/jobs/${jobId}/applications`}>
                    Review applications
                  </Link>
                  <button type="button" className="btn-danger" onClick={handleCancel}>
                    Cancel job
                  </button>
                </div>
              </>
            ) : (
              <article className="job-detail-card">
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
                    <span>Location</span>
                    <strong>{job.location}</strong>
                  </div>
                </div>
                <section>
                  <h2>Description</h2>
                  <p>{job.description}</p>
                </section>
                <Link className="btn-primary" to={`/workgiver/jobs/${jobId}/applications`}>
                  View applications
                </Link>
                {(job.status === 'WORKER_SELECTED' || job.status === 'IN_PROGRESS') && (
                  <Link className="btn-secondary" to="/workgiver/jobs/active">
                    View active jobs
                  </Link>
                )}
                {canRate && (
                  <section className="profile-section">
                    <h2>Rate worker</h2>
                    {existingRating ? (
                      <>
                        <p className="job-meta">
                          You rated {job.selectedWorkerName} for this job.
                        </p>
                        <RatingCard rating={existingRating} />
                      </>
                    ) : (
                      <RatingForm onSubmit={handleRate} submitting={ratingSubmitting} />
                    )}
                  </section>
                )}
              </article>
            )}
          </>
        )}
      </main>
    </div>
  );
}
