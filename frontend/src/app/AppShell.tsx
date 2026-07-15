import { useState } from 'react';
import { Link, Outlet, useNavigate } from 'react-router-dom';
import { LogOut, Moon, Sun } from 'lucide-react';
import { applyTheme, getCurrentTheme, type Theme } from '../lib/theme/theme';
import { useAuth } from '../lib/auth/auth-context';
import { CreateLinkForm } from '../components/create-link-form';

/**
 * The app shell: a slim top command bar (wordmark + the always-present shorten
 * field + theme toggle + user menu) over the routed content.
 */
export function AppShell() {
  const [theme, setTheme] = useState<Theme>(getCurrentTheme);
  const { user, signOut } = useAuth();
  const navigate = useNavigate();

  function toggleTheme() {
    const next: Theme = theme === 'dark' ? 'light' : 'dark';
    setTheme(next);
    applyTheme(next);
  }

  function handleSignOut() {
    signOut();
    navigate('/auth', { replace: true });
  }

  return (
    <div className="shell">
      <a href="#main" className="skip-link">
        Skip to content
      </a>
      <header className="shell__bar">
        <Link to="/" className="wordmark" aria-label="Shrnk home">
          shrnk<span className="wordmark__slash">/</span>
        </Link>

        <CreateLinkForm variant="bar" />

        <div className="shell__spacer" />

        <div className="shell__actions">
          <button
            type="button"
            className="icon-btn"
            onClick={toggleTheme}
            aria-label={theme === 'dark' ? 'Switch to light theme' : 'Switch to dark theme'}
          >
            {theme === 'dark' ? <Sun size={18} aria-hidden /> : <Moon size={18} aria-hidden />}
          </button>
          {user && (
            <>
              <span className="shell__email" title={user.email}>
                {user.email}
              </span>
              <button
                type="button"
                className="icon-btn"
                onClick={handleSignOut}
                aria-label="Sign out"
              >
                <LogOut size={18} aria-hidden />
              </button>
            </>
          )}
        </div>
      </header>

      <main id="main" className="shell__main">
        <Outlet />
      </main>
    </div>
  );
}
