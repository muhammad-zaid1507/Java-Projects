import { createContext, useContext, useMemo, useState } from 'react';
import client from '../api/client.js';

const AuthContext = createContext(null);

/**
 * Holds the logged-in user + token, persisted in localStorage so a refresh keeps
 * the session. Exposes login/register/logout used across the app.
 */
export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const raw = localStorage.getItem('travelpro_user');
    return raw ? JSON.parse(raw) : null;
  });

  function persist(auth) {
    localStorage.setItem('travelpro_token', auth.token);
    localStorage.setItem('travelpro_user', JSON.stringify(auth));
    setUser(auth);
  }

  async function login(email, password) {
    const { data } = await client.post('/auth/login', { email, password });
    persist(data);
    return data;
  }

  async function register(payload) {
    const { data } = await client.post('/auth/register', payload);
    persist(data);
    return data;
  }

  function logout() {
    localStorage.removeItem('travelpro_token');
    localStorage.removeItem('travelpro_user');
    setUser(null);
  }

  const value = useMemo(() => ({ user, login, register, logout }), [user]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  return useContext(AuthContext);
}
