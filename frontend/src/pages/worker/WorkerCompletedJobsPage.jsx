import { useEffect, useState } from 'react';
import Navbar from '../../components/Navbar';
import JobList from '../../components/JobList';
import ErrorMessage from '../../components/ErrorMessage';
import { getMyWorkerJobs } from '../../api/jobs';

export default function WorkerCompletedJobsPage() {
  const [jobs, setJobs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    getMyWorkerJobs('completed')
      .then((res) => setJobs(res.data))
      .catch((err) => setError(err.response?.data?.message || 'Failed to load completed jobs'))
      .finally(() => setLoading(false));
  }, []);

  return (
    <div className="app-shell">
      <Navbar />
      <main className="page-content page-content-wide">
        <div className="page-header">
          <h1>Completed Jobs</h1>
          <p>Jobs you have finished successfully</p>
        </div>

        {error && <ErrorMessage message={error} />}

        <JobList
          jobs={jobs}
          loading={loading}
          emptyTitle="No completed jobs yet"
          emptyMessage="Complete active jobs to build your work history."
          linkPrefix="/worker/jobs"
          showStatus
        />
      </main>
    </div>
  );
}
