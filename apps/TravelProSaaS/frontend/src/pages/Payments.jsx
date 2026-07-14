import { useEffect, useState } from 'react';
import client, { errorMessage } from '../api/client.js';
import Modal from '../components/Modal.jsx';
import { money } from '../utils/format.js';

const CURRENCIES = ['PKR', 'USD', 'SAR', 'AED', 'EUR', 'GBP', 'INR'];
const METHODS = ['CASH', 'BANK_TRANSFER', 'CARD', 'CHEQUE', 'ONLINE', 'OTHER'];

const BASE = {
  direction: 'RECEIPT', accountId: '', method: 'CASH', currency: 'PKR',
  exchangeRate: 1, amount: '', reference: '', notes: '',
  paymentDate: new Date().toISOString().slice(0, 10),
};

export default function Payments() {
  const [rows, setRows] = useState([]);
  const [customers, setCustomers] = useState([]);
  const [suppliers, setSuppliers] = useState([]);
  const [error, setError] = useState('');
  const [open, setOpen] = useState(false);
  const [form, setForm] = useState(BASE);
  const [busy, setBusy] = useState(false);

  function load() {
    client.get('/payments', { params: { size: 100 } })
      .then((res) => setRows(res.data.content))
      .catch((err) => setError(errorMessage(err)));
  }
  useEffect(() => { load(); }, []);
  useEffect(() => {
    client.get('/customers', { params: { size: 200 } }).then((r) => setCustomers(r.data.content));
    client.get('/suppliers', { params: { size: 200 } }).then((r) => setSuppliers(r.data.content));
  }, []);

  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });
  const parties = form.direction === 'RECEIPT' ? customers : suppliers;

  function openCreate() { setForm(BASE); setError(''); setOpen(true); }

  async function save(e) {
    e.preventDefault();
    setBusy(true); setError('');
    try {
      await client.post('/payments', {
        direction: form.direction,
        accountId: Number(form.accountId),
        method: form.method,
        currency: form.currency,
        exchangeRate: Number(form.exchangeRate) || 1,
        amount: Number(form.amount),
        reference: form.reference || undefined,
        notes: form.notes || undefined,
        paymentDate: form.paymentDate,
      });
      setOpen(false); load();
    } catch (err) {
      setError(errorMessage(err, 'Could not save payment'));
    } finally { setBusy(false); }
  }

  function partyName(p) {
    const list = p.accountType === 'CUSTOMER' ? customers : suppliers;
    return list.find((x) => x.id === p.accountId)?.name || `#${p.accountId}`;
  }

  return (
    <div>
      {error && <div className="error">{error}</div>}
      <div className="toolbar">
        <div />
        <button className="btn" onClick={openCreate}>+ Record Payment</button>
      </div>

      <div className="table-card">
        <table>
          <thead>
            <tr>
              <th>Date</th><th>Direction</th><th>Party</th><th>Method</th>
              <th className="num">Amount</th><th>Reference</th>
            </tr>
          </thead>
          <tbody>
            {rows.length === 0 && <tr><td colSpan={6} className="empty">No payments yet</td></tr>}
            {rows.map((p) => (
              <tr key={p.id}>
                <td>{p.paymentDate}</td>
                <td>
                  <span className={`badge ${p.direction === 'RECEIPT' ? 'green' : 'red'}`}>
                    {p.direction === 'RECEIPT' ? 'Received' : 'Paid'}
                  </span>
                </td>
                <td>{partyName(p)}</td>
                <td>{p.method.replace('_', ' ')}</td>
                <td className="num">{money(p.amount, p.currency)}</td>
                <td>{p.reference || '—'}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {open && (
        <Modal
          title="Record Payment"
          onClose={() => setOpen(false)}
          footer={<>
            <button className="btn secondary" onClick={() => setOpen(false)}>Cancel</button>
            <button className="btn" onClick={save} disabled={busy}>{busy ? 'Saving…' : 'Save'}</button>
          </>}
        >
          <form onSubmit={save}>
            <div className="form-row">
              <div className="field">
                <label>Direction *</label>
                <select value={form.direction} onChange={(e) => setForm({ ...form, direction: e.target.value, accountId: '' })}>
                  <option value="RECEIPT">Receipt (from customer)</option>
                  <option value="PAYMENT">Payment (to supplier)</option>
                </select>
              </div>
              <div className="field">
                <label>{form.direction === 'RECEIPT' ? 'Customer *' : 'Supplier *'}</label>
                <select value={form.accountId} onChange={set('accountId')} required>
                  <option value="">Select…</option>
                  {parties.map((p) => <option key={p.id} value={p.id}>{p.name}</option>)}
                </select>
              </div>
            </div>
            <div className="form-row-3">
              <div className="field">
                <label>Currency</label>
                <select value={form.currency} onChange={set('currency')}>
                  {CURRENCIES.map((c) => <option key={c} value={c}>{c}</option>)}
                </select>
              </div>
              <div className="field">
                <label>Amount *</label>
                <input className="input" type="number" step="0.01" value={form.amount} onChange={set('amount')} required />
              </div>
              <div className="field">
                <label>Method</label>
                <select value={form.method} onChange={set('method')}>
                  {METHODS.map((m) => <option key={m} value={m}>{m.replace('_', ' ')}</option>)}
                </select>
              </div>
            </div>
            <div className="form-row">
              <div className="field">
                <label>Date</label>
                <input className="input" type="date" value={form.paymentDate} onChange={set('paymentDate')} />
              </div>
              <div className="field">
                <label>Reference (cheque/txn #)</label>
                <input className="input" value={form.reference} onChange={set('reference')} />
              </div>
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
