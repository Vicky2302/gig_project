import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import Navbar from '../../components/Navbar';
import JobList from '../../components/JobList';
import ErrorMessage from '../../components/ErrorMessage';
import { getMyWorkGiverJobs } from '../../api/jobs';

export default function WorkGiverJobsPage() {
  const [jobs, setJobs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    getMyWorkGiverJobs()
      .then((res) => setJobs(res.data))
      .catch((err) => setError(err.response?.data?.message || 'Failed to load your jobs'))
      .finally(() => setLoading(false));
  }, []);

  return (
    <div className="app-shell">
      <Navbar />
      <main className="page-content page-content-wide">
        <div className="page-header row-header">
          <div>
            <h1>My Jobs</h1>
            <p>Manage jobs you have posted</p>
          </div>
          <Link className="btn-primary" to="/workgiver/jobs/create">
            Post job
          </Link>
        </div>

        {error && <ErrorMessage message={error} />}

        <JobList
          jobs={jobs}
          loading={loading}
          emptyTitle="No jobs posted yet"
          emptyMessage="Create your first job to start receiving worker applications."
          linkPrefix="/workgiver/jobs"
          showStatus
        />
      </main>
    </div>
  );
}
