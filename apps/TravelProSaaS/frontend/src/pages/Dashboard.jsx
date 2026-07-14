import { useEffect, useState } from 'react';
import client, { errorMessage } from '../api/client.js';
import { money } from '../utils/format.js';

function Stat({ label, value, cls }) {
  return (
    <div className="card stat">
      <div className="label">{label}</div>
      <div className={`value ${cls || ''}`}>{value}</div>
    </div>
  );
}

export default function Dashboard() {
  const [data, setData] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    client.get('/reports/dashboard')
      .then((res) => setData(res.data))
      .catch((err) => setError(errorMessage(err)));
  }, []);

  if (error) return <div className="error">{error}</div>;
  if (!data) return <div className="empty">Loading dashboard…</div>;

  const cur = data.baseCurrency;

  return (
    <div>
      <div className="stat-grid">
        <Stat label="Total Sales" value={money(data.totalSale, cur)} />
        <Stat label="Total Cost" value={money(data.totalCost, cur)} />
        <Stat label="Profit" value={money(data.totalProfit, cur)} cls="green" />
        <Stat label="Bookings" value={data.bookingCount} />
        <Stat label="Receivable (owed to us)" value={money(data.totalReceivable, cur)} cls="amber" />
        <Stat label="Payable (we owe)" value={money(data.totalPayable, cur)} cls="red" />
      </div>

      <div className="section-title">Profit by service type</div>
      <div className="table-card" style={{ marginBottom: 24 }}>
        <table>
          <thead>
            <tr>
              <th>Service</th>
              <th className="num">Sales</th>
              <th className="num">Cost</th>
              <th className="num">Profit</th>
              <th className="num">Count</th>
            </tr>
          </thead>
          <tbody>
            {data.byServiceType.length === 0 && (
              <tr><td colSpan={5} className="empty">No bookings yet</td></tr>
            )}
            {data.byServiceType.map((r) => (
              <tr key={r.label}>
                <td><span className="badge blue">{r.label}</span></td>
                <td className="num">{money(r.sale, cur)}</td>
                <td className="num">{money(r.cost, cur)}</td>
                <td className="num" style={{ color: 'var(--green)', fontWeight: 600 }}>{money(r.profit, cur)}</td>
                <td className="num">{r.count}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <div className="section-title">Monthly performance</div>
      <div className="table-card">
        <table>
          <thead>
            <tr>
              <th>Month</th>
              <th className="num">Sales</th>
              <th className="num">Cost</th>
              <th className="num">Profit</th>
              <th className="num">Bookings</th>
            </tr>
          </thead>
          <tbody>
            {data.monthly.length === 0 && (
              <tr><td colSpan={5} className="empty">No data</td></tr>
            )}
            {data.monthly.map((r) => (
              <tr key={r.label}>
                <td>{r.label}</td>
                <td className="num">{money(r.sale, cur)}</td>
                <td className="num">{money(r.cost, cur)}</td>
                <td className="num" style={{ color: 'var(--green)', fontWeight: 600 }}>{money(r.profit, cur)}</td>
                <td className="num">{r.count}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
