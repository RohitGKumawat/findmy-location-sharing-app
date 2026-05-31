import { useEffect, useMemo, useRef } from 'react';
import mapboxgl from 'mapbox-gl';

mapboxgl.accessToken = import.meta.env.VITE_MAPBOX_TOKEN || '';

export default function MapView({ user, friends, locations, selectedUserId }) {
  const mapContainer = useRef(null);
  const mapRef = useRef(null);
  const markersRef = useRef({});
  const people = useMemo(() => [{ userId: user.id, displayName: `${user.displayName} (You)`, avatarUrl: user.avatarUrl }, ...friends], [user, friends]);

  useEffect(() => {
    if (!mapboxgl.accessToken || mapRef.current) return;
    mapRef.current = new mapboxgl.Map({
      container: mapContainer.current,
      style: 'mapbox://styles/mapbox/streets-v12',
      center: [-0.1276, 51.5072],
      zoom: 11
    });
    mapRef.current.addControl(new mapboxgl.NavigationControl());
  }, []);

  useEffect(() => {
    if (!mapRef.current) return;
    people.forEach((person) => {
      const loc = locations[person.userId];
      if (!loc) return;
      const popup = new mapboxgl.Popup({ offset: 24 }).setHTML(`
        <strong>${loc.displayName}</strong><br/>
        Updated: ${new Date(loc.recordedAt).toLocaleTimeString()}<br/>
        Speed: ${Math.round(loc.speedKph || 0)} km/h<br/>
        Battery: ${loc.battery ?? 'n/a'}%<br/>
        ${loc.approximate ? 'Approximate location' : 'Exact location'}
      `);

      if (!markersRef.current[person.userId]) {
        const el = document.createElement('div');
        el.className = 'avatar-marker';
        el.style.backgroundImage = `url(${person.avatarUrl})`;
        markersRef.current[person.userId] = new mapboxgl.Marker(el).setPopup(popup).addTo(mapRef.current);
      }
      markersRef.current[person.userId].setLngLat([loc.longitude, loc.latitude]).setPopup(popup);
    });
  }, [locations, people]);

  useEffect(() => {
    const loc = locations[selectedUserId];
    if (mapRef.current && loc) mapRef.current.flyTo({ center: [loc.longitude, loc.latitude], zoom: 14, essential: true });
  }, [selectedUserId, locations]);

  if (!mapboxgl.accessToken) {
    return (
      <div className="map-fallback">
        <h2>Mapbox token missing</h2>
        <p>Add <code>VITE_MAPBOX_TOKEN</code> in <code>frontend/.env</code>. Live location data appears below.</p>
        <div className="location-grid">
          {Object.values(locations).map((loc) => (
            <div className="location-card" key={loc.userId}>
              <strong>{loc.displayName}</strong>
              <span>{loc.latitude.toFixed(5)}, {loc.longitude.toFixed(5)}</span>
              <small>{new Date(loc.recordedAt).toLocaleString()}</small>
            </div>
          ))}
        </div>
      </div>
    );
  }

  return <div ref={mapContainer} className="map" />;
}
