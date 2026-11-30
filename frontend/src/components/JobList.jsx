import JobCard from './JobCard';
import EmptyState from './EmptyState';
import LoadingSpinner from './LoadingSpinner';

export default function JobList({ jobs, loading, emptyTitle, emptyMessage, linkPrefix, showStatus = false }) {
  if (loading) {
    return <LoadingSpinner label="Loading jobs..." />;
  }

  if (!jobs.length) {
    return <EmptyState title={emptyTitle} message={emptyMessage} />;
  }

  return (
    <div className="job-list">
      {jobs.map((job) => (
        <JobCard key={job.id} job={job} linkPrefix={linkPrefix} showStatus={showStatus} />
      ))}
    </div>
  );
}
