import type { AxiosResponseWrapper } from '../adapters/axios.adapter';
import { CookiesAdapterImpl, CookiesKey } from '../adapters/cookies.adapter';
import { loginApi, registerApi, logoutApi, type LogoutPayload } from '../services/auth.api';
import type { AuthResponse, LoginPayload, LoginResponse, RegisterPayload } from '../types/auth';

export async function loginUser(
  payload: LoginPayload
): Promise<AxiosResponseWrapper<LoginResponse>> {
  const response = await loginApi(payload);

  // Store tokens in cookies
  if (response.data?.data) {
    const cookiesAdapter = new CookiesAdapterImpl();
    const { accessToken, refreshToken, idToken, expiresIn } = response.data.data;

    // Store refresh token in secure cookie (httpOnly recommended at server level)
    // For next.js, we store it with secure flag
    if (refreshToken) {
      cookiesAdapter.set(CookiesKey.RefreshToken, refreshToken, {
        maxAge: 7 * 24 * 60 * 60, // 7 days
        path: '/',
        secure: true,
        sameSite: 'Lax',
      });
    }

    // Store ID token in cookie
    if (idToken) {
      cookiesAdapter.set(CookiesKey.IdToken, idToken, {
        maxAge: expiresIn || 300, // default 5 minutes
        path: '/',
        secure: true,
        sameSite: 'Lax',
      });
    }

    // Note: AccessToken should NOT be stored in cookies for XSS protection
    // It's stored in memory via authStore instead
    // See axios.adapter.ts for how it's used in request headers
  }

  return response;
}

export async function registerUser(
  payload: RegisterPayload
): Promise<AxiosResponseWrapper<AuthResponse>> {
  return registerApi(payload);
}

export async function logoutUser(payload: LogoutPayload, accessToken: string | null) {
  const cookiesAdapter = new CookiesAdapterImpl();

  // Clear tokens from cookies
  cookiesAdapter.delete(CookiesKey.RefreshToken);
  cookiesAdapter.delete(CookiesKey.IdToken);

  // Call logout API
  return logoutApi(payload, accessToken);
}
