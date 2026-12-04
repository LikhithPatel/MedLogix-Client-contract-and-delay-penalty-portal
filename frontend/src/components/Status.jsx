// Small shared pieces: error banner, loading text and status badge.
export function ErrorBanner({ message }) {
  return message ? <div className="banner error">{message}</div> : null;
}

export function Loading({ data, error }) {
  return !data && !error ? <p className="muted">Loading…</p> : null;
}

export function Badge({ status }) {
  const label = { ON_TIME: 'On time', DELAYED: 'Delayed', PENDING: 'Pending' }[status] || status;
  return <span className={`badge ${status?.toLowerCase()}`}>{label}</span>;
}
