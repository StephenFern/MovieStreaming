import { useEffect, useState } from 'react';
import { api } from '../../api/client';

const BLANK_PLAN = { name: '', price: '', billingPeriod: 'MONTHLY', maxResolution: '720p', maxDevices: 1 };

export default function AdminPlansTab() {
  const [plans, setPlans] = useState([]);
  const [error, setError] = useState(null);
  const [newPlan, setNewPlan] = useState(BLANK_PLAN);

  async function load() {
    try {
      setPlans(await api.get('/plans/admin'));
      setError(null);
    } catch (err) {
      setError(err.message);
    }
  }

  useEffect(() => {
    load();
  }, []);

  async function handleCreate(e) {
    e.preventDefault();
    try {
      await api.post('/plans', {
        name: newPlan.name,
        price: Number(newPlan.price),
        billingPeriod: newPlan.billingPeriod,
        maxResolution: newPlan.maxResolution,
        maxDevices: Number(newPlan.maxDevices),
        active: true,
      });
      setNewPlan(BLANK_PLAN);
      load();
    } catch (err) {
      setError(err.message);
    }
  }

  async function handleTogglePrice(plan, newPrice) {
    try {
      await api.put(`/plans/${plan.id}`, { ...plan, price: Number(newPrice) });
      load();
    } catch (err) {
      setError(err.message);
    }
  }

  async function handleDeactivate(plan) {
    try {
      await api.del(`/plans/${plan.id}`);
      load();
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <div>
      <p className="subtitle">Plans shown to users on the Plans page. Deactivating keeps existing subscribers unaffected - it only hides the plan from new signups.</p>

      {error && <p className="error">{error}</p>}

      <table>
        <thead>
          <tr>
            <th>Name</th>
            <th>Price</th>
            <th>Period</th>
            <th>Max res.</th>
            <th>Devices</th>
            <th>Active</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          {plans.map((plan) => (
            <tr key={plan.id}>
              <td>{plan.name}</td>
              <td>
                <input
                  type="number"
                  defaultValue={plan.price}
                  onBlur={(e) => e.target.value !== String(plan.price) && handleTogglePrice(plan, e.target.value)}
                />
              </td>
              <td>{plan.billingPeriod}</td>
              <td>{plan.maxResolution}</td>
              <td>{plan.maxDevices}</td>
              <td>{plan.active ? 'yes' : 'no'}</td>
              <td>
                {plan.active && <button className="danger" onClick={() => handleDeactivate(plan)}>Deactivate</button>}
              </td>
            </tr>
          ))}
        </tbody>
      </table>

      <div style={{ marginTop: 32 }}>
        <h1>New plan</h1>
        <form className="toolbar" onSubmit={handleCreate}>
          <input placeholder="Name" value={newPlan.name} onChange={(e) => setNewPlan({ ...newPlan, name: e.target.value })} required />
          <input
            placeholder="Price"
            type="number"
            value={newPlan.price}
            onChange={(e) => setNewPlan({ ...newPlan, price: e.target.value })}
            style={{ maxWidth: 100 }}
            required
          />
          <select value={newPlan.billingPeriod} onChange={(e) => setNewPlan({ ...newPlan, billingPeriod: e.target.value })}>
            <option value="MONTHLY">Monthly</option>
            <option value="YEARLY">Yearly</option>
          </select>
          <select value={newPlan.maxResolution} onChange={(e) => setNewPlan({ ...newPlan, maxResolution: e.target.value })}>
            <option value="480p">480p</option>
            <option value="720p">720p</option>
            <option value="1080p">1080p</option>
          </select>
          <input
            placeholder="Devices"
            type="number"
            value={newPlan.maxDevices}
            onChange={(e) => setNewPlan({ ...newPlan, maxDevices: e.target.value })}
            style={{ maxWidth: 90 }}
          />
          <button type="submit">Create</button>
        </form>
      </div>
    </div>
  );
}
