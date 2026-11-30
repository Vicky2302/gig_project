import { useState } from 'react';

export default function RatingForm({ onSubmit, submitting, disabled, initialRating = 0, initialReview = '' }) {
  const [rating, setRating] = useState(initialRating);
  const [review, setReview] = useState(initialReview);
  const [error, setError] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (rating < 1 || rating > 5) {
      setError('Please select a rating from 1 to 5');
      return;
    }
    setError('');
    await onSubmit({ rating, review });
  };

  return (
    <form className="rating-form" onSubmit={handleSubmit}>
      <label>
        Rating
        <div className="star-rating" role="group" aria-label="Rating">
          {[1, 2, 3, 4, 5].map((value) => (
            <button
              key={value}
              type="button"
              className={`star-button ${value <= rating ? 'selected' : ''}`}
              disabled={disabled || submitting}
              onClick={() => setRating(value)}
              aria-label={`${value} star${value > 1 ? 's' : ''}`}
            >
              ★
            </button>
          ))}
          {rating > 0 && <span className="rating-value">{rating}/5</span>}
        </div>
      </label>

      <label>
        Review (optional)
        <textarea
          name="review"
          rows={3}
          value={review}
          disabled={disabled || submitting}
          onChange={(e) => setReview(e.target.value)}
          placeholder="Share feedback about the worker's performance..."
          maxLength={1000}
        />
      </label>

      {error && <p className="form-error">{error}</p>}

      {!disabled && (
        <button type="submit" className="btn-primary" disabled={submitting}>
          {submitting ? 'Submitting...' : 'Submit rating'}
        </button>
      )}
    </form>
  );
}

export function RatingSummary({ averageRating, totalRatings }) {
  if (averageRating == null || totalRatings === 0) {
    return <p className="rating-summary empty">No ratings yet</p>;
  }

  return (
    <p className="rating-summary">
      <span className="rating-stars-display">★ {averageRating}</span>
      <span className="rating-count">({totalRatings} rating{totalRatings !== 1 ? 's' : ''})</span>
    </p>
  );
}

export function RatingCard({ rating }) {
  return (
    <article className="rating-card">
      <div className="rating-card-header">
        <strong>{rating.jobTitle}</strong>
        <span className="rating-stars-display">★ {rating.rating}</span>
      </div>
      <p className="job-meta">
        From {rating.fromUserName} · {new Date(rating.createdAt).toLocaleDateString()}
      </p>
      {rating.review && <p>{rating.review}</p>}
    </article>
  );
}
