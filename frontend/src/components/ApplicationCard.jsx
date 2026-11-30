import StatusBadge from './StatusBadge';
import { Link } from 'react-router-dom';

export default function ApplicationCard({
  application,
  viewerRole,
  onAccept,
  onReject,
  onWithdraw,
  busyId,
  jobAcceptingApplications,
}) {
  const isWorkGiver = viewerRole === 'ROLE_WORK_GIVER';
  const isWorker = viewerRole === 'ROLE_WORKER';
  const canReview = isWorkGiver && application.status === 'PENDING' && jobAcceptingApplications !== false;
  const canWithdraw = isWorker && application.status === 'PENDING';

  return (
    <article className="application-card">
      <div className="application-card-header">
        <div>
          <h3>{isWorkGiver ? application.workerName : application.jobTitle}</h3>
          <p className="job-meta">
            {isWorkGiver
              ? `${application.experienceYears ?? 0} yrs experience · ₹${application.hourlyRate ?? '—'}/hr${
                  application.averageRating != null ? ` · ★ ${application.averageRating}` : ''
                }`
              : application.jobTitle}
          </p>
        </div>
        <StatusBadge status={application.status} />
      </div>

      {application.skills?.length > 0 && (
        <div className="skill-list compact">
          {application.skills.map((skill) => (
            <span key={skill} className="skill-chip static">
              {skill}
            </span>
          ))}
        </div>
      )}

      <div className="application-details">
        <p>
          <strong>Proposed price:</strong> ₹{application.proposedPrice}
        </p>
        {application.message && (
          <p>
            <strong>Message:</strong> {application.message}
          </p>
        )}
      </div>

      <div className="application-actions">
        {canReview && (
          <>
            <button
              type="button"
              className="btn-primary"
              disabled={busyId === application.id}
              onClick={() => onAccept(application.id)}
            >
              Accept
            </button>
            <button
              type="button"
              className="btn-secondary"
              disabled={busyId === application.id}
              onClick={() => onReject(application.id)}
            >
              Reject
            </button>
          </>
        )}
        {canWithdraw && (
          <button
            type="button"
            className="btn-danger"
            disabled={busyId === application.id}
            onClick={() => onWithdraw(application.id)}
          >
            Withdraw
          </button>
        )}
        {isWorker && application.status === 'ACCEPTED' && (
          <Link className="btn-primary" to="/worker/jobs/active">
            Go to active jobs
          </Link>
        )}
      </div>
    </article>
  );
}
