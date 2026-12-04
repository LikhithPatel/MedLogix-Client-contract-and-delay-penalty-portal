import { api } from '../api.js';
import { formatDateTime } from '../format.js';
import { useData } from '../useData.js';
import { ErrorBanner, Loading } from '../components/Status.jsx';

export default function AuditTrail({ refreshKey }) {
  const { data: rows, error } = useData(api.audit, refreshKey);

  return (
    <section>
      <h2>Audit Trail</h2>
      <p className="muted">Every calculation and import is saved here and survives restarts (latest 200 shown).</p>
      <ErrorBanner message={error} />
      <Loading data={rows} error={error} />
      {rows && (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>When</th>
                <th>Action</th>
                <th>Delivery</th>
                <th>Details</th>
              </tr>
            </thead>
            <tbody>
              {rows.length === 0 && (
                <tr>
                  <td colSpan="4" className="muted center">Nothing recorded yet.</td>
                </tr>
              )}
              {rows.map((r) => (
                <tr key={r.id}>
                  <td>{formatDateTime(r.createdAt)}</td>
                  <td>{r.action}</td>
                  <td>{r.deliveryId || '—'}</td>
                  <td>{r.details}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  );
}
