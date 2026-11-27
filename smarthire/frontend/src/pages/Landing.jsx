import { Link } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext.jsx';

export default function Landing() {
  const { user } = useAuth();
  return (
    <>
      <section className="hero">
        <div className="hero-copy">
          <h1>See which jobs fit the skills on your resume.</h1>
          <p className="lead">
            Upload a PDF or DOCX. SmartHire reads your skills, looks up current openings, and shows what you
            already match and what is missing for each one.
          </p>
          <div className="hero-actions">
            {user ? (
              <Link to="/upload" className="btn">Upload your resume</Link>
            ) : (
              <>
                <Link to="/register" className="btn">Create account</Link>
                <Link to="/login" className="btn btn-ghost">Log in</Link>
              </>
            )}
          </div>
        </div>

        <figure className="ledger" aria-label="Example of a match result">
          <figcaption>Example only. Not a real listing.</figcaption>
          <div className="ledger-job">Java Backend Developer</div>
          <div className="ledger-score">
            <div className="bar" role="img" aria-label="Example match estimate 80 percent">
              <span style={{ width: '80%' }} />
            </div>
            <strong>80% estimated match</strong>
          </div>
          <div className="ledger-cols">
            <div>
              <h2>On your resume</h2>
              <ul className="chips">
                <li className="chip chip-have">Java</li>
                <li className="chip chip-have">Spring Boot</li>
                <li className="chip chip-have">MySQL</li>
                <li className="chip chip-have">Git</li>
              </ul>
            </div>
            <div>
              <h2>Not found yet</h2>
              <ul className="chips">
                <li className="chip chip-miss">Kubernetes</li>
              </ul>
            </div>
          </div>
        </figure>
      </section>

      <section className="steps" aria-labelledby="how">
        <h2 id="how">How it works</h2>
        <ol>
          <li>
            <h3>Confirm it is you</h3>
            <p>We send a code to your email and a text message to your phone. Both must be confirmed before you upload.</p>
          </li>
          <li>
            <h3>Upload your resume</h3>
            <p>PDF or DOCX, up to 5 MB. We list the skills, education, projects and experience we found.</p>
          </li>
          <li>
            <h3>Review your matches</h3>
            <p>Jobs are ranked by estimated fit, with matched skills, missing skills and a link to the employer's listing.</p>
          </li>
        </ol>
      </section>

      <section className="notes" aria-labelledby="know">
        <h2 id="know">Good to know</h2>
        <ul>
          <li>Match scores are estimates from skills in your resume and in the listing. They are not a prediction of hiring decisions.</li>
          <li>SmartHire does not apply to jobs for you. Each listing links to the employer or job board.</li>
          <li>If the live job source is not available, the page says so and any sample listings are clearly marked.</li>
        </ul>
      </section>
    </>
  );
}
