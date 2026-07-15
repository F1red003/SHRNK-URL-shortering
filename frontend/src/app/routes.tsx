import { createBrowserRouter, Navigate } from 'react-router-dom';
import { AppShell } from './AppShell';
import { getAuth } from '../lib/api/auth-storage';

/**
 * Loader that redirects to /auth if the user has no stored token.
 * Runs before every protected route's component is rendered.
 */
function requireAuth() {
  if (!getAuth()) {
    return new Response(null, {
      status: 302,
      headers: { Location: '/auth' },
    });
  }
  return null;
}

/**
 * If the user is already logged in and hits /auth, bounce to dashboard.
 */
function redirectIfAuthed() {
  if (getAuth()) {
    return new Response(null, {
      status: 302,
      headers: { Location: '/' },
    });
  }
  return null;
}

/**
 * Route tree. The shell is the layout; feature routes are code-split via `lazy`
 * so each screen (and its heavy deps, e.g. charts) loads only when visited.
 */
export const router = createBrowserRouter([
  {
    path: '/auth',
    loader: redirectIfAuthed,
    lazy: () => import('../routes/auth'),
  },
  {
    path: '/',
    element: <AppShell />,
    loader: requireAuth,
    // Lazy child routes resolve before first paint in a plain SPA; render
    // nothing rather than a flash of fallback UI.
    hydrateFallbackElement: null,
    children: [
      { index: true, lazy: () => import('../routes/dashboard') },
      { path: 'links/:id', lazy: () => import('../routes/link-stats') },
    ],
  },
  {
    path: '*',
    element: <Navigate to="/" replace />,
  },
]);
