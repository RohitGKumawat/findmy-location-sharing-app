import { useEffect, useMemo, useRef, useState } from 'react';
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import { findmyApi } from '../api/findmyApi.js';

const WS_URL = import.meta.env.VITE_WS_URL || 'http://localhost:8080/ws';

export function useLiveLocation(user, friends) {
  const clientRef = useRef(null);
  const [locations, setLocations] = useState({});
  const [presence, setPresence] = useState({});
  const friendIds = useMemo(() => friends.map((f) => f.userId), [friends]);

  useEffect(() => {
    if (!user) return;
    const token = localStorage.getItem('findmy_access_token');
    const client = new Client({
      webSocketFactory: () => new SockJS(WS_URL),
      connectHeaders: { Authorization: `Bearer ${token}` },
      reconnectDelay: 3000,
      debug: () => {}
    });

    client.onConnect = () => {
      [user.id, ...friendIds].forEach((id) => {
        client.subscribe(`/topic/location/${id}`, (msg) => {
          const payload = JSON.parse(msg.body);
          setLocations((prev) => ({ ...prev, [payload.userId]: payload }));
        });
      });
      client.subscribe('/topic/presence', (msg) => {
        const payload = JSON.parse(msg.body);
        setPresence((prev) => ({ ...prev, [payload.userId]: payload }));
      });
      client.subscribe(`/topic/geofence/${user.id}`, (msg) => {
        window.dispatchEvent(new CustomEvent('findmy:geofence-alert', { detail: JSON.parse(msg.body) }));
      });
    };

    client.activate();
    clientRef.current = client;
    return () => client.deactivate();
  }, [user, friendIds.join('|')]);

  useEffect(() => {
    if (!user) return;
    let watchId;
    const send = (position) => {
      const payload = {
        latitude: position.coords.latitude,
        longitude: position.coords.longitude,
        speedKph: position.coords.speed ? position.coords.speed * 3.6 : 0,
        battery: null,
        recordedAt: new Date().toISOString()
      };
      if (clientRef.current?.connected) {
        clientRef.current.publish({ destination: '/app/location.update', body: JSON.stringify(payload) });
      } else {
        findmyApi.updateLocation(payload).catch(() => null);
      }
    };

    if ('geolocation' in navigator) {
      watchId = navigator.geolocation.watchPosition(send, console.warn, {
        enableHighAccuracy: true,
        maximumAge: 5000,
        timeout: 10000
      });
    }

    const heartbeat = setInterval(() => {
      if (clientRef.current?.connected) {
        clientRef.current.publish({ destination: '/app/presence.heartbeat', body: '{}' });
      }
    }, 15000);

    return () => {
      if (watchId) navigator.geolocation.clearWatch(watchId);
      clearInterval(heartbeat);
    };
  }, [user]);

  return { locations, presence };
}
