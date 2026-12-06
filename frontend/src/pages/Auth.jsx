import { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import api, { errMsg } from '../api/api.js';
import { useAuth } from '../context/AuthContext.jsx';

function AuthForm({ mode }) {
  const isReg = mode === 'register';
  const [f, setF] = useState({ name: '', email: '', password: '' });
  const [err, setErr] = useState('');
  const { login } = useAuth();
  const nav = useNavigate();
  const set = (k) => (e) => setF({ ...f, [k]: e.target.value });

  const submit = async (e) => {
    e.preventDefault();
    try {
      const { data } = await api.post(`/api/auth/${mode}`, f);
      login(data);
      nav('/');
    } catch (ex) { setErr(errMsg(ex)); }
  };

  return (
    <form className="card narrow" onSubmit={submit}>
      <h2>{isReg ? 'Create account' : 'Login'}</h2>
      {isReg && <input placeholder="Name" value={f.name} onChange={set('name')} required />}
      <input type="email" placeholder="Email" value={f.email} onChange={set('email')} required />
      <input type="password" placeholder="Password (min 6)" value={f.password} onChange={set('password')} required minLength={6} />
      {err && <p className="error">{err}</p>}
      <button className="btn">{isReg ? 'Register' : 'Login'}</button>
      <p className="muted">{isReg ? <Link to="/login">Have an account? Login</Link> : <Link to="/register">New here? Register</Link>}</p>
      {!isReg && <p className="muted small">Demo: user@showtime.com / user123 &nbsp;|&nbsp; admin@showtime.com / admin123</p>}
    </form>
  );
}
export const Login = () => <AuthForm mode="login" />;
export const Register = () => <AuthForm mode="register" />;
