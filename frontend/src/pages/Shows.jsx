import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api, { fmt } from '../api/api.js';

export default function Shows() {
  const [f, setF] = useState({ city: '', title: '', date: '' });
  const [page, setPage] = useState(0);
  const [data, setData] = useState({ content: [], totalPages: 0 });

  useEffect(() => {
    const params = { page, size: 6 };
    Object.entries(f).forEach(([k, v]) => v && (params[k] = v));
    api.get('/api/shows', { params }).then((r) => setData(r.data));
  }, [f, page]);

  const set = (k) => (e) => { setPage(0); setF({ ...f, [k]: e.target.value }); };

  return (
    <>
      <h2>Browse shows</h2>
      <div className="row">
        <input placeholder="City" value={f.city} onChange={set('city')} />
        <input placeholder="Title" value={f.title} onChange={set('title')} />
        <input type="date" value={f.date} onChange={set('date')} />
      </div>
      <div className="grid">
        {data.content.map((s) => (
          <div className="card" key={s.id}>
            <h3>{s.title}</h3>
            <p className="muted">{s.venue}, {s.city}</p>
            <p>{fmt(s.startTime)}</p>
            <p><b>₹{s.basePrice}</b> / seat</p>
            <Link className="btn" to={`/shows/${s.id}`}>Book seats</Link>
          </div>
        ))}
        {data.content.length === 0 && <p className="muted">No shows found.</p>}
      </div>
      <div className="row center">
        <button className="btn small" disabled={page === 0} onClick={() => setPage(page - 1)}>Prev</button>
        <span>Page {page + 1} / {Math.max(data.totalPages, 1)}</span>
        <button className="btn small" disabled={page + 1 >= data.totalPages} onClick={() => setPage(page + 1)}>Next</button>
      </div>
    </>
  );
}
