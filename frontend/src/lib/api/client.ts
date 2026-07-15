import { clearAuth, getToken } from './auth-storage';

/**
 * Base URL of the Shrnk backend. Read once at module load from VITE_API_URL,
 * defaulting to the local backend. Trailing slash trimmed so callers pass paths
 * like `/api/links`.
 */
export const API_BASE_URL = (import.meta.env.VITE_API_URL ?? 'http://localhost:8080').replace(/\/+$/, '');

/** An HTTP-level failure, carrying the status and any parsed error body. */
export class ApiError extends Error {
  status: number;
  body: unknown;

  constructor(status: number, message: string, body?: unknown) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.body = body;
  }
}

export interface ApiRequestOptions extends Omit<RequestInit, 'body'> {
  /** JSON-serializable request body. */
  body?: unknown;
  /** Attach the stored bearer token (default true). */
  auth?: boolean;
}

/**
 * Thin fetch wrapper: prefixes the base URL, attaches the JWT, serializes JSON,
 * and turns non-2xx responses into a typed {@link ApiError}. A 401 clears the
 * stored auth so the app can fall back to the sign-in flow.
 */
export async function apiRequest<T>(path: string, options: ApiRequestOptions = {}): Promise<T> {
  const { body, auth = true, headers, ...init } = options;
  const finalHeaders = new Headers(headers);

  if (body !== undefined) {
    finalHeaders.set('Content-Type', 'application/json');
  }
  if (auth) {
    const token = getToken();
    if (token) finalHeaders.set('Authorization', `Bearer ${token}`);
  }

  const response = await fetch(`${API_BASE_URL}${path}`, {
    ...init,
    headers: finalHeaders,
    body: body === undefined ? undefined : JSON.stringify(body),
  });

  if (response.status === 401) {
    clearAuth();
  }

  if (!response.ok) {
    const errorBody = await response.json().catch(() => undefined);
    const message =
      errorBody && typeof errorBody === 'object' && 'message' in errorBody
        ? String((errorBody as { message: unknown }).message)
        : `Request failed (${response.status})`;
    throw new ApiError(response.status, message, errorBody);
  }

  if (response.status === 204) {
    return undefined as T;
  }
  return (await response.json()) as T;
}
