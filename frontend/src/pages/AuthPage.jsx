import { useState } from 'react';
import { MapPin, ShieldCheck } from 'lucide-react';
import { useAuth } from '../state/AuthContext.jsx';
import { authApi } from '../api/authApi.js';

export default function AuthPage() {
  const { login, signup } = useAuth();
  const [mode, setMode] = useState('login');
  const [form, setForm] = useState({ email: '', password: '', displayName: '' });
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');

  function update(key, value) {
    setForm((prev) => ({ ...prev, [key]: value }));
  }

  async function submit(e) {
    e.preventDefault();
    setError('');
    setMessage('');
    try {
      if (mode === 'login') await login(form.email, form.password);
      if (mode === 'signup') await signup(form.email, form.displayName, form.password);
      if (mode === 'forgot') {
        const data = await authApi.forgotPassword(form.email);
        setMessage(data.devResetToken ? `Dev reset token: ${data.devResetToken}` : data.message);
      }
    } catch (err) {
      setError(err.response?.data?.message || err.message || 'Something went wrong');
    }
  }

  return (
    <div className="auth-shell">
      <section className="auth-hero">
        <div className="brand-large"><MapPin /> FindMy</div>
        <h1>Private live location sharing with friends.</h1>
        <p>JWT auth, WebSocket live movement, friend invites, privacy controls, route history, and geofence alerts.</p>
        <div className="hero-card"><ShieldCheck /> Portfolio-ready Spring Boot + React project.</div>
      </section>

      <form className="auth-card" onSubmit={submit}>
        <h2>{mode === 'login' ? 'Welcome back' : mode === 'signup' ? 'Create account' : 'Forgot password'}</h2>
        {mode === 'signup' && (
          <label>Display name
            <input value={form.displayName} onChange={(e) => update('displayName', e.target.value)} placeholder="Alex Morgan" />
          </label>
        )}
        <label>Email
          <input type="email" value={form.email} onChange={(e) => update('email', e.target.value)} placeholder="you@example.com" />
        </label>
        {mode !== 'forgot' && (
          <label>Password
            <input type="password" value={form.password} onChange={(e) => update('password', e.target.value)} placeholder="••••••••" />
          </label>
        )}
        {error && <div className="alert error">{error}</div>}
        {message && <div className="alert success">{message}</div>}
        <button className="primary-btn">{mode === 'login' ? 'Log in' : mode === 'signup' ? 'Sign up' : 'Create reset token'}</button>
        <div className="auth-switcher">
          <button type="button" onClick={() => setMode('login')}>Login</button>
          <button type="button" onClick={() => setMode('signup')}>Sign up</button>
          <button type="button" onClick={() => setMode('forgot')}>Forgot password</button>
        </div>
      </form>
    </div>
  );
}
