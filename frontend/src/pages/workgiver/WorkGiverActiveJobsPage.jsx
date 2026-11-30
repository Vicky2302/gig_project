import { useEffect, useState } from 'react';
import Navbar from '../../components/Navbar';
import JobList from '../../components/JobList';
import ErrorMessage from '../../components/ErrorMessage';
import { getMyWorkGiverJobs } from '../../api/jobs';

export default function WorkGiverActiveJobsPage() {
  const [jobs, setJobs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    getMyWorkGiverJobs('active')
      .then((res) => setJobs(res.data))
      .catch((err) => setError(err.response?.data?.message || 'Failed to load active jobs'))
      .finally(() => setLoading(false));
  }, []);

  return (
    <div className="app-shell">
      <Navbar />
      <main className="page-content page-content-wide">
        <div className="page-header">
          <h1>Active Jobs</h1>
          <p>Jobs with a selected worker or currently in progress</p>
        </div>

        {error && <ErrorMessage message={error} />}

        <JobList
          jobs={jobs}
          loading={loading}
          emptyTitle="No active jobs"
          emptyMessage="Accept a worker on an open job to see it here."
          linkPrefix="/workgiver/jobs"
          showStatus
        />
      </main>
    </div>
  );
}
