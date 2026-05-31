import { useEffect, useState } from 'react';
import { RadioTower, StopCircle } from 'lucide-react';
import { findmyApi } from '../api/findmyApi.js';

export default function SharingPanel({ friends }) {
  const [targetUserId, setTargetUserId] = useState('');
  const [duration, setDuration] = useState('FIFTEEN_MIN');
  const [exact, setExact] = useState(true);
  const [sessions, setSessions] = useState([]);

  async function load() { setSessions(await findmyApi.mySharing()); }
  useEffect(() => { load().catch(console.error); }, []);

  async function start(e) {
    e.preventDefault();
    if (!targetUserId) return;
    await findmyApi.startSharing({ targetUserId, duration, exact });
    await load();
  }

  async function stop(id) {
    await findmyApi.stopSharing(id);
    await load();
  }

  return (
    <section className="panel">
      <h3>Location sharing</h3>
      <form className="stack-form" onSubmit={start}>
        <select value={targetUserId} onChange={(e) => setTargetUserId(e.target.value)}>
          <option value="">Choose friend</option>
          {friends.map((f) => <option key={f.userId} value={f.userId}>{f.displayName}</option>)}
        </select>
        <select value={duration} onChange={(e) => setDuration(e.target.value)}>
          <option value="FIFTEEN_MIN">15 minutes</option>
          <option value="ONE_HOUR">1 hour</option>
          <option value="ALWAYS">Always</option>
        </select>
        <label className="check-row"><input type="checkbox" checked={exact} onChange={(e) => setExact(e.target.checked)} /> Exact location</label>
        <button className="secondary-btn"><RadioTower size={16} /> Start sharing</button>
      </form>

      <h4>Active shares</h4>
      {sessions.length === 0 && <p className="muted">No active sessions.</p>}
      {sessions.map((s) => {
        const friend = friends.find((f) => f.userId === s.targetUserId);
        return (
          <div className="session-row" key={s.id}>
            <span>{friend?.displayName || s.targetUserId}</span>
            <small>{s.duration} · {s.exact ? 'exact' : 'approx'} · {s.expiresAt ? new Date(s.expiresAt).toLocaleTimeString() : 'always'}</small>
            <button className="icon-btn" onClick={() => stop(s.targetUserId)}><StopCircle size={15} /></button>
          </div>
        );
      })}
    </section>
  );
}
