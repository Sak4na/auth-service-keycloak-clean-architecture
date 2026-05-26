export interface LoginViewModel {
  email: string;
  password: string;
  rememberMe: boolean;
}

export const loginViewModel: LoginViewModel = {
  email: '',
  password: '',
  rememberMe: false,
};
