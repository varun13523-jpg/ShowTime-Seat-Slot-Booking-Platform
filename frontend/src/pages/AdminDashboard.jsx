import { useEffect, useState } from 'react';
import api, { errMsg } from '../api/api.js';

export default function AdminDashboard() {
  const [stats, setStats] = useState(null);
  const [venues, setVenues] = useState([]);
  const [f, setF] = useState({ venueId: '', title: '', startTime: '', endTime: '', basePrice: '' });
  const [msg, setMsg] = useState('');
  const load = () => api.get('/api/admin/stats').then((r) => setStats(r.data));
  useEffect(() => {
    load();
    api.get('/api/admin/venues').then((r) => { setVenues(r.data); setF((x) => ({ ...x, venueId: r.data[0]?.id ?? '' })); });
  }, []);
  const set = (k) => (e) => setF({ ...f, [k]: e.target.value });

  const create = async (e) => {
    e.preventDefault();
    try {
      await api.post('/api/admin/shows', { ...f, venueId: Number(f.venueId), basePrice: Number(f.basePrice) });
      setMsg('Show created ✅'); load();
    } catch (ex) { setMsg(errMsg(ex)); }
  };

  return (
    <>
      <h2>Admin dashboard</h2>
      {stats && (
        <div className="grid">
          <div className="card"><p className="muted">Revenue</p><h2>₹{stats.revenue}</h2></div>
          <div className="card"><p className="muted">Confirmed bookings</p><h2>{stats.confirmedBookings}</h2></div>
          <div className="card"><p className="muted">Occupancy</p><h2>{stats.occupancyPercent}%</h2><p className="muted small">{stats.bookedSeats}/{stats.totalSeats} seats</p></div>
        </div>
      )}
      <form className="card narrow" onSubmit={create}>
        <h3>Create show</h3>
        <select value={f.venueId} onChange={set('venueId')} required>
          {venues.map((v) => <option key={v.id} value={v.id}>{v.name} ({v.city})</option>)}
        </select>
        <input placeholder="Title" value={f.title} onChange={set('title')} required />
        <input type="datetime-local" value={f.startTime} onChange={set('startTime')} required />
        <input type="datetime-local" value={f.endTime} onChange={set('endTime')} required />
        <input type="number" min="1" placeholder="Base price (₹)" value={f.basePrice} onChange={set('basePrice')} required />
        <button className="btn">Create show + generate seats</button>
        {msg && <p>{msg}</p>}
      </form>
    </>
  );
}
