import { useEffect, useState } from 'react';
import { BellRing, Trash2 } from 'lucide-react';
import { findmyApi } from '../api/findmyApi.js';

export default function GeofencePanel({ friends }) {
  const [items, setItems] = useState([]);
  const [form, setForm] = useState({ targetUserId: '', name: 'Home', centerLat: 51.5072, centerLng: -0.1276, radiusMeters: 150, eventType: 'ARRIVE' });

  async function load() { setItems(await findmyApi.geofences()); }
  useEffect(() => { load().catch(console.error); }, []);

  function update(key, value) { setForm((prev) => ({ ...prev, [key]: value })); }

  async function create(e) {
    e.preventDefault();
    if (!form.targetUserId) return;
    await findmyApi.createGeofence({
      ...form,
      centerLat: Number(form.centerLat),
      centerLng: Number(form.centerLng),
      radiusMeters: Number(form.radiusMeters)
    });
    await load();
  }

  async function remove(id) { await findmyApi.deleteGeofence(id); await load(); }

  return (
    <section className="panel">
      <h3>Geofence alerts</h3>
      <form className="stack-form" onSubmit={create}>
        <select value={form.targetUserId} onChange={(e) => update('targetUserId', e.target.value)}>
          <option value="">Choose friend</option>
          {friends.map((f) => <option key={f.userId} value={f.userId}>{f.displayName}</option>)}
        </select>
        <input value={form.name} onChange={(e) => update('name', e.target.value)} />
        <div className="two-cols">
          <input type="number" step="0.0001" value={form.centerLat} onChange={(e) => update('centerLat', e.target.value)} />
          <input type="number" step="0.0001" value={form.centerLng} onChange={(e) => update('centerLng', e.target.value)} />
        </div>
        <div className="two-cols">
          <input type="number" value={form.radiusMeters} onChange={(e) => update('radiusMeters', e.target.value)} />
          <select value={form.eventType} onChange={(e) => update('eventType', e.target.value)}>
            <option value="ARRIVE">Arrive</option>
            <option value="LEAVE">Leave</option>
          </select>
        </div>
        <button className="secondary-btn"><BellRing size={16} /> Add alert</button>
      </form>

      {items.map((g) => (
        <div className="session-row" key={g.id}>
          <span>{g.name}</span>
          <small>{g.targetDisplayName} · {g.eventType} · {g.radiusMeters}m</small>
          <button className="icon-btn" onClick={() => remove(g.id)}><Trash2 size={14} /></button>
        </div>
      ))}
    </section>
  );
}
