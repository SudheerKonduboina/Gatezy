import { api } from './api';
import { ApiResponse, AuthResponse, University } from '@/types';
import { useAuthStore } from '@/store/authStore';

export interface RegisterData {
  name: string;
  email: string;
  phone: string;
  passwordHash: string; // Map to password expected by backend
  collegeId: string;
  universityId: string;
}

export interface LoginData {
  email: string;
  passwordHash: string; // Map to password expected by backend
  deviceId?: string;
}

export const authService = {
  async register(data: RegisterData): Promise<AuthResponse> {
    // Map passwordHash key from frontend to password key expected by backend
    const payload = {
      name: data.name,
      email: data.email,
      phone: data.phone,
      password: data.passwordHash,
      collegeId: data.collegeId,
      universityId: data.universityId,
    };

    const response = await api.post<ApiResponse<AuthResponse>>('/auth/register', payload);
    const authData = response.data.data;
    
    // Update store state
    useAuthStore.getState().setAuth(authData.user, authData.accessToken, authData.refreshToken);
    return authData;
  },

  async login(data: LoginData): Promise<AuthResponse> {
    // Map passwordHash key from frontend to password key expected by backend
    const payload = {
      email: data.email,
      password: data.passwordHash,
      deviceId: data.deviceId || 'web',
    };

    const response = await api.post<ApiResponse<AuthResponse>>('/auth/login', payload);
    const authData = response.data.data;

    // Update store state
    useAuthStore.getState().setAuth(authData.user, authData.accessToken, authData.refreshToken);
    return authData;
  },

  async logout(): Promise<void> {
    const { refreshToken, clearAuth } = useAuthStore.getState();
    try {
      if (refreshToken) {
        await api.post<ApiResponse<void>>('/auth/logout', { refreshToken });
      }
    } finally {
      clearAuth();
    }
  },

  async getUniversities(): Promise<University[]> {
    const response = await api.get<ApiResponse<University[]>>('/universities');
    return response.data.data;
  },
};
