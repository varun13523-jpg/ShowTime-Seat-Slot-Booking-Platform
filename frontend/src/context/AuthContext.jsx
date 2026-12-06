import { createContext, useContext, useState } from 'react';

const Ctx = createContext(null);
export const useAuth = () => useContext(Ctx);

export function AuthProvider({ children }) {
  // NOTE: localStorage is simple but readable by XSS. httpOnly cookies are the safer production choice.
  const [user, setUser] = useState(() => {
    const raw = localStorage.getItem('user');
    return raw ? JSON.parse(raw) : null;
  });
  const login = (res) => {
    localStorage.setItem('token', res.token);
    localStorage.setItem('user', JSON.stringify({ name: res.name, role: res.role }));
    setUser({ name: res.name, role: res.role });
  };
  const logout = () => { localStorage.clear(); setUser(null); };
  return <Ctx.Provider value={{ user, login, logout }}>{children}</Ctx.Provider>;
}
