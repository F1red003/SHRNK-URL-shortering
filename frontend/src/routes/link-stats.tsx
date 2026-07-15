import { Link, useParams } from 'react-router-dom';
import { ArrowLeft, RefreshCw } from 'lucide-react';
import {
  Area,
  AreaChart,
  CartesianGrid,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';
import { ApiError } from '../lib/api/client';
import type { LinkStats } from '../lib/api/links';
import { useLinks, useLinkStats } from '../lib/query/links';
import { CopyButton } from '../components/copy-button';

/** Link detail: total clicks, clicks-per-day chart, and top referers. */
export function Component() {
  const { id } = useParams();
  const linkId = Number(id);
  const statsQuery = useLinkStats(linkId);
  // The stats payload has no shortUrl; the (usually cached) list provides it.
  const shortUrl = useLinks().data?.find((link) => link.id === linkId)?.shortUrl;

  if (statsQuery.isPending) {
    return (
      <div className="links links--loading" aria-label="Loading stats…">
        {Array.from({ length: 3 }, (_, i) => (
          <div className="links__skeleton" key={i} />
        ))}
      </div>
    );
  }

  if (statsQuery.isError) {
    const status = statsQuery.error instanceof ApiError ? statsQuery.error.status : undefined;
    return (
      <div className="state" role="alert">
        <h2 className="state__title">
          {status === 404 ? 'Link not found' : status === 401 ? 'Session expired' : 'Couldn’t load stats'}
        </h2>
        <p className="state__body">
          {status === 404
            ? 'This link doesn’t exist or belongs to another account.'
            : status === 401
              ? 'Please sign in again to see this link’s stats.'
              : statsQuery.error.message}
        </p>
        <Link to="/" className="btn btn--ghost">
          Back to your links
        </Link>
      </div>
    );
  }

  const stats = statsQuery.data;
  return (
    <section className="stats">
      <Link to="/" className="stats__back">
        <ArrowLeft size={15} aria-hidden /> Your links
      </Link>

      <header className="stats__head">
        <div className="stats__ident">
          <h1 className="created__line">
            <span className="created__prefix">{shortUrl ? `${new URL(shortUrl).host}/` : ''}</span>
            <span className="created__code">{stats.shortCode}</span>
          </h1>
          {shortUrl && <CopyButton text={shortUrl} label="Copy" className="copy-btn--solid" />}
        </div>
        <p className="stats__dest" title={stats.originalUrl}>
          → {stats.originalUrl}
        </p>
      </header>

      <div className="stats__meta">
        <div className="hero-stat">
          <p className="hero-stat__label">Total clicks</p>
          <p className="hero-stat__value">{stats.totalClicks.toLocaleString()}</p>
        </div>
        <p className="stats__hint">
          Updated periodically — recent clicks can lag by up to a minute.
          <button
            type="button"
            className="icon-btn icon-btn--sm"
            onClick={() => statsQuery.refetch()}
            aria-label="Refresh stats"
          >
            <RefreshCw size={14} aria-hidden className={statsQuery.isFetching ? 'is-spinning' : undefined} />
          </button>
        </p>
      </div>

      {stats.totalClicks === 0 && stats.series.length === 0 ? (
        <div className="state">
          <h2 className="state__title">No clicks yet</h2>
          <p className="state__body">
            Share your link — clicks show up here as a daily chart and a breakdown by traffic
            source.
          </p>
        </div>
      ) : (
        <div className="stats__grid">
          <ClicksChart series={stats.series} />
          <TopReferers referers={stats.topReferers} />
        </div>
      )}
    </section>
  );
}

const dayFormat = new Intl.DateTimeFormat(undefined, { month: 'short', day: 'numeric' });

/** "Jul 12" from "2026-07-12" without UTC/local off-by-one-day drift. */
function formatDay(isoDate: string): string {
  const [y, m, d] = isoDate.split('-').map(Number);
  if (!y || !m || !d) return isoDate;
  return dayFormat.format(new Date(y, m - 1, d));
}

function ClicksChart({ series }: { series: LinkStats['series'] }) {
  const singlePoint = series.length === 1;
  return (
    <div className="card chart">
      <h2 className="card__title">Clicks per day</h2>
      <div className="chart__plot">
        <ResponsiveContainer width="100%" height={240}>
          <AreaChart data={series} margin={{ top: 8, right: 12, bottom: 0, left: 0 }}>
            <CartesianGrid stroke="var(--hairline)" strokeWidth={1} vertical={false} />
            <XAxis
              dataKey="date"
              tickFormatter={formatDay}
              tick={{ fill: 'var(--muted)', fontSize: 11 }}
              tickLine={false}
              axisLine={{ stroke: 'var(--hairline)' }}
              interval="preserveStartEnd"
              minTickGap={24}
            />
            <YAxis
              allowDecimals={false}
              width={36}
              tick={{ fill: 'var(--muted)', fontSize: 11, fontFamily: 'var(--font-mono)' }}
              tickLine={false}
              axisLine={false}
            />
            <Tooltip
              content={<ChartTip />}
              cursor={{ stroke: 'var(--hairline)', strokeWidth: 1 }}
              isAnimationActive={false}
            />
            <Area
              type="monotone"
              dataKey="clicks"
              isAnimationActive={false}
              stroke="var(--chart-series)"
              strokeWidth={2}
              strokeLinejoin="round"
              strokeLinecap="round"
              fill="var(--chart-series)"
              fillOpacity={0.1}
              // A one-day series has no line to see; show the point itself.
              dot={singlePoint ? { r: 4, fill: 'var(--chart-series)', stroke: 'var(--panel)', strokeWidth: 2 } : false}
              activeDot={{ r: 4, fill: 'var(--chart-series)', stroke: 'var(--panel)', strokeWidth: 2 }}
            />
          </AreaChart>
        </ResponsiveContainer>
      </div>

      {/* Non-hover twin of the chart: same numbers, plain rows. */}
      <details className="chart__table">
        <summary>View as table</summary>
        <table>
          <thead>
            <tr>
              <th scope="col">Day</th>
              <th scope="col">Clicks</th>
            </tr>
          </thead>
          <tbody>
            {series.map((point) => (
              <tr key={point.date}>
                <td>{formatDay(point.date)}</td>
                <td className="mono">{point.clicks.toLocaleString()}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </details>
    </div>
  );
}

interface ChartTipProps {
  active?: boolean;
  label?: string;
  payload?: Array<{ value?: number }>;
}

function ChartTip({ active, label, payload }: ChartTipProps) {
  const value = payload?.[0]?.value;
  if (!active || value === undefined || label === undefined) return null;
  return (
    <div className="chart-tip">
      <span className="chart-tip__value">{value.toLocaleString()}</span>
      <span className="chart-tip__label">
        {value === 1 ? 'click' : 'clicks'} · {formatDay(label)}
      </span>
    </div>
  );
}

function TopReferers({ referers }: { referers: LinkStats['topReferers'] }) {
  const max = Math.max(...referers.map((r) => r.clicks), 1);
  return (
    <div className="card">
      <h2 className="card__title">Top referers</h2>
      {referers.length === 0 ? (
        <p className="card__empty">No referer data yet.</p>
      ) : (
        <ol className="referers">
          {referers.map((entry) => (
            <li className="referers__row" key={entry.referer}>
              <span className="referers__label" title={entry.referer}>
                {entry.referer === 'direct' ? 'Direct / none' : entry.referer}
              </span>
              <span className="referers__bar">
                <span className="referers__fill" style={{ width: `${(entry.clicks / max) * 100}%` }} />
              </span>
              <span className="referers__value mono">{entry.clicks.toLocaleString()}</span>
            </li>
          ))}
        </ol>
      )}
    </div>
  );
}
