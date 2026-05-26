import type { LoginPayload, LoginResponse } from '../types/auth';
import { loginUser } from '../repositories/auth.repository';
import type { AxiosResponseWrapper } from '../adapters/axios.adapter';

export interface LoginUseCaseResult {
  success: boolean;
  accessToken?: string;
  refreshToken?: string;
  idToken?: string;
  message?: string;
  error?: string;
}

/**
 * Login use case that handles authentication flow
 * Calls the API and stores tokens in cookies
 * Access token should be stored in memory (authStore) by the caller
 */
export async function loginUseCase(
  payload: LoginPayload
): Promise<LoginUseCaseResult> {
  try {
    const response: AxiosResponseWrapper<LoginResponse> = await loginUser(payload);

    if (response.status === 200 && response.data?.data) {
      const { accessToken, refreshToken, idToken } = response.data.data;
      return {
        success: true,
        accessToken,
        refreshToken,
        idToken,
        message: response.data.message,
      };
    }

    return {
      success: false,
      error: response.data?.message || 'Login failed',
    };
  } catch (error) {
    const errorMessage = error instanceof Error ? error.message : 'Login failed';
    return {
      success: false,
      error: errorMessage,
    };
  }
}
