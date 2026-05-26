import type { AxiosResponseWrapper } from '../adapters/axios.adapter';
import { logoutUser } from '../repositories/auth.repository';

export interface LogoutUseCaseResult {
  success: boolean;
  message?: string;
  error?: string;
}

/**
 * Logout use case that handles authentication logout flow
 * Clears tokens from cookies and calls the logout API
 */
export async function logoutUseCase(
  refreshToken: string | null,
  accessToken: string | null,
): Promise<LogoutUseCaseResult> {
  try {
    const response: AxiosResponseWrapper = await logoutUser({ refreshToken }, accessToken);

    if (response.status === 200) {
      return {
        success: true,
        message: response.data?.message || 'Logged out successfully',
      };
    }

    return {
      success: false,
      error: response.data?.message || 'Logout failed',
    };
  } catch (error) {
    const errorMessage = error instanceof Error ? error.message : 'Logout failed';
    return {
      success: false,
      error: errorMessage,
    };
  }
}
