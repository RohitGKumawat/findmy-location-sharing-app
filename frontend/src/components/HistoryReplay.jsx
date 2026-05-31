import { useState } from 'react';
import { format } from 'date-fns';
import { History } from 'lucide-react';
import { findmyApi } from '../api/findmyApi.js';

export default function HistoryReplay({ people, selectedUserId, setSelectedUserId }) {
  const [date, setDate] = useState(format(new Date(), 'yyyy-MM-dd'));
  const [points, setPoints] = useState([]);
  const [error, setError] = useState('');

  async function load() {
    setError('');
    try {
      setPoints(await findmyApi.history(selectedUserId, date));
    } catch (err) {
      setPoints([]);
      setError(err.response?.data?.message || err.message);
    }
  }

  return (
    <section className="panel">
      <h3>Route replay</h3>
      <div className="stack-form">
        <select value={selectedUserId} onChange={(e) => setSelectedUserId(e.target.value)}>
          {people.map((p) => <option key={p.userId} value={p.userId}>{p.displayName}</option>)}
        </select>
        <input type="date" value={date} onChange={(e) => setDate(e.target.value)} />
        <button className="secondary-btn" onClick={load}><History size={16} /> Load history</button>
      </div>
      {error && <div className="alert error compact">{error}</div>}
      <div className="history-list">
        {points.map((p, i) => (
          <div className="history-point" key={`${p.recordedAt}-${i}`}>
            <span>{new Date(p.recordedAt).toLocaleTimeString()}</span>
            <small>{p.latitude.toFixed(4)}, {p.longitude.toFixed(4)} · {Math.round(p.speedKph || 0)} km/h</small>
          </div>
        ))}
      </div>
    </section>
  );
}
