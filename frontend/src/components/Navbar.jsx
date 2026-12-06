import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';

export default function Navbar() {
  const { user, logout } = useAuth();
  const nav = useNavigate();
  return (
    <nav className="nav">
      <Link to="/" className="brand">🎬 ShowTime</Link>
      <div className="grow" />
      {user ? (
        <>
          <Link to="/my">My bookings</Link>
          {user.role === 'ADMIN' && <Link to="/admin">Admin</Link>}
          <span className="muted">Hi, {user.name}</span>
          <button className="btn small" onClick={() => { logout(); nav('/login'); }}>Logout</button>
        </>
      ) : (
        <>
          <Link to="/login">Login</Link>
          <Link to="/register">Register</Link>
        </>
      )}
    </nav>
  );
}
