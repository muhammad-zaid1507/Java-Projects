import { Navigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext.jsx';
import { canAccess } from '../auth/roles.js';

/** Blocks a route/screen for roles that shouldn't see it (defense in depth - the
 * backend also enforces its own authorization on financial endpoints). If
 * `fallbackTo` is given, silently redirects there instead of showing a message
 * (used for the index route, since agents should just land on Bookings). */
export default function RoleGuard({ screen, fallbackTo, children }) {
  const { user } = useAuth();
  if (!canAccess(screen, user?.role)) {
    if (fallbackTo) {
      return <Navigate to={fallbackTo} replace />;
    }
    return (
      <div className="card" style={{ textAlign: 'center', padding: 40 }}>
        <div style={{ fontSize: 18, fontWeight: 700, marginBottom: 6 }}>Access restricted</div>
        <div className="muted">Your role ({user?.role}) doesn't have access to this screen.</div>
      </div>
    );
  }
  return children;
}
