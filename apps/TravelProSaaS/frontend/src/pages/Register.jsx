import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext.jsx';
import { errorMessage } from '../api/client.js';

const CURRENCIES = ['USD', 'PKR', 'SAR', 'AED', 'EUR', 'GBP', 'INR'];

export default function Register() {
  const { register } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({
    agencyName: '', ownerFullName: '', email: '', password: '', baseCurrency: 'PKR',
  });
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  async function submit(e) {
    e.preventDefault();
    setError('');
    setBusy(true);
    try {
      await register(form);
      navigate('/');
    } catch (err) {
      setError(errorMessage(err, 'Registration failed'));
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="auth-wrap">
      <form className="auth-card" onSubmit={submit}>
        <h1>Create your <span className="brand-badge">TravelPro</span> agency</h1>
        <p className="sub">Set up your agency and owner account</p>
        {error && <div className="error">{error}</div>}
        <div className="field">
          <label>Agency name</label>
          <input className="input" value={form.agencyName} onChange={set('agencyName')} required autoFocus />
        </div>
        <div className="field">
          <label>Your full name</label>
          <input className="input" value={form.ownerFullName} onChange={set('ownerFullName')} required />
        </div>
        <div className="field">
          <label>Email</label>
          <input className="input" type="email" value={form.email} onChange={set('email')} required />
        </div>
        <div className="form-row">
          <div className="field">
            <label>Password</label>
            <input className="input" type="password" value={form.password}
              onChange={set('password')} required minLength={8} />
          </div>
          <div className="field">
            <label>Base currency</label>
            <select value={form.baseCurrency} onChange={set('baseCurrency')}>
              {CURRENCIES.map((c) => <option key={c} value={c}>{c}</option>)}
            </select>
          </div>
        </div>
        <button className="btn" style={{ width: '100%', justifyContent: 'center' }} disabled={busy}>
          {busy ? 'Creating…' : 'Create agency'}
        </button>
        <p className="sub mt" style={{ textAlign: 'center', marginBottom: 0 }}>
          Already have an account? <Link to="/login">Sign in</Link>
        </p>
      </form>
    </div>
  );
}
