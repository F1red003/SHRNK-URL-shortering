import { apiRequest } from './client';

/** One row of `GET /api/links` (newest first). */
export interface LinkSummary {
  id: number;
  shortCode: string;
  shortUrl: string;
  originalUrl: string;
  totalClicks: number;
  createdAt: string;
}

/** Response of `POST /api/links`. */
export interface CreatedLink {
  shortCode: string;
  shortUrl: string;
  originalUrl: string;
}

/** Response of `GET /api/links/{id}/stats`. */
export interface LinkStats {
  linkId: number;
  shortCode: string;
  originalUrl: string;
  totalClicks: number;
  /** Daily click counts, oldest → newest. */
  series: Array<{ date: string; clicks: number }>;
  /** Busiest first, up to 10; a missing referer is the literal string "direct". */
  topReferers: Array<{ referer: string; clicks: number }>;
}

export function fetchLinkStats(id: number): Promise<LinkStats> {
  return apiRequest<LinkStats>(`/api/links/${id}/stats`);
}

export function fetchLinks(): Promise<LinkSummary[]> {
  return apiRequest<LinkSummary[]>('/api/links');
}

export function createLink(url: string): Promise<CreatedLink> {
  return apiRequest<CreatedLink>('/api/links', { method: 'POST', body: { url } });
}
