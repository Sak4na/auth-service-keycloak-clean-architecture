'use client';

import { createContext, useContext, useState, useCallback, ReactNode } from 'react';
import type { User } from '../types/auth';

export interface AuthState {
  user: User | null;
  accessToken: string | null;
  isAuthenticated: boolean;
  isLoading: boolean;
  error: string | null;
}

export interface AuthContextType extends AuthState {
  setAccessToken: (token: string | null) => void;
  setUser: (user: User | null) => void;
  setLoading: (isLoading: boolean) => void;
  setError: (error: string | null) => void;
  logout: () => void;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

const initialState: AuthState = {
  user: null,
  accessToken: null,
  isAuthenticated: false,
  isLoading: false,
  error: null,
};

export function AuthProvider({ children }: { children: ReactNode }) {
  const [authState, setAuthState] = useState<AuthState>(initialState);

  const setAccessToken = useCallback((token: string | null) => {
    setAuthState((prev) => ({
      ...prev,
      accessToken: token,
      isAuthenticated: !!token,
    }));
  }, []);

  const setUser = useCallback((user: User | null) => {
    setAuthState((prev) => ({
      ...prev,
      user,
    }));
  }, []);

  const setLoading = useCallback((isLoading: boolean) => {
    setAuthState((prev) => ({
      ...prev,
      isLoading,
    }));
  }, []);

  const setError = useCallback((error: string | null) => {
    setAuthState((prev) => ({
      ...prev,
      error,
    }));
  }, []);

  const logout = useCallback(() => {
    setAuthState(initialState);
  }, []);

  const value: AuthContextType = {
    ...authState,
    setAccessToken,
    setUser,
    setLoading,
    setError,
    logout,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth(): AuthContextType {
  const context = useContext(AuthContext);
  if (context === undefined) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
}
