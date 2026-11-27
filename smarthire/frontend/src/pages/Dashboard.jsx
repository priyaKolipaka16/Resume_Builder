import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../api/client.js';
import { useAuth } from '../auth/AuthContext.jsx';
import Alert from '../components/Alert.jsx';
import Field from '../components/Field.jsx';
import Spinner from '../components/Spinner.jsx';

const EMPTY = { headline: '', education: '', experienceSummary: '', location: '' };

export default function Dashboard() {
  const { user, setUser } = useAuth();

  // phone verification
  const [phoneCode, setPhoneCode] = useState('');
  const [phoneNotice, setPhoneNotice] = useState('');
  const [phoneError, setPhoneError] = useState('');
  const [phoneBusy, setPhoneBusy] = useState(false);

  // profile
  const [profile, setProfile] = useState(EMPTY);
  const [profileLoading, setProfileLoading] = useState(true);
  const [profileError, setProfileError] = useState('');
  const [profileNotice, setProfileNotice] = useState('');
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    api.getProfile()
      .then((p) => setProfile({
        headline: p.headline || '',
        education: p.education || '',
        experienceSummary: p.experienceSummary || '',
        location: p.location || '',
      }))
      .catch((err) => setProfileError(err.message))
      .finally(() => setProfileLoading(false));
  }, []);

  async function sendCode() {
    setPhoneError('');
    setPhoneNotice('');
    setPhoneBusy(true);
    try {
      const res = await api.sendPhoneOtp();
      setPhoneNotice(res.message);
    } catch (err) {
      setPhoneError(err.message);
    } finally {
      setPhoneBusy(false);
    }
  }

  async function verifyPhone(ev) {
    ev.preventDefault();
    setPhoneError('');
    setPhoneNotice('');
    if (!/^\d{4,10}$/.test(phoneCode.trim())) return setPhoneError('Enter the code from the text message.');
    setPhoneBusy(true);
    try {
      const updated = await api.verifyPhone({ code: phoneCode.trim() });
      setUser(updated);
      setPhoneCode('');
      setPhoneNotice('Phone number verified.');
    } catch (err) {
      setPhoneError(err.message);
    } finally {
      setPhoneBusy(false);
    }
  }

  const setP = (k) => (ev) => setProfile((p) => ({ ...p, [k]: ev.target.value }));

  async function saveProfile(ev) {
    ev.preventDefault();
    setProfileError('');
    setProfileNotice('');
    setSaving(true);
    try {
      await api.saveProfile(profile);
      setProfileNotice('Profile saved.');
    } catch (err) {
      setProfileError(err.message);
    } finally {
      setSaving(false);
    }
  }

  return (
    <>
      <h1>Hello, {user.fullName.split(' ')[0]}</h1>

      <section className="panel" aria-labelledby="verif">
        <h2 id="verif">Verification</h2>
        <ul className="status-list">
          <li><span className="dot ok" aria-hidden="true" /> Email {user.email} is verified</li>
          <li>
            <span className={`dot ${user.phoneVerified ? 'ok' : 'todo'}`} aria-hidden="true" />{' '}
            Phone {user.phone} is {user.phoneVerified ? 'verified' : 'not verified yet'}
          </li>
        </ul>
        {!user.phoneVerified && (
          <>
            <p className="muted">Verify your phone to unlock resume upload. We will text you a code.</p>
            <Alert kind="success">{phoneNotice}</Alert>
            <Alert>{phoneError}</Alert>
            <div className="row">
              <button type="button" className="btn btn-ghost" onClick={sendCode} disabled={phoneBusy}>Send code</button>
            </div>
            <form onSubmit={verifyPhone} className="inline-form" noValidate>
              <Field
                label="Code from text message"
                inputMode="numeric"
                autoComplete="one-time-code"
                value={phoneCode}
                onChange={(e) => setPhoneCode(e.target.value.replace(/\D/g, ''))}
                maxLength={10}
              />
              <button className="btn" disabled={phoneBusy}>Verify phone</button>
            </form>
          </>
        )}
        {user.phoneVerified && (
          <p><Link to="/upload" className="btn">Upload your resume</Link></p>
        )}
      </section>

      <section className="panel" aria-labelledby="prof">
        <h2 id="prof">Your profile</h2>
        {profileLoading ? (
          <Spinner label="Loading your profile" />
        ) : (
          <form onSubmit={saveProfile}>
            <Alert kind="success">{profileNotice}</Alert>
            <Alert>{profileError}</Alert>
            <Field label="Headline" maxLength={150} value={profile.headline} onChange={setP('headline')} hint="For example: B.Tech student, backend developer" />
            <Field label="Location" maxLength={100} value={profile.location} onChange={setP('location')} />
            <Field label="Education" as="textarea" rows={3} maxLength={2000} value={profile.education} onChange={setP('education')} />
            <Field label="Experience summary" as="textarea" rows={5} maxLength={4000} value={profile.experienceSummary} onChange={setP('experienceSummary')} />
            <button className="btn" disabled={saving}>{saving ? 'Saving...' : 'Save profile'}</button>
          </form>
        )}
      </section>
    </>
  );
}
