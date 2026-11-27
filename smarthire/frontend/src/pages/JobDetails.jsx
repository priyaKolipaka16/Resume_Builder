import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { api } from '../api/client.js';
import { jobsCache } from '../api/jobsCache.js';
import Alert from '../components/Alert.jsx';
import Spinner from '../components/Spinner.jsx';
import { ScoreBar, SkillChips, formatDate } from './Recommendations.jsx';

export default function JobDetails() {
  const { id } = useParams();
  const [data, setData] = useState(jobsCache.get());
  const [loading, setLoading] = useState(!jobsCache.get());
  const [error, setError] = useState('');

  useEffect(() => {
    if (data) return;
    api.recommendations()
      .then((res) => { jobsCache.set(res); setData(res); })
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }, [data]);

  if (loading) return <Spinner label="Loading job" />;
  if (error) return <><Alert>{error}</Alert><p><Link to="/recommendations">Back to job matches</Link></p></>;

  const job = data?.items.find((j) => j.id === id);
  if (!job) {
    return (
      <>
        <h1>Job not found</h1>
        <p className="muted">This listing is no longer in your results.</p>
        <p><Link to="/recommendations" className="btn">Back to job matches</Link></p>
      </>
    );
  }

  return (
    <article>
      <p><Link to="/recommendations">Back to job matches</Link></p>
      {data.demo && <Alert kind="warning"><strong>Sample listing.</strong> This is demonstration data, not a real opening.</Alert>}
      <h1>{job.title}</h1>
      <p className="muted">{[job.company, job.location].filter(Boolean).join(', ')}</p>
      {job.postedAt && formatDate(job.postedAt) && <p className="muted">Posted {formatDate(job.postedAt)}</p>}
      <section className="panel">
        <ScoreBar score={job.score} />
        <SkillChips matched={job.matchedSkills} missing={job.missingSkills} />
        <p>{job.explanation}</p>
        <p className="muted">This is an estimate from skills we could recognise. It does not predict whether you will be hired.</p>
      </section>
      <section className="panel">
        <h2>Description</h2>
        <p className="desc">{job.snippet || 'No description available.'}</p>
        <p className="muted">The source may shorten descriptions. Open the full listing for details.</p>
      </section>
      {job.applyUrl ? (
        <p>
          <a className="btn" href={job.applyUrl} target="_blank" rel="noopener noreferrer">Open the listing to apply</a>
        </p>
      ) : (
        <p className="muted">No application link is available for this listing.</p>
      )}
      <p className="muted">SmartHire does not submit applications for you.</p>
    </article>
  );
}
