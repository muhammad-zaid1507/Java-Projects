import { useEffect, useState } from 'react';
import client, { errorMessage } from '../api/client.js';
import Modal from '../components/Modal.jsx';
import { useAuth } from '../auth/AuthContext.jsx';

const ROLES = ['OWNER', 'MANAGER', 'AGENT', 'ACCOUNTANT'];
const ROLE_HINTS = {
  OWNER: 'Full control, including billing',
  MANAGER: 'Manages bookings, customers, suppliers, reports',
  AGENT: 'Books tickets/visas/hotels and manages customers - no access to payments, ledgers or reports',
  ACCOUNTANT: 'Ledgers, payments, financial reports',
};

const EMPTY = { fullName: '', email: '', password: '', role: 'AGENT' };

export default function Team() {
  const { user } = useAuth();
  const [rows, setRows] = useState([]);
  const [error, setError] = useState('');
  const [open, setOpen] = useState(false);
  const [form, setForm] = useState(EMPTY);
  const [busy, setBusy] = useState(false);

  function load() {
    client.get('/team')
      .then((res) => setRows(res.data))
      .catch((err) => setError(errorMessage(err)));
  }
  useEffect(() => { load(); }, []);

  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });
  function openCreate() { setForm(EMPTY); setError(''); setOpen(true); }

  async function save(e) {
    e.preventDefault();
    setBusy(true); setError('');
    try {
      await client.post('/team', form);
      setOpen(false); load();
    } catch (err) {
      setError(errorMessage(err, 'Could not add teammate'));
    } finally { setBusy(false); }
  }

  async function changeRole(u, role) {
    try { await client.patch(`/team/${u.id}/role`, { role }); load(); }
    catch (err) { setError(errorMessage(err)); }
  }

  async function deactivate(u) {
    if (!confirm(`Deactivate ${u.fullName}'s account?`)) return;
    try { await client.delete(`/team/${u.id}`); load(); }
    catch (err) { setError(errorMessage(err)); }
  }

  return (
    <div>
      {error && <div className="error">{error}</div>}
      <div className="toolbar">
        <div className="muted">Manage who can access your agency, and what they can see.</div>
        <button className="btn" onClick={openCreate}>+ Add Teammate</button>
      </div>

      <div className="table-card">
        <table>
          <thead>
            <tr><th>Name</th><th>Email</th><th>Role</th><th>Status</th><th></th></tr>
          </thead>
          <tbody>
            {rows.length === 0 && <tr><td colSpan={5} className="empty">No teammates yet</td></tr>}
            {rows.map((u) => (
              <tr key={u.id}>
                <td><strong>{u.fullName}</strong>{u.email === user?.email && <span className="badge gray" style={{ marginLeft: 6 }}>You</span>}</td>
                <td>{u.email}</td>
                <td>
                  <select value={u.role} onChange={(e) => changeRole(u, e.target.value)} style={{ width: 'auto' }}>
                    {ROLES.map((r) => <option key={r} value={r}>{r}</option>)}
                  </select>
                </td>
                <td><span className={`badge ${u.enabled ? 'green' : 'red'}`}>{u.enabled ? 'Active' : 'Disabled'}</span></td>
                <td className="right">
                  {u.enabled && u.email !== user?.email &&
                    <button className="btn danger sm" onClick={() => deactivate(u)}>Deactivate</button>}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <div className="card mt">
        <div className="section-title">What each role can see</div>
        {ROLES.map((r) => (
          <div key={r} style={{ marginBottom: 8 }}>
            <span className="badge blue">{r}</span> <span className="muted">{ROLE_HINTS[r]}</span>
          </div>
        ))}
      </div>

      {open && (
        <Modal
          title="Add Teammate"
          onClose={() => setOpen(false)}
          footer={<>
            <button className="btn secondary" onClick={() => setOpen(false)}>Cancel</button>
            <button className="btn" onClick={save} disabled={busy}>{busy ? 'Saving…' : 'Add'}</button>
          </>}
        >
          <form onSubmit={save}>
            <div className="field">
              <label>Full name *</label>
              <input className="input" value={form.fullName} onChange={set('fullName')} required autoFocus />
            </div>
            <div className="form-row">
              <div className="field">
                <label>Email *</label>
                <input className="input" type="email" value={form.email} onChange={set('email')} required />
              </div>
              <div className="field">
                <label>Temporary password *</label>
                <input className="input" type="password" value={form.password} onChange={set('password')} required minLength={8} />
              </div>
            </div>
            <div className="field">
              <label>Role</label>
              <select value={form.role} onChange={set('role')}>
                {ROLES.map((r) => <option key={r} value={r}>{r}</option>)}
              </select>
              <div className="muted" style={{ fontSize: 12, marginTop: 4 }}>{ROLE_HINTS[form.role]}</div>
            </div>
          </form>
        </Modal>
      )}
    </div>
  );
}
