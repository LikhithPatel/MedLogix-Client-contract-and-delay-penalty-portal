import { api } from '../api.js';
import { formatDateTime } from '../format.js';
import { useData } from '../useData.js';
import { ErrorBanner, Loading } from '../components/Status.jsx';

export default function RejectedRecords({ refreshKey }) {
  const { data: rows, error } = useData(api.rejected, refreshKey);

  return (
    <section>
      <h2>Rejected Records</h2>
      <p className="muted">Rows that failed validation. Fix the source data and re-import (latest 200 shown).</p>
      <ErrorBanner message={error} />
      <Loading data={rows} error={error} />
      {rows && (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>When</th>
                <th>Source</th>
                <th>Reason</th>
                <th>Raw data</th>
              </tr>
            </thead>
            <tbody>
              {rows.length === 0 && (
                <tr>
                  <td colSpan="4" className="muted center">No rejected rows.</td>
                </tr>
              )}
              {rows.map((r) => (
                <tr key={r.id}>
                  <td>{formatDateTime(r.createdAt)}</td>
                  <td>{r.source}</td>
                  <td><strong>{r.reason}</strong></td>
                  <td className="mono">{r.rawData}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  );
}
