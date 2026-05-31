import { useEffect, useMemo, useState } from 'react';
import { LogOut, MapPin } from 'lucide-react';
import { useAuth } from '../state/AuthContext.jsx';
import { findmyApi } from '../api/findmyApi.js';
import { useLiveLocation } from '../hooks/useLiveLocation.js';
import MapView from '../components/MapView.jsx';
import FriendsPanel from '../components/FriendsPanel.jsx';
import SharingPanel from '../components/SharingPanel.jsx';
import PrivacyPanel from '../components/PrivacyPanel.jsx';
import HistoryReplay from '../components/HistoryReplay.jsx';
import GeofencePanel from '../components/GeofencePanel.jsx';

export default function Dashboard() {
  const { user, logout } = useAuth();
  const [friends, setFriends] = useState([]);
  const [pending, setPending] = useState([]);
  const [selectedUserId, setSelectedUserId] = useState(user.id);
  const [toast, setToast] = useState('');
  const { locations, presence } = useLiveLocation(user, friends);

  async function refreshFriends() {
    const [f, p] = await Promise.all([findmyApi.friends(), findmyApi.pending()]);
    setFriends(f);
    setPending(p);
  }

  useEffect(() => { refreshFriends().catch(console.error); }, []);

  useEffect(() => {
    const handler = (event) => {
      setToast(`${event.detail.eventType}: ${event.detail.geofenceName}`);
      setTimeout(() => setToast(''), 5000);
    };
    window.addEventListener('findmy:geofence-alert', handler);
    return () => window.removeEventListener('findmy:geofence-alert', handler);
  }, []);

  const people = useMemo(() => [{ userId: user.id, displayName: `${user.displayName} (You)`, avatarUrl: user.avatarUrl }, ...friends], [user, friends]);

  return (
    <div className="dashboard">
      <header className="topbar">
        <div className="brand"><MapPin /> FindMy</div>
        <div className="topbar-actions">
          <span>{user.displayName}</span>
          <button className="ghost-btn" onClick={logout}><LogOut size={16} /> Logout</button>
        </div>
      </header>

      {toast && <div className="toast">{toast}</div>}

      <main className="layout">
        <aside className="sidebar">
          <FriendsPanel friends={friends} pending={pending} presence={presence}
                        selectedUserId={selectedUserId} setSelectedUserId={setSelectedUserId}
                        onChanged={refreshFriends} />
          <SharingPanel friends={friends} />
          <PrivacyPanel />
        </aside>

        <section className="map-section">
          <MapView user={user} friends={friends} locations={locations} selectedUserId={selectedUserId} />
        </section>

        <aside className="rightbar">
          <HistoryReplay people={people} selectedUserId={selectedUserId} setSelectedUserId={setSelectedUserId} />
          <GeofencePanel friends={friends} />
        </aside>
      </main>
    </div>
  );
}
