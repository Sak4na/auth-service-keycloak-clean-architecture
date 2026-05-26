import type { RegisterPayload } from '../types/auth';

export type RegisterViewModel = RegisterPayload;

export const initialRegisterViewModel: RegisterViewModel = {
  username: '',
  email: '',
  password: '',
  firstName: '',
  lastName: '',
};
