import { useEffect, useState } from 'react';
import {
  ResponsiveContainer, BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, Legend,
  LineChart, Line, PieChart, Pie, Cell,
} from 'recharts';
import client, { errorMessage, downloadFile } from '../api/client.js';
import { money } from '../utils/format.js';

const COLORS = ['#2563eb', '#16a34a', '#d97706', '#dc2626', '#7c3aed'];

function firstOfYear() {
  return `${new Date().getFullYear()}-01-01`;
}
function today() {
  return new Date().toISOString().slice(0, 10);
}

export default function Reports() {
  const [from, setFrom] = useState(firstOfYear());
  const [to, setTo] = useState(today());
  const [dash, setDash] = useState(null);
  const [monthly, setMonthly] = useState([]);
  const [error, setError] = useState('');
  const [downloading, setDownloading] = useState(false);

  function load() {
    const params = { from, to };
    Promise.all([
      client.get('/reports/dashboard', { params }),
      client.get('/reports/monthly', { params }),
    ])
      .then(([d, m]) => { setDash(d.data); setMonthly(m.data); })
      .catch((err) => setError(errorMessage(err)));
  }
  useEffect(() => { load(); /* eslint-disable-next-line */ }, []);

  async function exportExcel() {
    setDownloading(true);
    try {
      await downloadFile('/reports/bookings.xlsx', `bookings-${from}-to-${to}.xlsx`, { from, to });
    } catch (err) {
      setError(errorMessage(err, 'Export failed'));
    } finally {
      setDownloading(false);
    }
  }

  async function exportTickets() {
    setDownloading(true);
    try {
      await downloadFile('/reports/tickets.xlsx', `tickets-${from}-to-${to}.xlsx`, { from, to });
    } catch (err) {
      setError(errorMessage(err, 'Export failed'));
    } finally {
      setDownloading(false);
    }
  }

  if (error) return <div className="error">{error}</div>;
  if (!dash) return <div className="empty">Loading reports…</div>;

  const cur = dash.baseCurrency;
  const serviceData = dash.byServiceType.map((s) => ({ name: s.label, sale: Number(s.sale), profit: Number(s.profit) }));
  const monthlyData = monthly.map((m) => ({
    name: m.label, sale: Number(m.sale), cost: Number(m.cost), profit: Number(m.profit),
  }));
  const balanceData = [
    { name: 'Receivable', value: Number(dash.totalReceivable) },
    { name: 'Payable', value: Number(dash.totalPayable) },
  ];

  return (
    <div>
      {/* Filters */}
      <div className="toolbar">
        <div style={{ display: 'flex', gap: 10, alignItems: 'flex-end' }}>
          <div className="field" style={{ margin: 0 }}>
            <label>From</label>
            <input className="input" type="date" value={from} onChange={(e) => setFrom(e.target.value)} />
          </div>
          <div className="field" style={{ margin: 0 }}>
            <label>To</label>
            <input className="input" type="date" value={to} onChange={(e) => setTo(e.target.value)} />
          </div>
          <button className="btn" onClick={load}>Apply</button>
        </div>
        <div style={{ display: 'flex', gap: 10 }}>
          <button className="btn secondary" onClick={exportTickets} disabled={downloading}>
            {downloading ? 'Exporting…' : '⬇ Export Ticket Register'}
          </button>
          <button className="btn secondary" onClick={exportExcel} disabled={downloading}>
            {downloading ? 'Exporting…' : '⬇ Export All Bookings'}
          </button>
        </div>
      </div>

      {/* Summary stats */}
      <div className="stat-grid">
        <div className="card stat"><div className="label">Total Sales</div><div className="value">{money(dash.totalSale, cur)}</div></div>
        <div className="card stat"><div className="label">Total Cost</div><div className="value">{money(dash.totalCost, cur)}</div></div>
        <div className="card stat"><div className="label">Profit</div><div className="value green">{money(dash.totalProfit, cur)}</div></div>
        <div className="card stat"><div className="label">Bookings</div><div className="value">{dash.bookingCount}</div></div>
      </div>

      {/* Monthly bar chart */}
      <div className="card" style={{ marginBottom: 20 }}>
        <div className="section-title">Monthly Sales, Cost &amp; Profit</div>
        <ResponsiveContainer width="100%" height={300}>
          <BarChart data={monthlyData} margin={{ top: 10, right: 10, left: 0, bottom: 0 }}>
            <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
            <XAxis dataKey="name" fontSize={12} />
            <YAxis fontSize={12} />
            <Tooltip formatter={(v) => money(v, cur)} />
            <Legend />
            <Bar dataKey="sale" name="Sales" fill="#2563eb" radius={[4, 4, 0, 0]} isAnimationActive={false} />
            <Bar dataKey="cost" name="Cost" fill="#94a3b8" radius={[4, 4, 0, 0]} isAnimationActive={false} />
            <Bar dataKey="profit" name="Profit" fill="#16a34a" radius={[4, 4, 0, 0]} isAnimationActive={false} />
          </BarChart>
        </ResponsiveContainer>
      </div>

      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 20, marginBottom: 20 }}>
        {/* Profit trend line */}
        <div className="card">
          <div className="section-title">Profit Trend</div>
          <ResponsiveContainer width="100%" height={280}>
            <LineChart data={monthlyData} margin={{ top: 10, right: 10, left: 0, bottom: 0 }}>
              <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
              <XAxis dataKey="name" fontSize={12} />
              <YAxis fontSize={12} />
              <Tooltip formatter={(v) => money(v, cur)} />
              <Line type="monotone" dataKey="profit" name="Profit" stroke="#16a34a" strokeWidth={3} dot={{ r: 4 }} isAnimationActive={false} />
            </LineChart>
          </ResponsiveContainer>
        </div>

        {/* Profit by service pie */}
        <div className="card">
          <div className="section-title">Profit by Service Type</div>
          <ResponsiveContainer width="100%" height={280}>
            <PieChart>
              <Pie data={serviceData} dataKey="profit" nameKey="name" cx="50%" cy="50%"
                outerRadius={95} label={(e) => e.name} isAnimationActive={false}>
                {serviceData.map((_, i) => <Cell key={i} fill={COLORS[i % COLORS.length]} />)}
              </Pie>
              <Tooltip formatter={(v) => money(v, cur)} />
            </PieChart>
          </ResponsiveContainer>
        </div>
      </div>

      {/* Receivable vs Payable */}
      <div className="card">
        <div className="section-title">Outstanding — Receivable vs Payable</div>
        <ResponsiveContainer width="100%" height={220}>
          <BarChart data={balanceData} layout="vertical" margin={{ top: 10, right: 20, left: 40, bottom: 0 }}>
            <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
            <XAxis type="number" fontSize={12} />
            <YAxis type="category" dataKey="name" fontSize={12} />
            <Tooltip formatter={(v) => money(v, cur)} />
            <Bar dataKey="value" name="Amount" radius={[0, 4, 4, 0]} isAnimationActive={false}>
              {balanceData.map((_, i) => <Cell key={i} fill={i === 0 ? '#d97706' : '#dc2626'} />)}
            </Bar>
          </BarChart>
        </ResponsiveContainer>
      </div>
    </div>
  );
}
