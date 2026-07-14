import { useEffect, useState } from 'react';
import client, { errorMessage } from '../api/client.js';
import Modal from '../components/Modal.jsx';

const EMPTY = { name: '', email: '', phone: '', type: 'INDIVIDUAL', documentNumber: '', address: '', notes: '' };

export default function Customers() {
  const [rows, setRows] = useState([]);
  const [search, setSearch] = useState('');
  const [error, setError] = useState('');
  const [editing, setEditing] = useState(null); // customer object or null
  const [form, setForm] = useState(EMPTY);
  const [busy, setBusy] = useState(false);

  function load() {
    client.get('/customers', { params: { search, size: 100 } })
      .then((res) => setRows(res.data.content))
      .catch((err) => setError(errorMessage(err)));
  }

  useEffect(() => { load(); /* eslint-disable-next-line */ }, [search]);

  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  function openCreate() { setForm(EMPTY); setEditing({}); }
  function openEdit(c) {
    setForm({ name: c.name, email: c.email || '', phone: c.phone || '', type: c.type,
      documentNumber: c.documentNumber || '', address: c.address || '', notes: c.notes || '' });
    setEditing(c);
  }

  async function save(e) {
    e.preventDefault();
    setBusy(true);
    setError('');
    try {
      if (editing.id) {
        await client.put(`/customers/${editing.id}`, form);
      } else {
        await client.post('/customers', form);
      }
      setEditing(null);
      load();
    } catch (err) {
      setError(errorMessage(err, 'Could not save customer'));
    } finally {
      setBusy(false);
    }
  }

  async function remove(c) {
    if (!confirm(`Deactivate customer "${c.name}"?`)) return;
    try {
      await client.delete(`/customers/${c.id}`);
      load();
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  return (
    <div>
      {error && <div className="error">{error}</div>}
      <div className="toolbar">
        <input className="input search" placeholder="Search name, phone, email…"
          value={search} onChange={(e) => setSearch(e.target.value)} />
        <button className="btn" onClick={openCreate}>+ New Customer</button>
      </div>

      <div className="table-card">
        <table>
          <thead>
            <tr>
              <th>Name</th><th>Type</th><th>Phone</th><th>Email</th><th>Document</th><th></th>
            </tr>
          </thead>
          <tbody>
            {rows.length === 0 && <tr><td colSpan={6} className="empty">No customers yet</td></tr>}
            {rows.map((c) => (
              <tr key={c.id}>
                <td><strong>{c.name}</strong></td>
                <td><span className="badge gray">{c.type}</span></td>
                <td>{c.phone || '—'}</td>
                <td>{c.email || '—'}</td>
                <td>{c.documentNumber || '—'}</td>
                <td className="right">
                  <button className="btn secondary sm" onClick={() => openEdit(c)}>Edit</button>{' '}
                  <button className="btn danger sm" onClick={() => remove(c)}>Delete</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {editing && (
        <Modal
          title={editing.id ? 'Edit Customer' : 'New Customer'}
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
                  <option value="INDIVIDUAL">Individual</option>
                  <option value="COMPANY">Company</option>
                </select>
              </div>
              <div className="field">
                <label>Phone</label>
                <input className="input" value={form.phone} onChange={set('phone')} />
              </div>
            </div>
            <div className="form-row">
              <div className="field">
                <label>Email</label>
                <input className="input" type="email" value={form.email} onChange={set('email')} />
              </div>
              <div className="field">
                <label>Document / Passport #</label>
                <input className="input" value={form.documentNumber} onChange={set('documentNumber')} />
              </div>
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
