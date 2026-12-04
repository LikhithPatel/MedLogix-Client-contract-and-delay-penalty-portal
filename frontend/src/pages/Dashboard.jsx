import { api } from '../api.js';
import { formatMoney } from '../format.js';
import { useData } from '../useData.js';
import { ErrorBanner, Loading } from '../components/Status.jsx';

function Card({ label, value, tone }) {
  return (
    <div className={`card ${tone || ''}`}>
      <div className="card-label">{label}</div>
      <div className="card-value">{value}</div>
    </div>
  );
}

export default function Dashboard({ refreshKey }) {
  const { data: s, error } = useData(api.summary, refreshKey);

  return (
    <section>
      <h2>Operations Dashboard</h2>
      <ErrorBanner message={error} />
      <Loading data={s} error={error} />
      {s && (
        <>
          {s.totalDeliveries === 0 && (
            <div className="banner info">
              No deliveries yet. Open <strong>Import Deliveries</strong> and load the sample file or your own CSV.
            </div>
          )}
          <div className="cards">
            <Card label="Total deliveries" value={s.totalDeliveries} />
            <Card label="Delayed deliveries" value={s.delayedDeliveries} tone="bad" />
            <Card label="Delay rate" value={`${s.delayRatePercent}%`} tone="bad" />
            <Card label="Pending (no arrival time)" value={s.pendingDeliveries} tone="warn" />
          </div>
          <div className="cards">
            <Card label="Gross vendor payout" value={formatMoney(s.grossPayout)} />
            <Card label="Penalties deducted (5%)" value={formatMoney(s.totalPenalty)} tone="bad" />
            <Card label="Net payable" value={formatMoney(s.netPayable)} tone="good" />
            <Card label="Rejected records" value={s.rejectedRecords} tone="warn" />
          </div>
        </>
      )}
    </section>
  );
}
