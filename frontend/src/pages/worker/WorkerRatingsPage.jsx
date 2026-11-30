import { useEffect, useState } from 'react';
import Navbar from '../../components/Navbar';
import LoadingSpinner from '../../components/LoadingSpinner';
import ErrorMessage from '../../components/ErrorMessage';
import EmptyState from '../../components/EmptyState';
import { RatingCard, RatingSummary } from '../../components/RatingForm';
import { useAuth } from '../../context/AuthContext';
import { getUserRatings } from '../../api/ratings';

export default function WorkerRatingsPage() {
  const { user } = useAuth();
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    getUserRatings(user.id)
      .then((res) => setData(res.data))
      .catch((err) => setError(err.response?.data?.message || 'Failed to load ratings'))
      .finally(() => setLoading(false));
  }, [user.id]);

  return (
    <div className="app-shell">
      <Navbar />
      <main className="page-content page-content-wide">
        <div className="page-header">
          <h1>My Ratings</h1>
          <p>Feedback from work givers after completed jobs</p>
        </div>

        {error && <ErrorMessage message={error} />}
        {loading && <LoadingSpinner label="Loading ratings..." />}

        {!loading && data && (
          <>
            <RatingSummary averageRating={data.averageRating} totalRatings={data.totalRatings} />

            {data.ratings.length === 0 ? (
              <EmptyState
                title="No ratings yet"
                message="Complete jobs and receive ratings from work givers to build your reputation."
              />
            ) : (
              <div className="rating-list">
                {data.ratings.map((rating) => (
                  <RatingCard key={rating.id} rating={rating} />
                ))}
              </div>
            )}
          </>
        )}
      </main>
    </div>
  );
}
