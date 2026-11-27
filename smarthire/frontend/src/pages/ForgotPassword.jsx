import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { api } from '../api/client.js';
import Alert from '../components/Alert.jsx';
import Field from '../components/Field.jsx';

export default function ForgotPassword() {
  const navigate = useNavigate();
  const [email, setEmail] = useState('');
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  async function onSubmit(ev) {
    ev.preventDefault();
    setError('');
    if (!/^\S+@\S+\.\S+$/.test(email.trim())) return setError('Enter the email you registered with.');
    setBusy(true);
    try {
      await api.forgotPassword({ email: email.trim() });
      navigate('/reset-password', { state: { email: email.trim(), codeSent: true } });
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <section className="narrow">
      <h1>Forgot your password?</h1>
      <p className="muted">Enter your email and we will send a 6-digit code to reset it.</p>
      <Alert>{error}</Alert>
      <form onSubmit={onSubmit} noValidate>
        <Field label="Email" type="email" autoComplete="email" value={email} onChange={(e) => setEmail(e.target.value)} />
        <button className="btn btn-block" disabled={busy}>{busy ? 'Sending code...' : 'Send reset code'}</button>
      </form>
      <p className="muted"><Link to="/login">Back to log in</Link></p>
    </section>
  );
}