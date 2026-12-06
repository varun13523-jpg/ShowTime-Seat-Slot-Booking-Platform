export default function SeatGrid({ seats, selected, onToggle }) {
  const rows = seats.reduce((m, s) => { (m[s.row] ||= []).push(s); return m; }, {});
  return (
    <div className="seatmap">
      <div className="screen">SCREEN</div>
      {Object.entries(rows).map(([row, list]) => (
        <div className="seatrow" key={row}>
          <span className="rowlabel">{row}</span>
          {list.map((s) => {
            const cls = selected.includes(s.id) ? 'selected' : s.status.toLowerCase();
            return (
              <button key={s.id} className={`seat ${cls}`} disabled={s.status !== 'AVAILABLE'}
                      title={`${s.row}${s.number} (${s.category})`} onClick={() => onToggle(s)}>
                {s.number}
              </button>
            );
          })}
        </div>
      ))}
      <div className="legend">
        <span><i className="seat available" /> Free</span>
        <span><i className="seat held" /> Held</span>
        <span><i className="seat booked" /> Booked</span>
        <span><i className="seat selected" /> Yours</span>
      </div>
    </div>
  );
}
