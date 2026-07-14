import { useEffect, useMemo, useState } from 'react';
import client, { errorMessage, downloadFile } from '../api/client.js';
import Modal from '../components/Modal.jsx';
import { money, statusBadgeClass } from '../utils/format.js';

const CURRENCIES = ['PKR', 'USD', 'SAR', 'AED', 'EUR', 'GBP', 'INR'];

const BASE = {
  serviceType: 'TICKET', customerId: '', supplierId: '', currency: 'PKR', exchangeRate: 1,
  costAmount: '', saleAmount: '', bookingDate: new Date().toISOString().slice(0, 10), notes: '',
  passengerName: '', airline: '', pnr: '', ticketNumber: '', sector: '', exoNumber: '',
  origin: '', destination: '', travelDate: '', returnDate: '',
  applicantName: '', passportNumber: '', country: '', visaType: '', applicationStatus: '', applicationDate: '', expiryDate: '',
  guestName: '', hotelName: '', city: '', roomType: '', rooms: '', nights: '', checkInDate: '', checkOutDate: '',
};

/**
 * Short one-line summary of the type-specific details for the table. For tickets,
 * "C/O" and "Issue From" are the booking's linked Customer/Supplier (passed in),
 * not free text - so this needs the resolved names, not just the details map.
 */
function detailSummary(b, customerName, supplierName) {
  const d = b.details || {};
  if (b.serviceType === 'TICKET') {
    const sector = d.sector || (d.origin || d.destination ? `${d.origin || '?'} → ${d.destination || '?'}` : '');
    return [d.airline, sector, d.passengerName, supplierName].filter(Boolean).join(' · ');
  }
  if (b.serviceType === 'VISA') {
    return [d.country, d.visaType, d.applicantName].filter(Boolean).join(' · ');
  }
  if (b.serviceType === 'HOTEL') {
    const stay = d.nights ? `${d.nights}n` : '';
    return [d.hotelName, d.city, stay].filter(Boolean).join(' · ');
  }
  return '';
}

