import type { AxiosResponseWrapper } from '../adapters/axios.adapter';
import { registerUser } from '../repositories/auth.repository';
import type { AuthResponse, RegisterPayload } from '../types/auth';

export async function registerUseCase(
  payload: RegisterPayload,
): Promise<AxiosResponseWrapper<AuthResponse>> {
  return registerUser(payload);
}
