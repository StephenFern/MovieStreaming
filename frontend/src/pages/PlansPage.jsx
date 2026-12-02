import { useEffect, useState } from 'react';
import { api } from '../api/client';
import { useAuth } from '../context/AuthContext';

export default function PlansPage() {
  const { user } = useAuth();
  const [plans, setPlans] = useState([]);
  const [mySubscription, setMySubscription] = useState(null);
  const [instructions, setInstructions] = useState(null);
  const [selectedPlanId, setSelectedPlanId] = useState(null);
  const [referenceNote, setReferenceNote] = useState('');
  const [error, setError] = useState(null);
  const [status, setStatus] = useState(null);

  async function load() {
    try {
      setPlans(await api.get('/plans'));
      setInstructions(await api.get('/subscriptions/payment-instructions'));
      if (user) {
        setMySubscription(await api.get('/subscriptions/me'));
      }
      setError(null);
    } catch (err) {
      setError(err.message);
    }
  }

  useEffect(() => {
    load();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [user]);

  async function handleSubmit(e) {
    e.preventDefault();
    setStatus(null);
    try {
      await api.post('/subscriptions/payment-requests', { planId: selectedPlanId, referenceNote });
      setStatus('Submitted - an admin will review it shortly.');
      setReferenceNote('');
      setSelectedPlanId(null);
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <div>
      <h1>Plans</h1>

      {error && <p className="error">{error}</p>}

      {mySubscription?.currentlyActive && (
        <p className="subtitle">
          You're on <b>{mySubscription.planName}</b>, active until {new Date(mySubscription.endDate).toLocaleDateString()}.
        </p>
      )}

      <div className="movie-grid">
        {plans.map((plan) => (
          <div key={plan.id} className="movie-card">
            <span className="title">{plan.name}</span>
            <span className="meta">
              ₹{plan.price} / {plan.billingPeriod.toLowerCase()}
            </span>
            <span className="meta">
              up to {plan.maxResolution} · {plan.maxDevices} device(s)
            </span>
            {user && (!mySubscription?.currentlyActive || mySubscription.planId !== plan.id) && (
              <div className="row">
                <button onClick={() => setSelectedPlanId(plan.id)}>Subscribe</button>
              </div>
            )}
          </div>
        ))}
      </div>

      {!user && <p className="subtitle">Log in to subscribe to a plan.</p>}

      {selectedPlanId && instructions && (
        <div style={{ marginTop: 32, maxWidth: 420 }}>
          <h1>Pay via UPI</h1>
          <p className="subtitle">
            Send payment to <b>{instructions.upiVpa}</b> ({instructions.displayName}). {instructions.note}
          </p>
          <form className="form" onSubmit={handleSubmit}>
            <label>
              Transaction reference (optional)
              <input value={referenceNote} onChange={(e) => setReferenceNote(e.target.value)} placeholder="UPI transaction ID" />
            </label>
            {status && <span className="subtitle">{status}</span>}
            <button type="submit">I've Paid</button>
          </form>
        </div>
      )}
    </div>
  );
}