export default function Bookings() {
  const [rows, setRows] = useState([]);
  const [typeFilter, setTypeFilter] = useState('');
  const [customers, setCustomers] = useState([]);
  const [suppliers, setSuppliers] = useState([]);
  const [error, setError] = useState('');
  const [open, setOpen] = useState(false);
  const [editingId, setEditingId] = useState(null);
  const [viewing, setViewing] = useState(null); // booking being viewed
  const [form, setForm] = useState(BASE);
  const [busy, setBusy] = useState(false);

  const customerMap = useMemo(() => Object.fromEntries(customers.map((c) => [c.id, c.name])), [customers]);
  const supplierMap = useMemo(() => Object.fromEntries(suppliers.map((s) => [s.id, s.name])), [suppliers]);

  function load() {
    client.get('/bookings', { params: { serviceType: typeFilter || undefined, size: 100 } })
      .then((res) => setRows(res.data.content))
      .catch((err) => setError(errorMessage(err)));
  }
  useEffect(() => { load(); /* eslint-disable-next-line */ }, [typeFilter]);
  useEffect(() => {
    client.get('/customers', { params: { size: 200 } }).then((r) => setCustomers(r.data.content));
    client.get('/suppliers', { params: { size: 200 } }).then((r) => setSuppliers(r.data.content));
  }, []);

  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });
  const profit = (Number(form.saleAmount) || 0) - (Number(form.costAmount) || 0);

  function openCreate() { setForm(BASE); setEditingId(null); setError(''); setOpen(true); }

  function openEdit(b) {
    const d = b.details || {};
    setForm({
      ...BASE,
      serviceType: b.serviceType, customerId: b.customerId, supplierId: b.supplierId || '',
      currency: b.currency, exchangeRate: b.exchangeRate, costAmount: b.costAmount, saleAmount: b.saleAmount,
      bookingDate: b.bookingDate, notes: b.notes || '',
      // type-specific from the details map (only relevant keys exist per type)
      ...Object.fromEntries(Object.entries(d).map(([k, v]) => [k, v ?? ''])),
    });
    setEditingId(b.id);
    setError('');
    setOpen(true);
  }

  async function save(e) {
    e.preventDefault();
    setBusy(true); setError('');
    try {
      const payload = { ...form };
      Object.keys(payload).forEach((k) => { if (payload[k] === '') payload[k] = undefined; });
      payload.customerId = Number(form.customerId);
      payload.supplierId = form.supplierId ? Number(form.supplierId) : undefined;
      payload.costAmount = Number(form.costAmount);
      payload.saleAmount = Number(form.saleAmount);
      payload.exchangeRate = Number(form.exchangeRate) || 1;
      if (editingId) await client.put(`/bookings/${editingId}`, payload);
      else await client.post('/bookings', payload);
      setOpen(false); load();
    } catch (err) {
      setError(errorMessage(err, 'Could not save booking'));
    } finally { setBusy(false); }
  }

  async function cancel(b) {
    if (!confirm(`Cancel booking ${b.reference}? This reverses its ledger entries.`)) return;
    try { await client.delete(`/bookings/${b.id}`); load(); }
    catch (err) { setError(errorMessage(err)); }
  }

  async function voucher(b) {
    try { await downloadFile(`/bookings/${b.id}/voucher.pdf`, `voucher-${b.reference}.pdf`); }
    catch (err) { setError(errorMessage(err, 'Could not download voucher')); }
  }

  return (
    <div>
      {error && <div className="error">{error}</div>}
      <div className="toolbar">
        <select className="input search" value={typeFilter} onChange={(e) => setTypeFilter(e.target.value)}>
          <option value="">All service types</option>
          <option value="TICKET">Tickets</option>
          <option value="VISA">Visas</option>
          <option value="HOTEL">Hotels</option>
        </select>
        <button className="btn" onClick={openCreate}>+ New Booking</button>
      </div>

      <div className="table-card">
        <table>
          <thead>
            <tr>
              <th>Reference</th><th>Type</th><th>Customer</th><th>Details</th><th>Date</th><th>Status</th>
              <th className="num">Sale</th><th className="num">Profit</th><th></th>
            </tr>
          </thead>
          <tbody>
            {rows.length === 0 && <tr><td colSpan={9} className="empty">No bookings yet</td></tr>}
            {rows.map((b) => (
              <tr key={b.id}>
                <td><a href="#" onClick={(e) => { e.preventDefault(); setViewing(b); }}><strong>{b.reference}</strong></a></td>
                <td><span className="badge blue">{b.serviceType}</span></td>
                <td>{customerMap[b.customerId] || `#${b.customerId}`}</td>
                <td className="muted">{detailSummary(b, customerMap[b.customerId], supplierMap[b.supplierId]) || '—'}</td>
                <td>{b.bookingDate}</td>
                <td><span className={`badge ${statusBadgeClass(b.status)}`}>{b.status}</span></td>
                <td className="num">{money(b.saleAmount, b.currency)}</td>
                <td className="num" style={{ color: 'var(--green)', fontWeight: 600 }}>{money(b.profit, b.currency)}</td>
                <td className="right" style={{ whiteSpace: 'nowrap' }}>
                  <button className="btn secondary sm" onClick={() => setViewing(b)}>View</button>{' '}
                  <button className="btn secondary sm" onClick={() => openEdit(b)}>Edit</button>{' '}
                  <button className="btn secondary sm" onClick={() => voucher(b)}>PDF</button>{' '}
                  {b.status !== 'CANCELLED' &&
                    <button className="btn danger sm" onClick={() => cancel(b)}>Cancel</button>}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {/* View details modal */}
      {viewing && (
        <Modal title={`Booking ${viewing.reference}`} onClose={() => setViewing(null)}
          footer={<>
            <button className="btn secondary" onClick={() => voucher(viewing)}>⬇ Voucher PDF</button>
            <button className="btn" onClick={() => { const b = viewing; setViewing(null); openEdit(b); }}>Edit</button>
          </>}>
          <div className="form-row">
            <div><div className="muted">Type</div><strong>{viewing.serviceType}</strong></div>
            <div><div className="muted">Status</div><strong>{viewing.status}</strong></div>
          </div>
          <div className="form-row mt">
            <div><div className="muted">Customer</div><strong>{customerMap[viewing.customerId] || `#${viewing.customerId}`}</strong></div>
            <div><div className="muted">Supplier</div><strong>{viewing.supplierId ? (supplierMap[viewing.supplierId] || `#${viewing.supplierId}`) : '—'}</strong></div>
          </div>
          <div className="form-row-3 mt">
            <div><div className="muted">Cost</div><strong>{money(viewing.costAmount, viewing.currency)}</strong></div>
            <div><div className="muted">Sale</div><strong>{money(viewing.saleAmount, viewing.currency)}</strong></div>
            <div><div className="muted">Profit</div><strong style={{ color: 'var(--green)' }}>{money(viewing.profit, viewing.currency)}</strong></div>
          </div>
          {viewing.serviceType === 'TICKET' && (
            <div className="form-row mt">
              <div><div className="muted">C/O</div><strong>{customerMap[viewing.customerId] || `#${viewing.customerId}`}</strong></div>
              <div><div className="muted">Issue From</div><strong>{viewing.supplierId ? (supplierMap[viewing.supplierId] || `#${viewing.supplierId}`) : '—'}</strong></div>
            </div>
          )}
          <div className="section-title mt">Details</div>
          <div className="table-card">
            <table>
              <tbody>
                {Object.entries(viewing.details || {}).filter(([, v]) => v != null && v !== '').length === 0 && (
                  <tr><td className="empty">No additional details</td></tr>
                )}
                {Object.entries(viewing.details || {})
                  .filter(([, v]) => v != null && v !== '')
                  .map(([k, v]) => (
                    <tr key={k}>
                      <td style={{ textTransform: 'capitalize', color: 'var(--muted)', width: '40%' }}>
                        {k.replace(/([A-Z])/g, ' $1')}
                      </td>
                      <td><strong>{String(v)}</strong></td>
                    </tr>
                  ))}
              </tbody>
            </table>
          </div>
        </Modal>
      )}

      {/* Create / edit modal */}
      {open && (
        <Modal
          title={editingId ? 'Edit Booking' : 'New Booking'}
          onClose={() => setOpen(false)}
          footer={<>
            <button className="btn secondary" onClick={() => setOpen(false)}>Cancel</button>
            <button className="btn" onClick={save} disabled={busy}>{busy ? 'Saving…' : 'Save Booking'}</button>
          </>}
        >
          <form onSubmit={save}>
            <div className="form-row-3">
              <div className="field">
                <label>Service type *</label>
                <select value={form.serviceType} onChange={set('serviceType')} disabled={!!editingId}>
                  <option value="TICKET">Ticket</option>
                  <option value="VISA">Visa</option>
                  <option value="HOTEL">Hotel</option>
                </select>
              </div>
              <div className="field">
                <label>Customer *</label>
                <select value={form.customerId} onChange={set('customerId')} required>
                  <option value="">Select…</option>
                  {customers.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
                </select>
              </div>
              <div className="field">
                <label>Supplier</label>
                <select value={form.supplierId} onChange={set('supplierId')}>
                  <option value="">None</option>
                  {suppliers.map((s) => <option key={s.id} value={s.id}>{s.name}</option>)}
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
                <label>Cost *</label>
                <input className="input" type="number" step="0.01" value={form.costAmount} onChange={set('costAmount')} required />
              </div>
              <div className="field">
                <label>Sale *</label>
                <input className="input" type="number" step="0.01" value={form.saleAmount} onChange={set('saleAmount')} required />
              </div>
            </div>

            <div className="form-row">
              <div className="field">
                <label>Exchange rate → base</label>
                <input className="input" type="number" step="0.000001" value={form.exchangeRate} onChange={set('exchangeRate')} />
              </div>
              <div className="field">
                <label>Booking date</label>
                <input className="input" type="date" value={form.bookingDate} onChange={set('bookingDate')} />
              </div>
            </div>

            <div className="card" style={{ background: 'rgba(34, 197, 94, 0.1)', borderColor: 'rgba(34, 197, 94, 0.35)', marginBottom: 16 }}>
              Profit (this currency): <strong style={{ color: 'var(--green)' }}>{money(profit, form.currency)}</strong>
            </div>

            {form.serviceType === 'TICKET' && (
              <>
                <div className="section-title">Ticket details</div>
                <div className="form-row">
                  <div className="field"><label>PAX Name (passenger)</label><input className="input" value={form.passengerName} onChange={set('passengerName')} /></div>
                  <div className="field"><label>Ticket No</label><input className="input" placeholder="772 2304 123 964" value={form.ticketNumber} onChange={set('ticketNumber')} /></div>
                </div>
                <div className="muted" style={{ fontSize: 12, marginBottom: 8 }}>
                  C/O and Issue From come from the Customer/Supplier selected above - no need to retype them here.
                </div>
                <div className="form-row-3">
                  <div className="field"><label>Sector</label><input className="input" placeholder="ISB RUH" value={form.sector} onChange={set('sector')} /></div>
                  <div className="field"><label>EXO#</label><input className="input" placeholder="7010" value={form.exoNumber} onChange={set('exoNumber')} /></div>
                  <div className="field"><label>Airline</label><input className="input" value={form.airline} onChange={set('airline')} /></div>
                </div>
                <div className="form-row-3">
                  <div className="field"><label>PNR</label><input className="input" value={form.pnr} onChange={set('pnr')} /></div>
                  <div className="field"><label>Travel date</label><input className="input" type="date" value={form.travelDate} onChange={set('travelDate')} /></div>
                  <div className="field"><label>Return date</label><input className="input" type="date" value={form.returnDate} onChange={set('returnDate')} /></div>
                </div>
              </>
            )}

            {form.serviceType === 'VISA' && (
              <>
                <div className="section-title">Visa details</div>
                <div className="form-row">
                  <div className="field"><label>Applicant</label><input className="input" value={form.applicantName} onChange={set('applicantName')} /></div>
                  <div className="field"><label>Passport #</label><input className="input" value={form.passportNumber} onChange={set('passportNumber')} /></div>
                </div>
                <div className="form-row-3">
                  <div className="field"><label>Country</label><input className="input" value={form.country} onChange={set('country')} /></div>
                  <div className="field"><label>Visa type</label><input className="input" value={form.visaType} onChange={set('visaType')} /></div>
                  <div className="field"><label>Status</label><input className="input" value={form.applicationStatus} onChange={set('applicationStatus')} /></div>
                </div>
                <div className="form-row">
                  <div className="field"><label>Applied on</label><input className="input" type="date" value={form.applicationDate} onChange={set('applicationDate')} /></div>
                  <div className="field"><label>Expiry</label><input className="input" type="date" value={form.expiryDate} onChange={set('expiryDate')} /></div>
                </div>
              </>
            )}

            {form.serviceType === 'HOTEL' && (
              <>
                <div className="section-title">Hotel details</div>
                <div className="form-row">
                  <div className="field"><label>Guest</label><input className="input" value={form.guestName} onChange={set('guestName')} /></div>
                  <div className="field"><label>Hotel</label><input className="input" value={form.hotelName} onChange={set('hotelName')} /></div>
                </div>
                <div className="form-row-3">
                  <div className="field"><label>City</label><input className="input" value={form.city} onChange={set('city')} /></div>
                  <div className="field"><label>Rooms</label><input className="input" type="number" value={form.rooms} onChange={set('rooms')} /></div>
                  <div className="field"><label>Nights</label><input className="input" type="number" value={form.nights} onChange={set('nights')} /></div>
                </div>
                <div className="form-row-3">
                  <div className="field"><label>Room type</label><input className="input" value={form.roomType} onChange={set('roomType')} /></div>
                  <div className="field"><label>Check-in</label><input className="input" type="date" value={form.checkInDate} onChange={set('checkInDate')} /></div>
                  <div className="field"><label>Check-out</label><input className="input" type="date" value={form.checkOutDate} onChange={set('checkOutDate')} /></div>
                </div>
              </>
            )}
          </form>
        </Modal>
      )}
    </div>
  );
}
