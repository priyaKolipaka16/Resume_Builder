import { useEffect, useRef, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../api/client.js';
import { useAuth } from '../auth/AuthContext.jsx';
import Alert from '../components/Alert.jsx';
import Spinner from '../components/Spinner.jsx';

const MAX_BYTES = 5 * 1024 * 1024;
const SECTION_TITLES = { education: 'Education', experience: 'Experience', projects: 'Projects' };

function checkFile(file) {
  const name = file.name.toLowerCase();
  if (!name.endsWith('.pdf') && !name.endsWith('.docx')) return 'Only PDF and DOCX files are supported.';
  if (file.size > MAX_BYTES) return 'This file is larger than 5 MB.';
  if (file.size === 0) return 'This file is empty.';
  return '';
}

function ResumeResult({ resume }) {
  const sections = Object.entries(resume.sections || {});
  return (
    <section className="panel" aria-labelledby="result">
      <h2 id="result">What we found in {resume.originalFilename}</h2>
      {resume.message && (
        <Alert kind={resume.parseStatus === 'PARSED' && resume.skills.length ? 'success' : 'warning'}>{resume.message}</Alert>
      )}
      {resume.skills.length > 0 && (
        <>
          <h3>Skills</h3>
          <ul className="chips">
            {resume.skills.map((s) => <li key={s} className="chip chip-have">{s}</li>)}
          </ul>
          <p className="muted">Skills are matched against a fixed list, so some of your skills may be missing here.</p>
        </>
      )}
      {sections.map(([key, lines]) => (
        <div key={key}>
          <h3>{SECTION_TITLES[key] || key}</h3>
          <ul className="plain-list">
            {lines.map((l, i) => <li key={i}>{l}</li>)}
          </ul>
        </div>
      ))}
      {resume.parseStatus === 'PARSED' && resume.skills.length > 0 && (
        <p><Link to="/recommendations" className="btn">See job matches</Link></p>
      )}
    </section>
  );
}

export default function Upload() {
  const { user } = useAuth();
  const inputRef = useRef(null);
  const [file, setFile] = useState(null);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const [resume, setResume] = useState(null);
  const [loadingLatest, setLoadingLatest] = useState(true);

  useEffect(() => {
    api.latestResume()
      .then(setResume)
      .catch((err) => { if (err.status !== 404) setError(err.message); })
      .finally(() => setLoadingLatest(false));
  }, []);

  function onPick(ev) {
    const picked = ev.target.files?.[0] || null;
    setError('');
    if (picked) {
      const problem = checkFile(picked);
      if (problem) {
        setError(problem);
        setFile(null);
        ev.target.value = '';
        return;
      }
    }
    setFile(picked);
  }

  async function onUpload(ev) {
    ev.preventDefault();
    if (!file) return setError('Choose a PDF or DOCX file first.');
    setError('');
    setBusy(true);
    try {
      const res = await api.uploadResume(file);
      setResume(res);
      setFile(null);
      if (inputRef.current) inputRef.current.value = '';
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <>
      <h1>Your resume</h1>
      {!user.phoneVerified ? (
        <Alert kind="warning">
          Verify your phone number to upload a resume. <Link to="/dashboard">Go to verification</Link>
        </Alert>
      ) : (
        <section className="panel" aria-labelledby="up">
          <h2 id="up">Upload a resume</h2>
          <p className="muted">PDF or DOCX, up to 5 MB. Scanned images are not supported; use a text-based file.</p>
          <Alert>{error}</Alert>
          <form onSubmit={onUpload}>
            <div className="field">
              <label htmlFor="resume-file">Resume file</label>
              <input id="resume-file" ref={inputRef} type="file"
                accept=".pdf,.docx,application/pdf,application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                onChange={onPick} disabled={busy} />
            </div>
            <button className="btn" disabled={busy || !file}>{busy ? 'Uploading...' : 'Upload and read resume'}</button>
          </form>
          {busy && <Spinner label="Uploading and reading your resume" />}
        </section>
      )}
      {loadingLatest ? <Spinner label="Loading your latest resume" /> : resume && <ResumeResult resume={resume} />}
      {!loadingLatest && !resume && user.phoneVerified && (
        <p className="muted">You have not uploaded a resume yet.</p>
      )}
    </>
  );
}
