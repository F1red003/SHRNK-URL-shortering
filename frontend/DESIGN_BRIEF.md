# Shrnk — Frontend Design Brief

> A design brief derived from the actual backend API. Every screen maps to a real
> endpoint and data shape. Backend: stateless Spring Boot JSON API + JWT auth.

## Product in one line
**Shrnk** is a URL shortener with click analytics. A signed-in user shortens long
URLs into short codes, shares them, and sees how often each link is clicked — over
time and by traffic source.

## Who it's for
Individuals and small teams sharing links (marketers, creators, developers) who want
a clean, fast dashboard to create links and understand their performance. Not an
enterprise admin console — keep it focused and uncluttered.

## Tech context (constraints that shape the UI)
- **Backend is a stateless JSON API.** The frontend is a separate SPA that talks to it over HTTP.
- **Auth is JWT bearer tokens.** Login/register returns a token; the SPA stores it and
  sends `Authorization: Bearer <token>` on every authenticated request.
  **Tokens expire after 1 hour** → the UI must handle "session expired" gracefully
  (redirect to login, preserve intent).
- No server-rendered pages, no cookies/sessions. All state lives client-side + API.
- The short link itself (`https://host/{code}`) is served by the backend as a 302
  redirect — **not** a frontend route. The frontend only *displays and copies* short
  URLs; it never resolves them.

## Screens

### 1. Auth (Register / Login)
Single focused screen, toggle between the two modes.
- **Register:** email + password. Rules to reflect in inline validation: valid email
  (≤255 chars), password **8–100 chars**. Duplicate email → **409** ("email already registered").
- **Login:** email + password. Bad credentials → **401** ("invalid email or password").
- On success both return `{ token, tokenType: "Bearer", email }` → store token, go to dashboard.
- States: idle, submitting (disabled + spinner), field-level errors, form-level error banner.

### 2. Dashboard — Links list (home after login)
The primary screen. Two things: **create a link** and **see all your links with click counts.**

- **Create-link control** (prominent, top): one URL input + "Shorten" button. Validation:
  must start with `http://` or `https://`, be a valid URL, ≤2048 chars. On success a new
  row appears with its short URL and a **copy-to-clipboard** action (the key repeated
  interaction — make it satisfying: click → "Copied!").
- **Links table/cards** — from `GET /api/links`, each item has:
  - `shortCode`, `shortUrl` (the shareable link, with copy button)
  - `originalUrl` (the destination — truncate with tooltip/title)
  - `totalClicks` (headline number per link)
  - `createdAt` (relative time, e.g. "2 days ago")
  - Row click / "View stats" → link detail screen.
- Sort default: newest first (that's the API order).
- **Empty state:** no links yet → friendly prompt pointing at the create input.
- States: loading skeletons, empty, error, and the just-created row highlighted.

### 3. Link detail — Analytics
From `GET /api/links/{id}/stats`. This is where the **data-viz** lives.
- Header: the short code / short URL (copyable), the destination URL, and `totalClicks`
  as a big stat.
- **Time-series chart** — `series: [{ date, clicks }]` (daily click counts,
  oldest→newest). A line or area chart of clicks per day. Handle 1-point and empty series gracefully.
- **Top referers** — `topReferers: [{ referer, clicks }]`, busiest first, up to 10.
  A horizontal bar list. Note: a missing referer is returned as the literal string
  **`"direct"`** — label it "Direct / none" nicely.
- **Important data nuance:** stats come from a background aggregation worker that runs on
  an interval (default 60s), so **recent clicks can lag** the totals shown here by up to a
  minute. Consider a subtle "updated periodically" note or a manual refresh, and don't
  imply real-time.
- States: loading, empty ("no clicks yet — share your link"), error.

## Full API reference (data shapes)

| Method | Path | Auth | Body / returns |
|---|---|---|---|
| POST | `/api/auth/register` | – | `{email, password}` → **201** `{token, tokenType, email}`; **409** duplicate |
| POST | `/api/auth/login` | – | `{email, password}` → **200** `{token, tokenType, email}`; **401** bad creds |
| POST | `/api/links` | ✔ | `{url}` → **201** `{shortCode, shortUrl, originalUrl}` |
| GET | `/api/links` | ✔ | → `[{id, shortCode, shortUrl, originalUrl, totalClicks, createdAt}]` |
| GET | `/api/links/{id}/stats` | ✔ | → `{linkId, shortCode, originalUrl, totalClicks, series:[{date, clicks}], topReferers:[{referer, clicks}]}` |
| GET | `/{code}` | – | **302** redirect (backend-served; not a frontend route) |

Error responses are clean JSON (`{ error/message }`) with HTTP status: **401**
unauthenticated, **404** not found / not owned, **409** conflict, **400** validation.

## Cross-cutting UX to design for
- **Session expiry (401 mid-session):** any authenticated call can 401 when the 1-hour
  token lapses → clear token, route to login, ideally return them to where they were.
- **Ownership:** users only ever see their own links; a stats request for a link they
  don't own returns **404** (treat as "not found").
- **Copy-to-clipboard** is the signature micro-interaction — appears in the created-link
  confirmation, the list, and the detail header.
- **Loading / empty / error** states for every data view (list and stats).
- Responsive: usable on mobile (creators check stats on phones); the table should reflow to cards.

## Aesthetic direction (open — designer's call)
No brand guidelines exist yet, so there's room to define one. Suggested mood: **clean,
modern, developer-friendly SaaS** — confident typography, generous whitespace, one strong
accent color, a proper dark mode. The link list and the analytics charts are the two
moments to make feel polished. Keep it lightweight and fast, not heavy/enterprise.
