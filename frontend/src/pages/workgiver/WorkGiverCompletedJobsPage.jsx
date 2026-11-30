import { useEffect, useState } from 'react';
import Navbar from '../../components/Navbar';
import JobList from '../../components/JobList';
import ErrorMessage from '../../components/ErrorMessage';
import { getMyWorkGiverJobs } from '../../api/jobs';

export default function WorkGiverCompletedJobsPage() {
  const [jobs, setJobs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    getMyWorkGiverJobs('completed')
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
          <p>Jobs that workers have finished</p>
        </div>

        {error && <ErrorMessage message={error} />}

        <JobList
          jobs={jobs}
          loading={loading}
          emptyTitle="No completed jobs yet"
          emptyMessage="Completed jobs will appear here after workers finish work."
          linkPrefix="/workgiver/jobs"
          showStatus
        />
      </main>
    </div>
  );
}
