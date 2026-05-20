export type Role = 'STUDENT' | 'VENDOR' | 'DELIVERY_PARTNER' | 'ADMIN';

export interface User {
  id: string;
  name: string;
  email: string;
  phone: string;
  role: Role;
  collegeId: string;
  isVerified: boolean;
  isActive: boolean;
  universityId: string;
  createdAt: string;
}

export interface University {
  id: string;
  name: string;
  code: string;
  domain: string;
  city: string;
  state: string;
  isActive: boolean;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
  user: User;
}

export interface TokenResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
}

export interface ApiResponse<T> {
  success: boolean;
  data: T;
  message: string;
  timestamp: string;
}

export interface ApiError {
  success: boolean;
  errorCode: string;
  message: string;
  path: string;
  correlationId: string;
  timestamp: string;
  fieldErrors?: Array<{
    field: string;
    rejectedValue: any;
    message: string;
  }>;
}
