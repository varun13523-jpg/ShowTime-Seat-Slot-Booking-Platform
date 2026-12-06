import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api, { errMsg, fmt } from '../api/api.js';

export default function MyBookings() {
  const [list, setList] = useState([]);
  const [err, setErr] = useState('');
  const load = () => api.get('/api/bookings/my').then((r) => setList(r.data));
  useEffect(() => { load(); }, []);

  const cancel = async (id) => {
    if (!confirm('Cancel this booking?')) return;
    try { await api.post(`/api/bookings/${id}/cancel`); load(); } catch (e) { setErr(errMsg(e)); }
  };

  return (
    <>
      <h2>My bookings</h2>
      {err && <p className="error">{err}</p>}
      {list.length === 0 && <p className="muted">No bookings yet.</p>}
      {list.map((b) => (
        <div className="card" key={b.id}>
          <div className="row">
            <h3 className="grow">{b.showTitle}</h3>
            <span className={`badge ${b.status.toLowerCase()}`}>{b.status}</span>
          </div>
          <p>Seats: {b.seats.join(', ')} &nbsp;•&nbsp; ₹{b.totalAmount} &nbsp;•&nbsp; {fmt(b.createdAt)}</p>
          {b.status === 'HELD' && <Link className="btn small" to={`/checkout/${b.id}`}>Pay now</Link>}
          {(b.status === 'CONFIRMED' || b.status === 'HELD') && <button className="btn small danger" onClick={() => cancel(b.id)}>Cancel</button>}
        </div>
      ))}
    </>
  );
}
