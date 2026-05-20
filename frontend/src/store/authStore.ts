import { create } from 'zustand';
import { User } from '@/types';

interface AuthState {
  user: User | null;
  accessToken: string | null;
  refreshToken: string | null;
  isAuthenticated: boolean;
  setAuth: (user: User, accessToken: string, refreshToken: string) => void;
  updateTokens: (accessToken: string, refreshToken: string) => void;
  clearAuth: () => void;
}

export const useAuthStore = create<AuthState>((set) => {
  // Load initial state from localStorage
  const savedUser = localStorage.getItem('gatezy_user');
  const savedAccessToken = localStorage.getItem('gatezy_access_token');
  const savedRefreshToken = localStorage.getItem('gatezy_refresh_token');

  return {
    user: savedUser ? JSON.parse(savedUser) : null,
    accessToken: savedAccessToken || null,
    refreshToken: savedRefreshToken || null,
    isAuthenticated: !!(savedAccessToken && savedRefreshToken && savedUser),

    setAuth: (user, accessToken, refreshToken) => {
      localStorage.setItem('gatezy_user', JSON.stringify(user));
      localStorage.setItem('gatezy_access_token', accessToken);
      localStorage.setItem('gatezy_refresh_token', refreshToken);
      set({ user, accessToken, refreshToken, isAuthenticated: true });
    },

    updateTokens: (accessToken, refreshToken) => {
      localStorage.setItem('gatezy_access_token', accessToken);
      localStorage.setItem('gatezy_refresh_token', refreshToken);
      set({ accessToken, refreshToken, isAuthenticated: true });
    },

    clearAuth: () => {
      localStorage.removeItem('gatezy_user');
      localStorage.removeItem('gatezy_access_token');
      localStorage.removeItem('gatezy_refresh_token');
      set({ user: null, accessToken: null, refreshToken: null, isAuthenticated: false });
    },
  };
});
