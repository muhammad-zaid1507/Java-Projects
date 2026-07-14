import { NavLink, Outlet, useLocation } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext.jsx';
import { canAccess } from '../auth/roles.js';

const NAV = [
  { to: '/', label: 'Dashboard', end: true, screen: 'dashboard' },
  { to: '/customers', label: 'Customers', screen: 'customers' },
  { to: '/suppliers', label: 'Suppliers', screen: 'suppliers' },
  { to: '/bookings', label: 'Bookings', screen: 'bookings' },
  { to: '/payments', label: 'Payments', screen: 'payments' },
  { to: '/ledger', label: 'Ledgers', screen: 'ledger' },
  { to: '/reports', label: 'Reports', screen: 'reports' },
  { to: '/team', label: 'Team', screen: 'team' },
];

const TITLES = {
  '/': 'Dashboard',
  '/customers': 'Customers',
  '/suppliers': 'Suppliers',
  '/bookings': 'Bookings',
  '/payments': 'Payments',
  '/ledger': 'Ledgers & Balances',
  '/reports': 'Reports & Analytics',
  '/team': 'Team Management',
};

export default function Layout() {
  const { user, logout } = useAuth();
  const { pathname } = useLocation();

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="logo">Travel<span>Pro</span></div>
        <nav>
          {NAV.filter((n) => canAccess(n.screen, user?.role)).map((n) => (
            <NavLink key={n.to} to={n.to} end={n.end} className="nav-link">
              {n.label}
            </NavLink>
          ))}
        </nav>
        <div className="spacer" />
        <div className="user-box">
          <div className="name">{user?.agencyName}</div>
          <div className="role">{user?.fullName} · {user?.role}</div>
        </div>
      </aside>

      <div className="main">
        <header className="topbar">
          <h2>{TITLES[pathname] || 'TravelPro'}</h2>
          <button className="btn secondary sm" onClick={logout}>Log out</button>
        </header>
        <div className="content">
          <Outlet />
        </div>
      </div>
    </div>
  );
}
