import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../api/client.js';
import { jobsCache } from '../api/jobsCache.js';
import Alert from '../components/Alert.jsx';
import Spinner from '../components/Spinner.jsx';

export function ScoreBar({ score }) {
  if (score === null || score === undefined) {
    return <p className="muted">Match not estimated for this listing.</p>;
  }
  const tone = score >= 70 ? 'high' : score >= 40 ? 'mid' : 'low';
  return (
    <div className="score">
      <div className={`bar bar-${tone}`} role="img" aria-label={`Estimated match ${score} percent`}>
        <span style={{ width: `${score}%` }} />
      </div>
      <strong>{score}% estimated match</strong>
    </div>
  );
}

export function SkillChips({ matched, missing }) {
  return (
    <div className="skill-groups">
      {matched.length > 0 && (
        <div>
          <h4>You have</h4>
          <ul className="chips">{matched.map((s) => <li key={s} className="chip chip-have">{s}</li>)}</ul>
        </div>
      )}
      {missing.length > 0 && (
        <div>
          <h4>Not found on your resume</h4>
          <ul className="chips">{missing.map((s) => <li key={s} className="chip chip-miss">{s}</li>)}</ul>
        </div>
      )}
    </div>
  );
}

export function formatDate(iso) {
  if (!iso) return '';
  const d = new Date(iso);
  return Number.isNaN(d.getTime()) ? '' : d.toLocaleString();
}

export default function Recommendations() {
  const [data, setData] = useState(null);
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(true);

  const load = useCallback(() => {
    setLoading(true);
    setError(null);
    api.recommendations()
      .then((res) => { jobsCache.set(res); setData(res); })
      .catch((err) => setError(err))
      .finally(() => setLoading(false));
  }, []);

  useEffect(() => { load(); }, [load]);

  if (loading) return <Spinner label="Finding jobs that fit your skills" />;

  if (error) {
    return (
      <>
        <h1>Job matches</h1>
        <Alert>{error.message}</Alert>
        {error.status === 409 ? (
          <p><Link to="/upload" className="btn">Go to resume upload</Link></p>
        ) : (
          <p><button type="button" className="btn btn-ghost" onClick={load}>Try again</button></p>
        )}
      </>
    );
  }

  return (
    <>
      <div className="title-row">
        <h1>Job matches</h1>
        <button type="button" className="btn btn-ghost btn-small" onClick={load}>Refresh</button>
      </div>

      {data.demo && <Alert kind="warning"><strong>Sample data.</strong> {data.message}</Alert>}
      {!data.demo && data.message && <Alert kind="info">{data.message}</Alert>}

      <p className="muted">
        Source: {data.source}. Fetched {formatDate(data.fetchedAt)}. Based on your skills: {data.resumeSkills.join(', ')}.
        Scores are estimates and some listings only include a short description.
        {data.source === 'Adzuna' && (
          <> Jobs by <a href="https://www.adzuna.com" target="_blank" rel="noopener noreferrer">Adzuna</a>.</>
        )}
      </p>

      {data.items.length === 0 ? (
        <p>No jobs to show right now. Try again later or add more skills to your resume.</p>
      ) : (
        <ul className="job-list">
          {data.items.map((job) => (
            <li key={job.id} className="job-card">
              <h2><Link to={`/jobs/${encodeURIComponent(job.id)}`}>{job.title}</Link></h2>
              <p className="muted">{[job.company, job.location].filter(Boolean).join(', ')}</p>
              <ScoreBar score={job.score} />
              <SkillChips matched={job.matchedSkills} missing={job.missingSkills} />
              <p>{job.explanation}</p>
              <div className="row">
                <Link to={`/jobs/${encodeURIComponent(job.id)}`} className="btn btn-ghost btn-small">View details</Link>
                {job.applyUrl && (
                  <a className="btn btn-small" href={job.applyUrl} target="_blank" rel="noopener noreferrer">View listing</a>
                )}
              </div>
            </li>
          ))}
        </ul>
      )}
    </>
  );
}
