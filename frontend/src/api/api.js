import axios from 'axios';

const api = axios.create({ baseURL: import.meta.env.VITE_API_URL || '' });

// attach JWT to every request
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

// auto-logout on 401 (expired/invalid token)
api.interceptors.response.use(
  (r) => r,
  (e) => {
    if (e.response?.status === 401 && localStorage.getItem('token') && !e.config.url.includes('/auth/')) {
      localStorage.clear();
      window.location.href = '/login';
    }
    return Promise.reject(e);
  }
);

export const errMsg = (e) => e.response?.data?.error || 'Something went wrong';
export const fmt = (s) => new Date(s).toLocaleString([], { dateStyle: 'medium', timeStyle: 'short' });
export default api;
