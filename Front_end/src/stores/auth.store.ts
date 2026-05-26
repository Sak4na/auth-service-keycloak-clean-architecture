import { useState } from 'react';
import type { User } from '../types/auth';

export interface AuthState {
  user: User | null;
  accessToken: string | null;
  isAuthenticated: boolean;
  isLoading: boolean;
  error: string | null;
}

const initialState: AuthState = {
  user: null,
  accessToken: null,
  isAuthenticated: false,
  isLoading: false,
  error: null,
};

export function useAuthStore() {
  const [authState, setAuthState] = useState<AuthState>(() => {
    if (typeof window === 'undefined') return initialState;
    const savedToken = sessionStorage.getItem('access_token');
    const savedUser = sessionStorage.getItem('user');
    return {
      ...initialState,
      accessToken: savedToken || null,
      isAuthenticated: !!savedToken,
      user: savedUser ? (JSON.parse(savedUser) as User) : null,
    };
  });

  const setAccessToken = (token: string | null) => {
    setAuthState((prev) => ({
      ...prev,
      accessToken: token,
      isAuthenticated: !!token,
    }));
    if (typeof window !== 'undefined') {
      if (token) sessionStorage.setItem('access_token', token);
      else sessionStorage.removeItem('access_token');
    }
  };

  const setUser = (user: User | null) => {
    setAuthState((prev) => ({
      ...prev,
      user,
    }));
    if (typeof window !== 'undefined') {
      if (user) sessionStorage.setItem('user', JSON.stringify(user));
      else sessionStorage.removeItem('user');
    }
  };

  const setLoading = (isLoading: boolean) => {
    setAuthState((prev) => ({
      ...prev,
      isLoading,
    }));
  };

  const setError = (error: string | null) => {
    setAuthState((prev) => ({
      ...prev,
      error,
    }));
  };

  const logout = () => {
    setAuthState(initialState);
    if (typeof window !== 'undefined') {
      sessionStorage.removeItem('access_token');
      sessionStorage.removeItem('user');
    }
  };

  return {
    ...authState,
    setAccessToken,
    setUser,
    setLoading,
    setError,
    logout,
  };
}
