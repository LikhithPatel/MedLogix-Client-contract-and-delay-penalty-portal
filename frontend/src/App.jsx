import { useState } from 'react';
import Dashboard from './pages/Dashboard.jsx';
import Deliveries from './pages/Deliveries.jsx';
import VendorStatements from './pages/VendorStatements.jsx';
import ImportData from './pages/ImportData.jsx';
import AuditTrail from './pages/AuditTrail.jsx';
import RejectedRecords from './pages/RejectedRecords.jsx';

const PAGES = [
  { id: 'dashboard', label: 'Dashboard' },
  { id: 'deliveries', label: 'Deliveries' },
  { id: 'vendors', label: 'Vendor Statements' },
  { id: 'import', label: 'Import Deliveries' },
  { id: 'audit', label: 'Audit Trail' },
  { id: 'rejected', label: 'Rejected Records' },
];

export default function App() {
  const [page, setPage] = useState('dashboard');
  const [refreshKey, setRefreshKey] = useState(0);
  const refresh = () => setRefreshKey((k) => k + 1);

  return (
    <div className="layout">
      <aside className="sidebar">
        <h1>MedLogix</h1>
        <p className="tagline">Contract &amp; Delay Penalty Portal</p>
        <nav>
          {PAGES.map((p) => (
            <button
              key={p.id}
              className={p.id === page ? 'nav-item active' : 'nav-item'}
              onClick={() => setPage(p.id)}
            >
              {p.label}
            </button>
          ))}
        </nav>
      </aside>

      <main className="content">
        {page === 'dashboard' && <Dashboard refreshKey={refreshKey} />}
        {page === 'deliveries' && <Deliveries refreshKey={refreshKey} onChanged={refresh} />}
        {page === 'vendors' && <VendorStatements refreshKey={refreshKey} />}
        {page === 'import' && <ImportData onChanged={refresh} />}
        {page === 'audit' && <AuditTrail refreshKey={refreshKey} />}
        {page === 'rejected' && <RejectedRecords refreshKey={refreshKey} />}
      </main>
    </div>
  );
}
