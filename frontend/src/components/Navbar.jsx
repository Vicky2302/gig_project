import { Link, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Navbar() {
  const { user, logout } = useAuth();
  const location = useLocation();
  const isWorker = user?.role === 'ROLE_WORKER';
  const base = isWorker ? '/worker' : '/workgiver';

  const links = isWorker
    ? [
        { to: `${base}/dashboard`, label: 'Dashboard' },
        { to: `${base}/jobs`, label: 'Jobs' },
        { to: `${base}/applications`, label: 'Applications' },
        { to: `${base}/jobs/active`, label: 'Active' },
        { to: `${base}/jobs/completed`, label: 'Completed' },
        { to: `${base}/ratings`, label: 'Ratings' },
        { to: `${base}/profile`, label: 'Profile' },
      ]
    : [
        { to: `${base}/dashboard`, label: 'Dashboard' },
        { to: `${base}/jobs`, label: 'My Jobs' },
        { to: `${base}/jobs/active`, label: 'Active' },
        { to: `${base}/jobs/completed`, label: 'Completed' },
        { to: `${base}/profile`, label: 'Profile' },
      ];

  return (
    <nav className="navbar">
      <Link to={base + '/dashboard'} className="navbar-brand">
        GigConnect
      </Link>
      <div className="navbar-links">
        {links.map((link) => (
          <Link
            key={link.to}
            to={link.to}
            className={location.pathname.startsWith(link.to) ? 'active' : ''}
          >
            {link.label}
          </Link>
        ))}
      </div>
      <div className="navbar-actions">
        <span className="navbar-user">{user?.name}</span>
        <button type="button" className="btn-secondary" onClick={logout}>
          Logout
        </button>
      </div>
    </nav>
  );
}
