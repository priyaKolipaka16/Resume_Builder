import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { api } from '../api/client.js';
import Alert from '../components/Alert.jsx';
import Field from '../components/Field.jsx';

const PHONE_RE = /^\+[1-9]\d{7,14}$/;

function validate(v) {
  const e = {};
  if (!v.fullName.trim()) e.fullName = 'Enter your full name.';
  if (!/^\S+@\S+\.\S+$/.test(v.email.trim())) e.email = 'Enter a valid email address.';
  if (!PHONE_RE.test(v.phone.trim())) e.phone = 'Use international format, for example +919876543210.';
  if (v.password.length < 8 || !/[A-Za-z]/.test(v.password) || !/\d/.test(v.password)) {
    e.password = 'Use at least 8 characters with a letter and a number.';
  }
  if (!v.confirmPassword) e.confirmPassword = 'Re-enter your password to confirm it.';
  else if (v.confirmPassword !== v.password) e.confirmPassword = 'Passwords do not match.';
  return e;
}

export default function Register() {
  const navigate = useNavigate();
  const [values, setValues] = useState({ fullName: '', email: '', phone: '', password: '', confirmPassword: '' });
  const [errors, setErrors] = useState({});
  const [serverError, setServerError] = useState('');
  const [busy, setBusy] = useState(false);

  const set = (k) => (ev) => setValues((v) => ({ ...v, [k]: ev.target.value }));

  async function onSubmit(ev) {
    ev.preventDefault();
    const found = validate(values);
    setErrors(found);
    setServerError('');
    if (Object.keys(found).length) return;
    setBusy(true);
    try {
      await api.register({
        fullName: values.fullName.trim(),
        email: values.email.trim(),
        phone: values.phone.trim(),
        password: values.password,
      });
      navigate('/verify-email', { state: { email: values.email.trim(), justRegistered: true } });
    } catch (err) {
      setServerError(err.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <section className="narrow">
      <h1>Create your account</h1>
      <p className="muted">We will email you a 6-digit code to confirm your address.</p>
      <Alert>{serverError}</Alert>
      <form onSubmit={onSubmit} noValidate>
        <Field label="Full name" autoComplete="name" value={values.fullName} onChange={set('fullName')} error={errors.fullName} />
        <Field label="Email" type="email" autoComplete="email" value={values.email} onChange={set('email')} error={errors.email} />
        <Field
          label="Mobile number"
          type="tel"
          autoComplete="tel"
          value={values.phone}
          onChange={set('phone')}
          hint="Include the country code, for example +919876543210. You will confirm it with a text message after you log in."
          error={errors.phone}
        />
        <Field
          label="Password"
          type="password"
          autoComplete="new-password"
          value={values.password}
          onChange={set('password')}
          hint="At least 8 characters, with a letter and a number."
          error={errors.password}
        />
        <Field
          label="Confirm password"
          type="password"
          autoComplete="new-password"
          value={values.confirmPassword}
          onChange={set('confirmPassword')}
          error={errors.confirmPassword}
        />
        <button className="btn btn-block" disabled={busy}>{busy ? 'Creating account...' : 'Create account'}</button>
      </form>
      <p className="muted">Already have an account? <Link to="/login">Log in</Link></p>
    </section>
  );
}