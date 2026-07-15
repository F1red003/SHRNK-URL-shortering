import { Link, useNavigate } from 'react-router-dom';
import { BarChart2 } from 'lucide-react';
import { ApiError } from '../lib/api/client';
import type { LinkSummary } from '../lib/api/links';
import { useLastCreatedLink, useLinks } from '../lib/query/links';
import { relativeTime } from '../lib/format/relative-time';
import { CopyButton } from '../components/copy-button';
import { CreateLinkForm } from '../components/create-link-form';

/** Dashboard: the just-created hero + the user's links with click counts. */
export function Component() {
  const linksQuery = useLinks();
  const lastCreated = useLastCreatedLink();

  return (
    <section className="dash">
      {lastCreated && (
        <div className="created" key={lastCreated.shortCode}>
          <p className="created__eyebrow">Link created</p>
          <div className="created__row">
            {/* Display + copy only — opening it would count as a click on your own link. */}
            <span className="created__line">
              <span className="created__prefix">{prefixOf(lastCreated.shortUrl)}</span>
              <span className="created__code">{lastCreated.shortCode}</span>
            </span>
            <CopyButton text={lastCreated.shortUrl} label="Copy" className="copy-btn--solid" />
          </div>
          <p className="created__dest" title={lastCreated.originalUrl}>
            → {lastCreated.originalUrl}
          </p>
        </div>
      )}

      {/* The shell's create control is hidden on small screens; offer it here —
          unless the empty state below already shows the same form. */}
      {!(linksQuery.isSuccess && linksQuery.data.length === 0) && (
        <div className="dash__create-mobile">
          <CreateLinkForm variant="page" />
        </div>
      )}

      <header className="dash__head">
        <h1 className="dash__title">Your links</h1>
      </header>

      <LinksTable query={linksQuery} justCreatedCode={lastCreated?.shortCode} />
    </section>
  );
}

function LinksTable({
  query,
  justCreatedCode,
}: {
  query: ReturnType<typeof useLinks>;
  justCreatedCode: string | undefined;
}) {
  if (query.isPending) {
    return (
      <div className="links links--loading" aria-label="Loading links…">
        {Array.from({ length: 4 }, (_, i) => (
          <div className="links__skeleton" key={i} />
        ))}
      </div>
    );
  }

  if (query.isError) {
    const expired = query.error instanceof ApiError && query.error.status === 401;
    return (
      <div className="state" role="alert">
        <h2 className="state__title">{expired ? 'Session expired' : 'Couldn’t load your links'}</h2>
        <p className="state__body">
          {expired ? 'Please sign in again to see your links.' : query.error.message}
        </p>
        {!expired && (
          <button type="button" className="btn btn--ghost" onClick={() => query.refetch()}>
            Try again
          </button>
        )}
      </div>
    );
  }

  if (query.data.length === 0) {
    return (
      <div className="state">
        <h2 className="state__title">No links yet</h2>
        <p className="state__body">
          Paste a long URL below and it becomes a short code you can share anywhere.
        </p>
        <CreateLinkForm variant="page" />
      </div>
    );
  }

  const maxClicks = Math.max(...query.data.map((link) => link.totalClicks), 1);

  return (
    <div className="links">
      <table className="links__table">
        <thead>
          <tr>
            <th scope="col">Short link</th>
            <th scope="col">Destination</th>
            <th scope="col" className="links__num">Clicks</th>
            <th scope="col">Created</th>
            <th scope="col">
              <span className="visually-hidden">Actions</span>
            </th>
          </tr>
        </thead>
        <tbody>
          {query.data.map((link) => (
            <LinkRow key={link.id} link={link} maxClicks={maxClicks} isNew={link.shortCode === justCreatedCode} />
          ))}
        </tbody>
      </table>
    </div>
  );
}

function LinkRow({ link, maxClicks, isNew }: { link: LinkSummary; maxClicks: number; isNew: boolean }) {
  const navigate = useNavigate();
  const weight = Math.max(link.totalClicks / maxClicks, link.totalClicks > 0 ? 0.04 : 0);
  return (
    <tr
      className={`links__row ${isNew ? 'is-new' : ''}`}
      onClick={() => navigate(`/links/${link.id}`)}
    >
      <td>
        <span className="code">
          {/* The row's one destination is the stats page; sharing happens via copy. */}
          <Link
            className="code__line"
            to={`/links/${link.id}`}
            onClick={(event) => event.stopPropagation()}
          >
            <span className="code__prefix">{prefixOf(link.shortUrl)}</span>
            <span className="code__text">{link.shortCode}</span>
          </Link>
          {/* The signature: an amber underline carrying this code's click weight. */}
          <span className="code__track" aria-hidden>
            <span className="code__fill" style={{ width: `${weight * 100}%` }} />
          </span>
        </span>
      </td>
      <td className="links__dest">
        <span title={link.originalUrl}>{link.originalUrl}</span>
      </td>
      <td className="links__num mono">
        {link.totalClicks.toLocaleString()}
        <span className="links__num-unit">{link.totalClicks === 1 ? ' click' : ' clicks'}</span>
      </td>
      <td className="links__when" title={new Date(link.createdAt).toLocaleString()}>
        {relativeTime(link.createdAt)}
      </td>
      <td className="links__actions" onClick={(event) => event.stopPropagation()}>
        <CopyButton text={link.shortUrl} />
        <Link
          to={`/links/${link.id}`}
          className="copy-btn"
          aria-label={`View stats for ${link.shortCode}`}
        >
          <BarChart2 size={15} aria-hidden />
        </Link>
      </td>
    </tr>
  );
}

/** "localhost:8080/" from "http://localhost:8080/k3Rf9Qa" — display-only. */
function prefixOf(shortUrl: string): string {
  try {
    const parsed = new URL(shortUrl);
    return `${parsed.host}/`;
  } catch {
    return '';
  }
}
