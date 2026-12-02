import { useState } from 'react';
import AdminExecutorsTab from './admin/AdminExecutorsTab';
import AdminPlansTab from './admin/AdminPlansTab';
import AdminPaymentRequestsTab from './admin/AdminPaymentRequestsTab';

const TABS = [
  { key: 'executors', label: 'Executors', Component: AdminExecutorsTab },
  { key: 'plans', label: 'Plans', Component: AdminPlansTab },
  { key: 'requests', label: 'Payment Requests', Component: AdminPaymentRequestsTab },
];

export default function AdminPage() {
  const [activeKey, setActiveKey] = useState(TABS[0].key);
  const active = TABS.find((tab) => tab.key === activeKey);

  return (
    <div>
      <h1>Admin</h1>
      <div className="toolbar" style={{ marginBottom: 24 }}>
        {TABS.map((tab) => (
          <button
            key={tab.key}
            className={tab.key === activeKey ? '' : 'secondary'}
            onClick={() => setActiveKey(tab.key)}
          >
            {tab.label}
          </button>
        ))}
      </div>
      <active.Component />
    </div>
  );
}
