import { useState } from 'react';
import { api } from '../api.js';
import { formatDateTime, formatMoney } from '../format.js';
import { useData } from '../useData.js';
import { Badge, ErrorBanner, Loading } from '../components/Status.jsx';

export default function Deliveries({ refreshKey, onChanged }) {
  const { data: rows, error } = useData(api.deliveries, refreshKey);
  const [actionError, setActionError] = useState('');
  const [editingId, setEditingId] = useState(null);
  const [actualAt, setActualAt] = useState('');

  async function saveActual(id) {
    setActionError('');
    try {
      await api.updateActual(id, actualAt);
      setEditingId(null);
      setActualAt('');
      onChanged();
    } catch (e) {
      setActionError(e.message);
    }
  }

  return (
    <section>
      <h2>Deliveries</h2>
      <ErrorBanner message={error || actionError} />
      <Loading data={rows} error={error} />
      {rows && (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Delivery ID</th>
                <th>Vendor</th>
                <th>Contract</th>
                <th>Scheduled</th>
                <th>Actual</th>
                <th>SLA (min)</th>
                <th>Status</th>
                <th>Delay (min)</th>
                <th className="num">Payout</th>
                <th className="num">Penalty</th>
                <th className="num">Net</th>
              </tr>
            </thead>
            <tbody>
              {rows.length === 0 && (
                <tr>
                  <td colSpan="11" className="muted center">No deliveries yet.</td>
                </tr>
              )}
              {rows.map((d) => (
                <tr key={d.id}>
                  <td>{d.deliveryId}</td>
                  <td>{d.vendorName}</td>
                  <td>{d.contractName}</td>
                  <td>{formatDateTime(d.scheduledAt)}</td>
                  <td>
                    {d.actualAt ? (
                      formatDateTime(d.actualAt)
                    ) : editingId === d.id ? (
                      <span className="inline-edit">
                        <input type="datetime-local" value={actualAt} onChange={(e) => setActualAt(e.target.value)} />
                        <button className="small" onClick={() => saveActual(d.id)}>Save</button>
                        <button className="small ghost" onClick={() => setEditingId(null)}>Cancel</button>
                      </span>
                    ) : (
                      <button className="small ghost" onClick={() => setEditingId(d.id)}>Set arrival time</button>
                    )}
                  </td>
                  <td>{d.slaMinutes}</td>
                  <td><Badge status={d.status} /></td>
                  <td>{d.delayMinutes || '—'}</td>
                  <td className="num">{formatMoney(d.payout)}</td>
                  <td className="num">{d.penaltyAmount > 0 ? formatMoney(d.penaltyAmount) : '—'}</td>
                  <td className="num">{formatMoney(d.netPayable)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  );
}
