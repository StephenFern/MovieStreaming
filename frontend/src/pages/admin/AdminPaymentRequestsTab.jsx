import { useEffect, useState } from 'react';
import { api } from '../../api/client';

export default function AdminPaymentRequestsTab() {
  const [requests, setRequests] = useState([]);
  const [error, setError] = useState(null);
  const [busyId, setBusyId] = useState(null);

  async function load() {
    try {
      setRequests(await api.get('/subscriptions/payment-requests/pending'));
      setError(null);
    } catch (err) {
      setError(err.message);
    }
  }

  useEffect(() => {
    load();
  }, []);

  async function handleApprove(request) {
    setBusyId(request.id);
    try {
      await api.post(`/subscriptions/payment-requests/${request.id}/approve`);
      load();
    } catch (err) {
      setError(err.message);
    } finally {
      setBusyId(null);
    }
  }

  async function handleReject(request) {
    const reason = window.prompt('Reason for rejecting this request?', 'Could not verify payment');
    if (reason === null) {
      return;
    }
    setBusyId(request.id);
    try {
      await api.post(`/subscriptions/payment-requests/${request.id}/reject`, { reason });
      load();
    } catch (err) {
      setError(err.message);
    } finally {
      setBusyId(null);
    }
  }

  return (
    <div>
      <p className="subtitle">
        Pending UPI payment claims. Verify the payment arrived (check your own UPI app), then approve or reject -
        approving activates the subscription immediately.
      </p>

      {error && <p className="error">{error}</p>}

      {requests.length === 0 && <p className="subtitle">Nothing pending.</p>}

      <table>
        <thead>
          <tr>
            <th>User</th>
            <th>Plan</th>
            <th>Reference</th>
            <th>Submitted</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          {requests.map((request) => (
            <tr key={request.id}>
              <td>{request.userEmail}</td>
              <td>{request.planName}</td>
              <td>{request.referenceNote || '—'}</td>
              <td>{new Date(request.createdAt).toLocaleString()}</td>
              <td style={{ display: 'flex', gap: 8 }}>
                <button disabled={busyId === request.id} onClick={() => handleApprove(request)}>
                  Approve
                </button>
                <button className="secondary" disabled={busyId === request.id} onClick={() => handleReject(request)}>
                  Reject
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
