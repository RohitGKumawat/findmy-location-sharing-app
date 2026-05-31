import { useState } from 'react';
import { Check, ShieldAlert, UserPlus, X } from 'lucide-react';
import { findmyApi } from '../api/findmyApi.js';

export default function FriendsPanel({ friends, pending, presence, selectedUserId, setSelectedUserId, onChanged }) {
  const [email, setEmail] = useState('');
  const [error, setError] = useState('');

  async function invite(e) {
    e.preventDefault();
    setError('');
    try {
      await findmyApi.invite(email);
      setEmail('');
      await onChanged();
    } catch (err) {
      setError(err.response?.data?.message || err.message);
    }
  }

  async function accept(id) { await findmyApi.accept(id); await onChanged(); }
  async function reject(id) { await findmyApi.reject(id); await onChanged(); }
  async function block(id) { await findmyApi.block(id); await onChanged(); }

  return (
    <section className="panel">
      <h3>Friends</h3>
      <form className="inline-form" onSubmit={invite}>
        <input value={email} onChange={(e) => setEmail(e.target.value)} placeholder="friend@email.com" />
        <button><UserPlus size={16} /></button>
      </form>
      {error && <div className="alert error compact">{error}</div>}

      {pending.length > 0 && <h4>Pending invites</h4>}
      {pending.map((p) => (
        <div className="person-row" key={p.friendshipId}>
          <img src={p.avatarUrl} alt="" />
          <div><strong>{p.displayName}</strong><small>{p.email}</small></div>
          <button className="icon-btn" onClick={() => accept(p.friendshipId)}><Check size={14} /></button>
          <button className="icon-btn" onClick={() => reject(p.friendshipId)}><X size={14} /></button>
        </div>
      ))}

      <h4>Accepted</h4>
      {friends.length === 0 && <p className="muted">Invite another test account to demo live sharing.</p>}
      {friends.map((f) => {
        const live = presence[f.userId]?.online || f.online;
        return (
          <div className={`person-row selectable ${selectedUserId === f.userId ? 'selected' : ''}`} key={f.userId} onClick={() => setSelectedUserId(f.userId)}>
            <img src={f.avatarUrl} alt="" />
            <div><strong>{f.displayName}</strong><small>{live ? 'online now' : `last seen ${f.lastSeenAt ? new Date(f.lastSeenAt).toLocaleString() : 'never'}`}</small></div>
            <button className="icon-btn" onClick={(e) => { e.stopPropagation(); block(f.userId); }}><ShieldAlert size={14} /></button>
          </div>
        );
      })}
    </section>
  );
}
