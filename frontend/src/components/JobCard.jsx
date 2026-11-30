import { Link } from 'react-router-dom';
import StatusBadge from './StatusBadge';

export default function JobCard({ job, linkPrefix, showStatus = false }) {
  const detailPath = `${linkPrefix}/${job.id}`;

  return (
    <article className="job-card">
      <div className="job-card-header">
        <div>
          <h3>{job.title}</h3>
          <p className="job-meta">
            {job.category} · {job.location}
          </p>
        </div>
        {showStatus ? <StatusBadge status={job.status} /> : null}
      </div>
      <p className="job-description">{job.description}</p>
      <div className="job-card-footer">
        <span>₹{job.budget}</span>
        <span>{job.durationHours} hrs</span>
        {job.businessName && <span>{job.businessName}</span>}
        {showStatus && job.status === 'OPEN' && linkPrefix?.includes('workgiver') && (
          <Link to={`${linkPrefix}/${job.id}/applications`} className="btn-primary">
            Applications
          </Link>
        )}
        <Link to={detailPath} className="btn-secondary">
          View details
        </Link>
      </div>
    </article>
  );
}
