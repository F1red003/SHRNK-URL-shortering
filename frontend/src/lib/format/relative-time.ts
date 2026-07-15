const rtf = new Intl.RelativeTimeFormat(undefined, { numeric: 'auto' });

const STEPS: Array<[limit: number, divisor: number, unit: Intl.RelativeTimeFormatUnit]> = [
  [60, 1, 'second'],
  [3600, 60, 'minute'],
  [86400, 3600, 'hour'],
  [604800, 86400, 'day'],
  [2629800, 604800, 'week'],
  [31557600, 2629800, 'month'],
  [Infinity, 31557600, 'year'],
];

/** "2 days ago" from an ISO timestamp; empty string if unparseable. */
export function relativeTime(iso: string, now: Date = new Date()): string {
  const then = new Date(iso).getTime();
  if (Number.isNaN(then)) return '';
  const elapsedSec = Math.max(0, (now.getTime() - then) / 1000);
  for (const [limit, divisor, unit] of STEPS) {
    if (elapsedSec < limit) return rtf.format(-Math.round(elapsedSec / divisor), unit);
  }
  return '';
}
