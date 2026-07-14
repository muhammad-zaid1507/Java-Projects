import { useEffect, useState } from 'react';
import client, { errorMessage } from '../api/client.js';
import Modal from '../components/Modal.jsx';
import { money } from '../utils/format.js';

export default function Ledger() {
  const [tab, setTab] = useState('CUSTOMER'); // CUSTOMER | SUPPLIER
  const [balances, setBalances] = useState([]);
  const [error, setError] = useState('');
  const [statement, setStatement] = useState(null);

  function load() {
    const url = tab === 'CUSTOMER' ? '/ledger/balances/customers' : '/ledger/balances/suppliers';
    client.get(url)
      .then((res) => setBalances(res.data))
      .catch((err) => setError(errorMessage(err)));
  }
  useEffect(() => { load(); /* eslint-disable-next-line */ }, [tab]);

  function openStatement(row) {
    const url = tab === 'CUSTOMER'
      ? `/ledger/customer/${row.accountId}`
      : `/ledger/supplier/${row.accountId}`;
    client.get(url)
      .then((res) => setStatement(res.data))
      .catch((err) => setError(errorMessage(err)));
  }

  const balanceLabel = tab === 'CUSTOMER' ? 'Owes us' : 'We owe';

  return (
    <div>
      {error && <div className="error">{error}</div>}
      <div className="toolbar">
        <div>
          <button className={`btn ${tab === 'CUSTOMER' ? '' : 'secondary'}`} onClick={() => setTab('CUSTOMER')}>
            Customer receivables
          </button>{' '}
          <button className={`btn ${tab === 'SUPPLIER' ? '' : 'secondary'}`} onClick={() => setTab('SUPPLIER')}>
            Supplier payables
          </button>
        </div>
      </div>

      <div className="table-card">
        <table>
          <thead>
            <tr>
              <th>{tab === 'CUSTOMER' ? 'Customer' : 'Supplier'}</th>
              <th className="num">Total Debit</th>
              <th className="num">Total Credit</th>
              <th className="num">{balanceLabel}</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {balances.length === 0 && <tr><td colSpan={5} className="empty">No balances yet</td></tr>}
            {balances.map((b) => (
              <tr key={b.accountId}>
                <td><strong>{b.accountName}</strong></td>
                <td className="num">{money(b.totalDebit)}</td>
                <td className="num">{money(b.totalCredit)}</td>
                <td className="num" style={{ fontWeight: 700, color: Number(b.balance) > 0 ? 'var(--red)' : 'var(--green)' }}>
                  {money(b.balance)}
                </td>
                <td className="right">
                  <button className="btn secondary sm" onClick={() => openStatement(b)}>Statement</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {statement && (
        <Modal title={`Statement — ${statement.accountName}`} onClose={() => setStatement(null)}>
          <div className="stat-grid" style={{ gridTemplateColumns: 'repeat(3, 1fr)' }}>
            <div className="card stat"><div className="label">Total Debit</div><div className="value" style={{ fontSize: 18 }}>{money(statement.totalDebit)}</div></div>
            <div className="card stat"><div className="label">Total Credit</div><div className="value" style={{ fontSize: 18 }}>{money(statement.totalCredit)}</div></div>
            <div className="card stat"><div className="label">Balance ({statement.baseCurrency})</div><div className="value" style={{ fontSize: 18 }}>{money(statement.balance)}</div></div>
          </div>
          <div className="table-card mt">
            <table>
              <thead>
                <tr><th>Date</th><th>Description</th><th className="num">Debit</th><th className="num">Credit</th><th className="num">Balance</th></tr>
              </thead>
              <tbody>
                {statement.lines.length === 0 && <tr><td colSpan={5} className="empty">No entries</td></tr>}
                {statement.lines.map((l) => (
                  <tr key={l.id}>
                    <td>{l.entryDate}</td>
                    <td>{l.description}</td>
                    <td className="num">{Number(l.debit) ? money(l.debit) : '—'}</td>
                    <td className="num">{Number(l.credit) ? money(l.credit) : '—'}</td>
                    <td className="num" style={{ fontWeight: 600 }}>{money(l.balance)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </Modal>
      )}
    </div>
  );
}
