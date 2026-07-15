import { createContext, useCallback, useContext, useMemo, useState, type ReactNode } from 'react';
import { getAuth, clearAuth, type StoredAuth } from '../api/auth-storage';
import { queryClient } from '../query/query-client';

interface AuthContextValue {
  /** The current authenticated user, or null if logged out. */
  user: StoredAuth | null;
  /** Call after a successful login/register to sync React state. */
  syncFromStorage: () => void;
  /** Log out: clear storage, clear query cache, update state. */
  signOut: () => void;
}

const AuthContext = createContext<AuthContextValue | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<StoredAuth | null>(getAuth);

  const syncFromStorage = useCallback(() => {
    setUser(getAuth());
  }, []);

  const signOut = useCallback(() => {
    clearAuth();
    queryClient.clear();
    setUser(null);
  }, []);

  const value = useMemo(() => ({ user, syncFromStorage, signOut }), [user, syncFromStorage, signOut]);

  return <AuthContext value={value}>{children}</AuthContext>;
}

export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside <AuthProvider>');
  return ctx;
}
