import React, { createContext, useContext, useState, useEffect, useCallback } from 'react';
import { getTokenExpiry } from '../lib/utils';

interface User {
  id: string;
  username: string;
  name: string;
  role: 'ADMIN' | 'OPERATOR';
}

interface Org {
  id: string;
  name: string;
}

interface AuthContextType {
  token: string | null;
  user: User | null;
  org: Org | null;
  sessionExpiresAt: Date | null;
  login: (data: { token: string; user: User; org: Org }) => void;
  logout: (reason?: 'expired' | 'manual') => void;
  authFetch: (input: RequestInfo, init?: RequestInit) => Promise<Response>;
  isAuthenticated: boolean;
}

const AuthContext = createContext<AuthContextType | null>(null);

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [token, setToken] = useState<string | null>(localStorage.getItem('token'));
  const [user, setUser] = useState<User | null>(JSON.parse(localStorage.getItem('user') || 'null'));
  const [org, setOrg] = useState<Org | null>(JSON.parse(localStorage.getItem('org') || 'null'));
  const [sessionExpiresAt, setSessionExpiresAt] = useState<Date | null>(() => {
    const t = localStorage.getItem('token');
    return t ? getTokenExpiry(t) : null;
  });

  const login = (data: { token: string; user: User; org: Org }) => {
    setToken(data.token);
    setUser(data.user);
    setOrg(data.org);
    setSessionExpiresAt(getTokenExpiry(data.token));
    localStorage.setItem('token', data.token);
    localStorage.setItem('user', JSON.stringify(data.user));
    localStorage.setItem('org', JSON.stringify(data.org));
  };

  const logout = useCallback((reason?: 'expired' | 'manual') => {
    if (reason) sessionStorage.setItem('logoutReason', reason);
    setToken(null);
    setUser(null);
    setOrg(null);
    setSessionExpiresAt(null);
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    localStorage.removeItem('org');
  }, []);

  const authFetch = useCallback(
    async (input: RequestInfo, init?: RequestInit): Promise<Response> => {
      const headers = new Headers(init?.headers);
      if (token) headers.set('Authorization', `Bearer ${token}`);
      const res = await fetch(input, { ...init, headers });
      if (res.status === 401) {
        logout('expired');
        throw new Error('Session expired');
      }
      return res;
    },
    [token, logout]
  );

  return (
    <AuthContext.Provider value={{ token, user, org, sessionExpiresAt, login, logout, authFetch, isAuthenticated: !!token }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) throw new Error('useAuth must be used within AuthProvider');
  return context;
}
