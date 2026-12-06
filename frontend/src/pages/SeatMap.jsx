import { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import api, { errMsg } from '../api/api.js';
import SeatGrid from '../components/SeatGrid.jsx';

export default function SeatMap() {
  const { id } = useParams();
  const nav = useNavigate();
  const [seats, setSeats] = useState([]);
  const [sel, setSel] = useState([]);
  const [err, setErr] = useState('');

  const load = () => api.get(`/api/shows/${id}/seats`).then((r) => setSeats(r.data));
  useEffect(() => { load(); const t = setInterval(load, 5000); return () => clearInterval(t); }, [id]);

  const toggle = (s) => setSel((x) => (x.includes(s.id) ? x.filter((i) => i !== s.id) : [...x, s.id]));

  const hold = async () => {
    try {
      const { data } = await api.post('/api/bookings/hold', { showId: Number(id), showSeatIds: sel });
      nav(`/checkout/${data.id}`);
    } catch (e) { setErr(errMsg(e)); setSel([]); load(); }
  };

  return (
    <>
      <h2>Pick your seats</h2>
      <SeatGrid seats={seats} selected={sel} onToggle={toggle} />
      {err && <p className="error">{err}</p>}
      <div className="row center">
        <button className="btn" disabled={!sel.length} onClick={hold}>Hold {sel.length || ''} seat(s) for 10 min</button>
      </div>
    </>
  );
}
