/**
 * Light/dark theme, persisted under a versioned key. The initial value is
 * applied by an inline script in index.html (before first paint); this module
 * is the source of truth for reading and updating it afterward.
 */
export type Theme = 'light' | 'dark';

const THEME_KEY = 'shrnk.theme.v1';

export function getStoredTheme(): Theme | null {
  const value = localStorage.getItem(THEME_KEY);
  return value === 'light' || value === 'dark' ? value : null;
}

/** Whatever the pre-paint script already put on <html>, falling back to light. */
export function getCurrentTheme(): Theme {
  return document.documentElement.getAttribute('data-theme') === 'dark' ? 'dark' : 'light';
}

export function applyTheme(theme: Theme): void {
  document.documentElement.setAttribute('data-theme', theme);
  localStorage.setItem(THEME_KEY, theme);
}
