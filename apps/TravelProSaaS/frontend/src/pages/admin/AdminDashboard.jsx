import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import adminClient from '../../api/adminClient.js';
import { errorMessage } from '../../api/client.js';
import { money } from '../../utils/format.js';

export default function AdminDashboard() {
  const navigate = useNavigate();
  const [tenants, setTenants] = useState([]);
  const [error, setError] = useState('');
  const admin = JSON.parse(localStorage.getItem('travelpro_platform_admin') || 'null');

  function load() {
    adminClient.get('/platform/tenants')
      .then((res) => setTenants(res.data))
      .catch((err) => setError(errorMessage(err)));
  }
  useEffect(() => { load(); }, []);

  async function toggleStatus(t) {
    const next = t.status === 'SUSPENDED' ? 'ACTIVE' : 'SUSPENDED';
    if (!confirm(`${next === 'SUSPENDED' ? 'Suspend' : 'Reactivate'} agency "${t.name}"?`)) return;
    try {
      await adminClient.patch(`/platform/tenants/${t.id}/status`, { status: next });
      load();
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  function logout() {
    localStorage.removeItem('travelpro_platform_token');
    localStorage.removeItem('travelpro_platform_admin');
    navigate('/admin/login');
  }

  const totalAgencies = tenants.length;
  const activeAgencies = tenants.filter((t) => t.status === 'ACTIVE').length;
  const totalBookings = tenants.reduce((s, t) => s + Number(t.bookingCount), 0);

  return (
    <div style={{ minHeight: '100vh', background: '#0f172a' }}>
      <div style={{
        background: '#111827', padding: '18px 30px', display: 'flex',
        justifyContent: 'space-between', alignItems: 'center', borderBottom: '1px solid #1f2937',
      }}>
        <div style={{ color: '#fff', fontWeight: 800, fontSize: 20 }}>
          Travel<span style={{ color: '#60a5fa' }}>Pro</span> <span style={{ color: '#94a3b8', fontWeight: 400 }}>Admin Console</span>
        </div>
        <div style={{ color: '#cbd5e1', fontSize: 13 }}>
          {admin?.fullName} &nbsp;
          <button className="btn secondary sm" onClick={logout}>Log out</button>
        </div>
      </div>

      <div style={{ padding: 30, maxWidth: 1200, margin: '0 auto' }}>
        {error && <div className="error">{error}</div>}

        <div className="stat-grid">
          <div className="card stat"><div className="label">Total Agencies</div><div className="value">{totalAgencies}</div></div>
          <div className="card stat"><div className="label">Active Agencies</div><div className="value green">{activeAgencies}</div></div>
          <div className="card stat"><div className="label">Total Bookings (all agencies)</div><div className="value">{totalBookings}</div></div>
        </div>

        <div className="section-title" style={{ color: '#fff' }}>Agencies</div>
        <div className="table-card">
          <table>
            <thead>
              <tr>
                <th>Agency</th><th>Contact</th><th>Currency</th><th>Users</th>
                <th className="num">Bookings</th><th className="num">Sales (YTD)</th>
                <th className="num">Profit (YTD)</th><th>Status</th><th></th>
              </tr>
            </thead>
            <tbody>
              {tenants.length === 0 && <tr><td colSpan={9} className="empty">No agencies yet</td></tr>}
              {tenants.map((t) => (
                <tr key={t.id}>
                  <td><strong>{t.name}</strong><div className="muted" style={{ fontSize: 12 }}>{t.slug}</div></td>
                  <td>{t.contactEmail || '—'}</td>
                  <td>{t.baseCurrency}</td>
                  <td>{t.userCount}</td>
                  <td className="num">{t.bookingCount}</td>
                  <td className="num">{money(t.totalSaleThisYear, t.baseCurrency)}</td>
                  <td className="num" style={{ color: 'var(--green)', fontWeight: 600 }}>{money(t.totalProfitThisYear, t.baseCurrency)}</td>
                  <td>
                    <span className={`badge ${t.status === 'ACTIVE' ? 'green' : t.status === 'SUSPENDED' ? 'red' : 'amber'}`}>
                      {t.status}
                    </span>
                  </td>
                  <td className="right">
                    <button
                      className={`btn sm ${t.status === 'SUSPENDED' ? '' : 'danger'}`}
                      onClick={() => toggleStatus(t)}
                    >
                      {t.status === 'SUSPENDED' ? 'Reactivate' : 'Suspend'}
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
