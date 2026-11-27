import { Link } from 'react-router-dom';

export default function NotFound() {
  return (
    <section className="narrow">
      <h1>Page not found</h1>
      <p className="muted">The page you opened does not exist.</p>
      <p><Link to="/" className="btn">Go to the home page</Link></p>
    </section>
  );
}
