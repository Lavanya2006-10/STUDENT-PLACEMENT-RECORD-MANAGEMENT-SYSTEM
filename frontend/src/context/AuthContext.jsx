import React, { createContext, useContext, useEffect, useState } from 'react';
import api from '../services/api';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    try {
      const saved = localStorage.getItem('placement_user');
      return saved ? JSON.parse(saved) : null;
    } catch {
      return null;
    }
  });
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const token = localStorage.getItem('placement_token');
    if (!token) {
      setLoading(false);
      return;
    }
    api
      .get('/auth/me')
      .then((res) => {
        setUser(res.data);
        localStorage.setItem('placement_user', JSON.stringify(res.data));
      })
      .catch(() => {
        localStorage.removeItem('placement_token');
        localStorage.removeItem('placement_user');
        setUser(null);
      })
      .finally(() => setLoading(false));
  }, []);

  const login = async (identifier, password) => {
    const res = await api.post('/auth/login', { identifier, password });
    localStorage.setItem('placement_token', res.data.token);
    localStorage.setItem('placement_user', JSON.stringify(res.data));
    setUser(res.data);
    return res.data;
  };

  const registerStudent = async (payload) => {
    const res = await api.post('/auth/register', payload);
    localStorage.setItem('placement_token', res.data.token);
    localStorage.setItem('placement_user', JSON.stringify(res.data));
    setUser(res.data);
    return res.data;
  };

  const logout = async () => {
    try {
      await api.post('/auth/logout');
    } catch {
      // Ignore network errors on logout
    }
    localStorage.removeItem('placement_token');
    localStorage.removeItem('placement_user');
    setUser(null);
  };

  const value = {
    user,
    loading,
    login,
    registerStudent,
    logout,
    isAuthenticated: Boolean(user),
    isAdmin: user?.role === 'ADMIN',
    isOfficer: user?.role === 'PLACEMENT_OFFICER',
    isStaff: user?.role === 'ADMIN' || user?.role === 'PLACEMENT_OFFICER',
    isStudent: user?.role === 'STUDENT',
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export const useAuth = () => useContext(AuthContext);
