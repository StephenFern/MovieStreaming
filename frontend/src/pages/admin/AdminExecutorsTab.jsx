import { useEffect, useState } from 'react';
import { api } from '../../api/client';

export default function AdminExecutorsTab() {
  const [executors, setExecutors] = useState([]);
  const [edits, setEdits] = useState({});
  const [error, setError] = useState(null);
  const [savingName, setSavingName] = useState(null);

  async function load() {
    try {
      const stats = await api.get('/admin/executors');
      setExecutors(stats);
      setError(null);
    } catch (err) {
      setError(err.message);
    }
  }

  useEffect(() => {
    load();
    const interval = setInterval(load, 5000);
    return () => clearInterval(interval);
  }, []);

  function editValue(name, field, fallback) {
    return edits[name]?.[field] ?? fallback;
  }

  function setEdit(name, field, value) {
    setEdits((current) => ({ ...current, [name]: { ...current[name], [field]: value } }));
  }

  async function handleSave(executor) {
    setSavingName(executor.name);
    setError(null);
    try {
      const corePoolSize = Number(editValue(executor.name, 'corePoolSize', executor.corePoolSize));
      const maxPoolSize = Number(editValue(executor.name, 'maxPoolSize', executor.maxPoolSize));
      const updated = await api.put(`/admin/executors/${executor.name}`, { corePoolSize, maxPoolSize });
      setExecutors((current) => current.map((e) => (e.name === updated.name ? updated : e)));
    } catch (err) {
      setError(err.message);
    } finally {
      setSavingName(null);
    }
  }

  return (
    <div>
      <p className="subtitle">
        Live thread pools for the Server JVM's domain services. Changes apply immediately, within each
        executor's configured ceiling (maxAllowed).
      </p>

      {error && <p className="error">{error}</p>}

      <table>
        <thead>
          <tr>
            <th>Name</th>
            <th>Core</th>
            <th>Max</th>
            <th>Ceiling</th>
            <th>Active</th>
            <th>Queued</th>
            <th>Completed</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          {executors.map((executor) => (
            <tr key={executor.name}>
              <td>{executor.name}</td>
              <td>
                <input
                  type="number"
                  min={1}
                  value={editValue(executor.name, 'corePoolSize', executor.corePoolSize)}
                  onChange={(e) => setEdit(executor.name, 'corePoolSize', e.target.value)}
                />
              </td>
              <td>
                <input
                  type="number"
                  min={1}
                  max={executor.maxAllowed}
                  value={editValue(executor.name, 'maxPoolSize', executor.maxPoolSize)}
                  onChange={(e) => setEdit(executor.name, 'maxPoolSize', e.target.value)}
                />
              </td>
              <td>{executor.maxAllowed}</td>
              <td>{executor.activeCount}</td>
              <td>{executor.queueSize}</td>
              <td>{executor.completedTaskCount}</td>
              <td>
                <button disabled={savingName === executor.name} onClick={() => handleSave(executor)}>
                  {savingName === executor.name ? 'Saving...' : 'Apply'}
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
