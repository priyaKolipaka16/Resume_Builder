import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext.jsx';
import Alert from '../components/Alert.jsx';
import Field from '../components/Field.jsx';

export default function Login() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [email, setEmail] = useState(location.state?.email || '');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [needsVerify, setNeedsVerify] = useState(false);
  const [busy, setBusy] = useState(false);

  async function onSubmit(ev) {
    ev.preventDefault();
    setError('');
    setNeedsVerify(false);
    if (!email.trim() || !password) return setError('Enter your email and password.');
    setBusy(true);
    try {
      await login(email.trim(), password);
      navigate(location.state?.from || '/dashboard', { replace: true });
    } catch (err) {
      setError(err.message);
      setNeedsVerify(err.status === 403);
    } finally {
      setBusy(false);
    }
  }

  return (
    <section className="narrow">
      <h1>Log in</h1>
      <Alert>{error}</Alert>
      {needsVerify && (
        <p><Link to="/verify-email" state={{ email: email.trim() }}>Enter your verification code</Link></p>
      )}
      <form onSubmit={onSubmit} noValidate>
        <Field label="Email" type="email" autoComplete="email" value={email} onChange={(e) => setEmail(e.target.value)} />
        <Field label="Password" type="password" autoComplete="current-password" value={password} onChange={(e) => setPassword(e.target.value)} />
        <button className="btn btn-block" disabled={busy}>{busy ? 'Logging in...' : 'Log in'}</button>
      </form>
	<p><Link to="/forgot-password">Forgot password?</Link></p>
      <p className="muted">New here? <Link to="/register">Create an account</Link></p>
    </section>
  );
}
