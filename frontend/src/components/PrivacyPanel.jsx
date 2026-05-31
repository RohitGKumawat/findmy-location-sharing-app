import { useEffect, useState } from 'react';
import { EyeOff, Shield } from 'lucide-react';
import { findmyApi } from '../api/findmyApi.js';

export default function PrivacyPanel() {
  const [privacyMode, setPrivacyMode] = useState('EXACT');
  const [invisibleMode, setInvisibleMode] = useState(false);
  const [saved, setSaved] = useState(false);

  useEffect(() => {
    findmyApi.getPrivacy().then((p) => {
      setPrivacyMode(p.privacyMode);
      setInvisibleMode(p.invisibleMode);
    }).catch(console.error);
  }, []);

  async function save() {
    await findmyApi.updatePrivacy({ privacyMode, invisibleMode });
    setSaved(true);
    setTimeout(() => setSaved(false), 1500);
  }

  return (
    <section className="panel">
      <h3>Privacy</h3>
      <label>Precision
        <select value={privacyMode} onChange={(e) => setPrivacyMode(e.target.value)}>
          <option value="EXACT">Exact</option>
          <option value="APPROXIMATE">Approximate</option>
        </select>
      </label>
      <label className="check-row">
        <input type="checkbox" checked={invisibleMode} onChange={(e) => setInvisibleMode(e.target.checked)} />
        <EyeOff size={15} /> Invisible mode
      </label>
      <button className="secondary-btn" onClick={save}><Shield size={16} /> Save privacy</button>
      {saved && <small className="success-text">Saved</small>}
    </section>
  );
}
