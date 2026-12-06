import { useEffect, useRef, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import api, { errMsg } from '../api/api.js';

export default function Checkout() {
  const { id } = useParams();
  const nav = useNavigate();
  const [b, setB] = useState(null);
  const [left, setLeft] = useState(0);
  const [busy, setBusy] = useState(false);
  const [err, setErr] = useState('');
  const key = useRef(crypto.randomUUID()); // one idempotency key per checkout screen

  useEffect(() => {
    api.get('/api/bookings/my').then((r) => {
      const x = r.data.find((v) => v.id === Number(id));
      setB(x); setLeft(x?.secondsLeft ?? 0);
    });
  }, [id]);
  useEffect(() => { const t = setInterval(() => setLeft((l) => Math.max(0, l - 1)), 1000); return () => clearInterval(t); }, []);

  const pay = async (success) => {
    if (busy) return;               // blocks double-click on the client
    setBusy(true);
    try {
      await api.post(`/api/bookings/${id}/pay`, { success }, { headers: { 'Idempotency-Key': key.current } });
      nav('/my');
    } catch (e) { setErr(errMsg(e)); setBusy(false); }
  };

  if (!b) return <p>Loading…</p>;
  const mm = String(Math.floor(left / 60)).padStart(2, '0');
  const ss = String(left % 60).padStart(2, '0');
  return (
    <div className="card narrow">
      <h2>Checkout</h2>
      <p><b>{b.showTitle}</b></p>
      <p>Seats: {b.seats.join(', ')}</p>
      <p>Total: <b>₹{b.totalAmount}</b></p>
      <p className={left < 60 ? 'error' : ''}>Hold expires in {mm}:{ss}</p>
      {err && <p className="error">{err}</p>}
      <button className="btn" disabled={busy || left === 0 || b.status !== 'HELD'} onClick={() => pay(true)}>Pay ₹{b.totalAmount} (mock)</button>
      <button className="btn danger" disabled={busy || left === 0 || b.status !== 'HELD'} onClick={() => pay(false)}>Simulate failed payment</button>
    </div>
  );
}
