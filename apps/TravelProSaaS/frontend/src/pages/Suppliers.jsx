import { useEffect, useState } from 'react';
import client, { errorMessage } from '../api/client.js';
import Modal from '../components/Modal.jsx';

const EMPTY = { name: '', email: '', phone: '', type: 'OTHER', address: '', notes: '' };
const TYPES = ['AIRLINE', 'CONSOLIDATOR', 'VISA_AGENT', 'HOTEL', 'DMC', 'OTHER'];

export default function Suppliers() {
  const [rows, setRows] = useState([]);
  const [search, setSearch] = useState('');
  const [error, setError] = useState('');
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState(EMPTY);
  const [busy, setBusy] = useState(false);

  function load() {
    client.get('/suppliers', { params: { search, size: 100 } })
      .then((res) => setRows(res.data.content))
      .catch((err) => setError(errorMessage(err)));
  }
  useEffect(() => { load(); /* eslint-disable-next-line */ }, [search]);

  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });
  function openCreate() { setForm(EMPTY); setEditing({}); }
  function openEdit(s) {
    setForm({ name: s.name, email: s.email || '', phone: s.phone || '', type: s.type,
      address: s.address || '', notes: s.notes || '' });
    setEditing(s);
  }

  async function save(e) {
    e.preventDefault();
    setBusy(true); setError('');
    try {
      if (editing.id) await client.put(`/suppliers/${editing.id}`, form);
      else await client.post('/suppliers', form);
      setEditing(null); load();
    } catch (err) {
      setError(errorMessage(err, 'Could not save supplier'));
    } finally { setBusy(false); }
  }

  async function remove(s) {
    if (!confirm(`Deactivate supplier "${s.name}"?`)) return;
    try { await client.delete(`/suppliers/${s.id}`); load(); }
    catch (err) { setError(errorMessage(err)); }
  }

  return (
    <div>
      {error && <div className="error">{error}</div>}
      <div className="toolbar">
        <input className="input search" placeholder="Search suppliers…"
          value={search} onChange={(e) => setSearch(e.target.value)} />
        <button className="btn" onClick={openCreate}>+ New Supplier</button>
      </div>

      <div className="table-card">
        <table>
          <thead>
            <tr><th>Name</th><th>Type</th><th>Phone</th><th>Email</th><th></th></tr>
          </thead>
          <tbody>
            {rows.length === 0 && <tr><td colSpan={5} className="empty">No suppliers yet</td></tr>}
            {rows.map((s) => (
              <tr key={s.id}>
                <td><strong>{s.name}</strong></td>
                <td><span className="badge blue">{s.type}</span></td>
                <td>{s.phone || '—'}</td>
                <td>{s.email || '—'}</td>
                <td className="right">
                  <button className="btn secondary sm" onClick={() => openEdit(s)}>Edit</button>{' '}
                  <button className="btn danger sm" onClick={() => remove(s)}>Delete</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {editing && (
        <Modal
          title={editing.id ? 'Edit Supplier' : 'New Supplier'}
          onClose={() => setEditing(null)}
          footer={<>
            <button className="btn secondary" onClick={() => setEditing(null)}>Cancel</button>
            <button className="btn" onClick={save} disabled={busy}>{busy ? 'Saving…' : 'Save'}</button>
          </>}
        >
          <form onSubmit={save}>
            <div className="field">
              <label>Name *</label>
              <input className="input" value={form.name} onChange={set('name')} required autoFocus />
            </div>
            <div className="form-row">
              <div className="field">
                <label>Type</label>
                <select value={form.type} onChange={set('type')}>
                  {TYPES.map((t) => <option key={t} value={t}>{t.replace('_', ' ')}</option>)}
                </select>
              </div>
              <div className="field">
                <label>Phone</label>
                <input className="input" value={form.phone} onChange={set('phone')} />
              </div>
            </div>
            <div className="field">
              <label>Email</label>
              <input className="input" type="email" value={form.email} onChange={set('email')} />
            </div>
            <div className="field">
              <label>Address</label>
              <input className="input" value={form.address} onChange={set('address')} />
            </div>
            <div className="field">
              <label>Notes</label>
              <textarea rows={2} value={form.notes} onChange={set('notes')} />
            </div>
          </form>
        </Modal>
      )}
    </div>
  );
}
