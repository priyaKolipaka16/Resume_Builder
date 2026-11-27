import { useEffect, useState } from 'react';
import { Link, useLocation } from 'react-router-dom';
import { api } from '../api/client.js';
import Alert from '../components/Alert.jsx';
import Field from '../components/Field.jsx';

const COOLDOWN = 60;

export default function VerifyEmail() {
  const location = useLocation();
  const [email, setEmail] = useState(location.state?.email || '');
  const [code, setCode] = useState('');
  const [error, setError] = useState('');
  const [notice, setNotice] = useState(
    location.state?.justRegistered ? 'Account created. Check your inbox for the 6-digit code.' : ''
  );
  const [verified, setVerified] = useState(false);
  const [busy, setBusy] = useState(false);
  const [wait, setWait] = useState(location.state?.justRegistered ? COOLDOWN : 0);

  useEffect(() => {
    if (wait <= 0) return undefined;
    const t = setTimeout(() => setWait((w) => w - 1), 1000);
    return () => clearTimeout(t);
  }, [wait]);

  async function onVerify(ev) {
    ev.preventDefault();
    setError('');
    setNotice('');
    if (!/^\S+@\S+\.\S+$/.test(email.trim())) return setError('Enter the email you registered with.');
    if (!/^\d{6}$/.test(code.trim())) return setError('The code is 6 digits.');
    setBusy(true);
    try {
      const res = await api.verifyEmail({ email: email.trim(), code: code.trim() });
      setVerified(true);
      setNotice(res.message);
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  async function onResend() {
    setError('');
    setNotice('');
    if (!/^\S+@\S+\.\S+$/.test(email.trim())) return setError('Enter the email you registered with.');
    try {
      const res = await api.resendEmailOtp({ email: email.trim() });
      setNotice(res.message);
      setWait(COOLDOWN);
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <section className="narrow">
      <h1>Confirm your email</h1>
      <Alert kind="success">{notice}</Alert>
      <Alert>{error}</Alert>
      {verified ? (
        <p><Link to="/login" state={{ email: email.trim() }} className="btn">Log in</Link></p>
      ) : (
        <>
          <form onSubmit={onVerify} noValidate>
            <Field label="Email" type="email" autoComplete="email" value={email} onChange={(e) => setEmail(e.target.value)} />
            <Field
              label="6-digit code"
              inputMode="numeric"
              autoComplete="one-time-code"
              maxLength={6}
              value={code}
              onChange={(e) => setCode(e.target.value.replace(/\D/g, ''))}
              hint="The code expires 10 minutes after it is sent."
            />
            <button className="btn btn-block" disabled={busy}>{busy ? 'Checking...' : 'Confirm email'}</button>
          </form>
          <p>
            <button type="button" className="link-button" onClick={onResend} disabled={wait > 0}>
              {wait > 0 ? `Send a new code in ${wait}s` : 'Send a new code'}
            </button>
          </p>
        </>
      )}
    </section>
  );
}
