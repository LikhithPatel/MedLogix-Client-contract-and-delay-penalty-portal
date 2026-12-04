import { useState } from 'react';
import { api } from '../api.js';
import { ErrorBanner } from '../components/Status.jsx';

const EMPTY_FORM = {
  deliveryId: '',
  vendorName: '',
  contractName: '',
  scheduledAt: '',
  actualAt: '',
  slaMinutes: '30',
  payout: '',
};

export default function ImportData({ onChanged }) {
  const [result, setResult] = useState(null);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const [form, setForm] = useState(EMPTY_FORM);

  async function run(action) {
    setBusy(true);
    setError('');
    try {
      setResult(await action());
      onChanged();
    } catch (e) {
      setError(e.message);
    } finally {
      setBusy(false);
    }
  }

  const setField = (name) => (e) => setForm({ ...form, [name]: e.target.value });

  return (
    <section>
      <h2>Import Deliveries</h2>
      <ErrorBanner message={error} />

      <div className="panel">
        <h3>Upload a delivery log (CSV or JSON)</h3>
        <p className="muted">
          CSV columns: <code>deliveryId, vendorName, contractName, scheduledAt, actualAt, slaMinutes, payout</code>.
          Times look like <code>2026-11-02T09:00</code>. Bad rows are rejected and listed, never fatal.
        </p>
        <input
          type="file"
          accept=".csv,.json"
          disabled={busy}
          onChange={(e) => e.target.files[0] && run(() => api.importFile(e.target.files[0]))}
        />
        <p>
          <button disabled={busy} onClick={() => run(api.importSample)}>Load sample data</button>{' '}
          <span className="muted">Includes a duplicate, a missing timestamp and a negative payout on purpose.</span>
        </p>
      </div>

      <div className="panel">
        <h3>Or add one delivery manually</h3>
        <div className="form-grid">
          <input placeholder="Delivery ID" value={form.deliveryId} onChange={setField('deliveryId')} />
          <input placeholder="Vendor name" value={form.vendorName} onChange={setField('vendorName')} />
          <input placeholder="Hospital / contract" value={form.contractName} onChange={setField('contractName')} />
          <label>Scheduled
            <input type="datetime-local" value={form.scheduledAt} onChange={setField('scheduledAt')} />
          </label>
          <label>Actual (optional)
            <input type="datetime-local" value={form.actualAt} onChange={setField('actualAt')} />
          </label>
          <input placeholder="SLA minutes" value={form.slaMinutes} onChange={setField('slaMinutes')} />
          <input placeholder="Payout (₹)" value={form.payout} onChange={setField('payout')} />
        </div>
        <button
          disabled={busy}
          onClick={() => run(async () => {
            const res = await api.addDelivery(form);
            if (res.accepted === 1) setForm(EMPTY_FORM);
            return res;
          })}
        >
          Add delivery
        </button>
      </div>

      {result && (
        <div className={`banner ${result.rejected ? 'warn' : 'success'}`}>
          <strong>
            {result.accepted} of {result.total} rows accepted, {result.rejected} rejected.
          </strong>
          {result.messages.length > 0 && (
            <ul>
              {result.messages.map((m, i) => (
                <li key={i}>{m}</li>
              ))}
            </ul>
          )}
        </div>
      )}
    </section>
  );
}
