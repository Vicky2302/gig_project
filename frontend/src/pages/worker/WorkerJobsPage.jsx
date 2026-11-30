import { useEffect, useState } from 'react';
import Navbar from '../../components/Navbar';
import JobList from '../../components/JobList';
import ErrorMessage from '../../components/ErrorMessage';
import { listJobs } from '../../api/jobs';

const initialFilters = {
  category: '',
  location: '',
  budget: '',
  duration: '',
};

export default function WorkerJobsPage() {
  const [jobs, setJobs] = useState([]);
  const [filters, setFilters] = useState(initialFilters);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadJobs = async (activeFilters = filters) => {
    setLoading(true);
    setError('');
    try {
      const params = {};
      if (activeFilters.category) params.category = activeFilters.category;
      if (activeFilters.location) params.location = activeFilters.location;
      if (activeFilters.budget) params.budget = activeFilters.budget;
      if (activeFilters.duration) params.duration = activeFilters.duration;

      const { data } = await listJobs(params);
      setJobs(data);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load jobs');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadJobs();
  }, []);

  const handleFilterChange = (e) => {
    setFilters((prev) => ({ ...prev, [e.target.name]: e.target.value }));
  };

  const handleSearch = (e) => {
    e.preventDefault();
    loadJobs(filters);
  };

  return (
    <div className="app-shell">
      <Navbar />
      <main className="page-content page-content-wide">
        <div className="page-header">
          <h1>Available Jobs</h1>
          <p>Browse open gigs and apply for work that matches your skills</p>
        </div>

        <form className="filter-bar" onSubmit={handleSearch}>
          <input
            name="category"
            placeholder="Category"
            value={filters.category}
            onChange={handleFilterChange}
          />
          <input
            name="location"
            placeholder="Location"
            value={filters.location}
            onChange={handleFilterChange}
          />
          <input
            name="budget"
            type="number"
            placeholder="Max budget"
            value={filters.budget}
            onChange={handleFilterChange}
          />
          <input
            name="duration"
            type="number"
            placeholder="Max hours"
            value={filters.duration}
            onChange={handleFilterChange}
          />
          <button type="submit" className="btn-primary">
            Search
          </button>
        </form>

        {error && <ErrorMessage message={error} />}

        <JobList
          jobs={jobs}
          loading={loading}
          emptyTitle="No open jobs found"
          emptyMessage="Try adjusting your filters or check back later."
          linkPrefix="/worker/jobs"
        />
      </main>
    </div>
  );
}
