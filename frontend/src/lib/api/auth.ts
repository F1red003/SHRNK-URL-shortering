import { apiRequest } from './client';
import { setAuth, clearAuth } from './auth-storage';

/** Backend auth response shape (POST /api/auth/register, POST /api/auth/login). */
export interface AuthResponse {
  token: string;
  tokenType: string;
  email: string;
}

export async function register(email: string, password: string): Promise<AuthResponse> {
  const res = await apiRequest<AuthResponse>('/api/auth/register', {
    method: 'POST',
    body: { email, password },
    auth: false,
  });
  setAuth({ token: res.token, email: res.email });
  return res;
}

export async function login(email: string, password: string): Promise<AuthResponse> {
  const res = await apiRequest<AuthResponse>('/api/auth/login', {
    method: 'POST',
    body: { email, password },
    auth: false,
  });
  setAuth({ token: res.token, email: res.email });
  return res;
}

export function logout(): void {
  clearAuth();
}
