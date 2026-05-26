import { axiosPost, type AxiosResponseWrapper } from '../adapters/axios.adapter';
import type { AuthResponse, LoginPayload, LoginResponse, RegisterPayload } from '../types/auth';

export interface LogoutPayload {
  refreshToken: string | null;
}

export interface LogoutResponse {
  message: string;
}

export async function loginApi(payload: LoginPayload): Promise<AxiosResponseWrapper<LoginResponse>> {
  return axiosPost<LoginPayload, LoginResponse>('/api/auth/login', payload);
}

export async function registerApi(payload: RegisterPayload): Promise<AxiosResponseWrapper<AuthResponse>> {
  return axiosPost<RegisterPayload, AuthResponse>('/api/auth/register', payload);
}

export async function logoutApi(
  payload: LogoutPayload,
  accessToken: string | null,
): Promise<AxiosResponseWrapper<LogoutResponse>> {
  return axiosPost<LogoutPayload, LogoutResponse>('/api/auth/logout', payload, {
    headers: accessToken ? { Authorization: `Bearer ${accessToken}` } : undefined,
  });
}
