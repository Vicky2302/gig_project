import { Link } from 'react-router-dom';
import { useEffect, useState } from 'react';
import api from '../api/client';
import LoadingSpinner from '../components/LoadingSpinner';
import ErrorMessage from '../components/ErrorMessage';

export default function HomePage() {
  const [health, setHealth] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    api
      .get('/health')
      .then((response) => setHealth(response.data))
      .catch(() => setError('Unable to reach backend API. Start the Spring Boot server on port 8080.'))
      .finally(() => setLoading(false));
  }, []);

  return (
    <div className="home-page">
      <header className="home-header">
        <div className="brand">
          <span className="brand-mark">G</span>
          <div>
            <h1>GigConnect</h1>
            <p>Gig Worker ↔ Work Giver Marketplace</p>
          </div>
        </div>
      </header>

      <main className="home-main">
        <section className="hero-card">
          <h2>Short-Term Gig Marketplace</h2>
          <p>
            A production-quality marketplace connecting gig workers with businesses
            that need temporary help.
          </p>

          {loading && <LoadingSpinner label="Checking backend..." />}
          {error && <ErrorMessage message={error} />}
          {health && (
            <div className="health-badge">
              Backend: <strong>{health.status}</strong> — {health.service}
            </div>
          )}

          <div className="home-actions">
            <Link className="btn-primary" to="/register">Get started</Link>
            <Link className="btn-secondary" to="/login">Sign in</Link>
          </div>
        </section>
      </main>
    </div>
  );
}
