import { Link, NavLink, Outlet, useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext.jsx';

export default function Layout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  return (
    <>
      <a className="skip-link" href="#main">Skip to content</a>
      <header className="site-header">
        <div className="container header-inner">
          <Link to="/" className="brand">SmartHire</Link>
          <nav aria-label="Main">
            {user ? (
              <>
                <NavLink to="/dashboard">Dashboard</NavLink>
                <NavLink to="/upload">Resume</NavLink>
                <NavLink to="/recommendations">Jobs</NavLink>
                <button
                  type="button"
                  className="link-button"
                  onClick={() => { logout(); navigate('/'); }}
                >
                  Log out
                </button>
              </>
            ) : (
              <>
                <NavLink to="/login">Log in</NavLink>
                <Link to="/register" className="btn btn-small">Create account</Link>
              </>
            )}
          </nav>
        </div>
      </header>
      <main id="main" className="container main">
        <Outlet />
      </main>
      <footer className="site-footer">
        <div className="container">
          Match scores are estimates based on skills found in your resume and in each listing. They do not predict hiring decisions.
        </div>
      </footer>
    </>
  );
}
