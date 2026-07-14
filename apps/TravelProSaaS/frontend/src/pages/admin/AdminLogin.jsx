import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import adminClient from '../../api/adminClient.js';
import { errorMessage } from '../../api/client.js';

export default function AdminLogin() {
  const navigate = useNavigate();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  async function submit(e) {
    e.preventDefault();
    setError('');
    setBusy(true);
    try {
      const { data } = await adminClient.post('/platform/auth/login', { email, password });
      localStorage.setItem('travelpro_platform_token', data.token);
      localStorage.setItem('travelpro_platform_admin', JSON.stringify(data));
      navigate('/admin');
    } catch (err) {
      setError(errorMessage(err, 'Login failed'));
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="auth-wrap" style={{ background: 'linear-gradient(135deg, #0f172a, #1e293b)' }}>
      <form className="auth-card" onSubmit={submit}>
        <h1><span className="brand-badge">TravelPro</span> Admin</h1>
        <p className="sub">Platform administrator console</p>
        {error && <div className="error">{error}</div>}
        <div className="field">
          <label>Email</label>
          <input className="input" type="email" value={email}
            onChange={(e) => setEmail(e.target.value)} required autoFocus />
        </div>
        <div className="field">
          <label>Password</label>
          <input className="input" type="password" value={password}
            onChange={(e) => setPassword(e.target.value)} required />
        </div>
        <button className="btn" style={{ width: '100%', justifyContent: 'center' }} disabled={busy}>
          {busy ? 'Signing in…' : 'Sign in'}
        </button>
      </form>
    </div>
  );
}
