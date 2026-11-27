import { useEffect, useState } from 'react';
import { Link, useLocation } from 'react-router-dom';
import { api } from '../api/client.js';
import Alert from '../components/Alert.jsx';
import Field from '../components/Field.jsx';

const COOLDOWN = 60;

export default function ResetPassword() {
  const location = useLocation();
  const [email, setEmail] = useState(location.state?.email || '');
  const [code, setCode] = useState('');
  const [newPassword, setNewPassword] = useState('');
  const [confirm, setConfirm] = useState('');
  const [errors, setErrors] = useState({});
  const [error, setError] = useState('');
  const [notice, setNotice] = useState(
    location.state?.codeSent ? 'If an account exists for this email, a 6-digit code is on its way. Check your spam folder too.' : ''
  );
  const [done, setDone] = useState(false);
  const [busy, setBusy] = useState(false);
  const [wait, setWait] = useState(location.state?.codeSent ? COOLDOWN : 0);

  useEffect(() => {
    if (wait <= 0) return undefined;
    const t = setTimeout(() => setWait((w) => w - 1), 1000);
    return () => clearTimeout(t);
  }, [wait]);

  function validate() {
    const e = {};
    if (!/^\S+@\S+\.\S+$/.test(email.trim())) e.email = 'Enter the email you registered with.';
    if (!/^\d{6}$/.test(code.trim())) e.code = 'The code is 6 digits.';
    if (newPassword.length < 8 || !/[A-Za-z]/.test(newPassword) || !/\d/.test(newPassword)) {
      e.newPassword = 'Use at least 8 characters with a letter and a number.';
    }
    if (!confirm) e.confirm = 'Re-enter your new password to confirm it.';
    else if (confirm !== newPassword) e.confirm = 'Passwords do not match.';
    return e;
  }

  async function onSubmit(ev) {
    ev.preventDefault();
    setError('');
    setNotice('');
    const found = validate();
    setErrors(found);
    if (Object.keys(found).length) return;
    setBusy(true);
    try {
      const res = await api.resetPassword({ email: email.trim(), code: code.trim(), newPassword });
      setNotice(res.message);
      setDone(true);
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
      const res = await api.forgotPassword({ email: email.trim() });
      setNotice(res.message);
      setWait(COOLDOWN);
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <section className="narrow">
      <h1>Reset your password</h1>
      <Alert kind="success">{notice}</Alert>
      <Alert>{error}</Alert>
      {done ? (
        <p><Link to="/login" state={{ email: email.trim() }} className="btn">Log in</Link></p>
      ) : (
        <>
          <form onSubmit={onSubmit} noValidate>
            <Field label="Email" type="email" autoComplete="email" value={email} onChange={(e) => setEmail(e.target.value)} error={errors.email} />
            <Field
              label="6-digit code"
              inputMode="numeric"
              autoComplete="one-time-code"
              maxLength={6}
              value={code}
              onChange={(e) => setCode(e.target.value.replace(/\D/g, ''))}
              hint="The code expires 10 minutes after it is sent."
              error={errors.code}
            />
            <Field
              label="New password"
              type="password"
              autoComplete="new-password"
              value={newPassword}
              onChange={(e) => setNewPassword(e.target.value)}
              hint="At least 8 characters, with a letter and a number."
              error={errors.newPassword}
            />
            <Field
              label="Confirm new password"
              type="password"
              autoComplete="new-password"
              value={confirm}
              onChange={(e) => setConfirm(e.target.value)}
              error={errors.confirm}
            />
            <button className="btn btn-block" disabled={busy}>{busy ? 'Updating...' : 'Update password'}</button>
          </form>
          <p>
            <button type="button" className="link-button" onClick={onResend} disabled={wait > 0}>
              {wait > 0 ? `Send a new code in ${wait}s` : 'Send a new code'}
            </button>
          </p>
          <p className="muted"><Link to="/login">Back to log in</Link></p>
        </>
      )}
    </section>
  );
}