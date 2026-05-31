import { createContext, useContext, useEffect, useMemo, useState } from 'react';
import { authApi } from '../api/authApi.js';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [bootstrapping, setBootstrapping] = useState(true);

  useEffect(() => {
    const token = localStorage.getItem('findmy_access_token');
    if (!token) {
      setBootstrapping(false);
      return;
    }
    authApi.me()
      .then(setUser)
      .catch(() => {
        localStorage.removeItem('findmy_access_token');
        localStorage.removeItem('findmy_refresh_token');
      })
      .finally(() => setBootstrapping(false));
  }, []);

  async function login(email, password) {
    const data = await authApi.login({ email, password });
    save(data);
  }

  async function signup(email, displayName, password) {
    const data = await authApi.signup({ email, displayName, password });
    save(data);
  }

  async function logout() {
    const refreshToken = localStorage.getItem('findmy_refresh_token');
    if (refreshToken) await authApi.logout(refreshToken).catch(() => null);
    localStorage.removeItem('findmy_access_token');
    localStorage.removeItem('findmy_refresh_token');
    setUser(null);
  }

  function save(data) {
    localStorage.setItem('findmy_access_token', data.accessToken);
    localStorage.setItem('findmy_refresh_token', data.refreshToken);
    setUser(data.user);
  }

  const value = useMemo(() => ({ user, setUser, bootstrapping, login, signup, logout }), [user, bootstrapping]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider');
  return ctx;
}
