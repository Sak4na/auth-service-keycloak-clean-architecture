export function getAuthToken() {
  if (typeof window === 'undefined') return null;
  return window.localStorage.getItem('auth_token');
}

export function setAuthToken(token: string) {
  if (typeof window === 'undefined') return;
  window.localStorage.setItem('auth_token', token);
}
