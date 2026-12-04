import { api } from '../api.js';
import { formatMoney } from '../format.js';
import { useData } from '../useData.js';
import { ErrorBanner, Loading } from '../components/Status.jsx';

export default function VendorStatements({ refreshKey }) {
  const { data: rows, error } = useData(api.vendors, refreshKey);

  const total = (field) => (rows || []).reduce((sum, r) => sum + Number(r[field]), 0);

  return (
    <section>
      <div className="section-head">
        <h2>Vendor Payout Statements</h2>
        <button className="ghost" onClick={() => window.print()}>Print / Save as PDF</button>
      </div>
      <p className="muted">
        Net payable = gross payout minus a flat 5% penalty on every delivery that arrived after its SLA window.
        Pending deliveries carry no penalty until an arrival time is recorded.
      </p>
      <ErrorBanner message={error} />
      <Loading data={rows} error={error} />
      {rows && (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Vendor</th>
                <th className="num">Deliveries</th>
                <th className="num">Delayed</th>
                <th className="num">Pending</th>
                <th className="num">Gross payout</th>
                <th className="num">Penalty</th>
                <th className="num">Net payable</th>
              </tr>
            </thead>
            <tbody>
              {rows.length === 0 && (
                <tr>
                  <td colSpan="7" className="muted center">No data yet.</td>
                </tr>
              )}
              {rows.map((r) => (
                <tr key={r.vendorName}>
                  <td>{r.vendorName}</td>
                  <td className="num">{r.totalDeliveries}</td>
                  <td className="num">{r.delayedDeliveries}</td>
                  <td className="num">{r.pendingDeliveries}</td>
                  <td className="num">{formatMoney(r.grossPayout)}</td>
                  <td className="num">{formatMoney(r.totalPenalty)}</td>
                  <td className="num strong">{formatMoney(r.netPayable)}</td>
                </tr>
              ))}
            </tbody>
            {rows.length > 0 && (
              <tfoot>
                <tr>
                  <td>Total</td>
                  <td className="num">{total('totalDeliveries')}</td>
                  <td className="num">{total('delayedDeliveries')}</td>
                  <td className="num">{total('pendingDeliveries')}</td>
                  <td className="num">{formatMoney(total('grossPayout'))}</td>
                  <td className="num">{formatMoney(total('totalPenalty'))}</td>
                  <td className="num strong">{formatMoney(total('netPayable'))}</td>
                </tr>
              </tfoot>
            )}
          </table>
        </div>
      )}
    </section>
  );
}
