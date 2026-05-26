import { useAuthStore } from '../stores/auth.store';

/**
 * Custom hook to use auth store
 * Provides easier access to auth state and methods
 */
export function useAuth() {
  const authStore = useAuthStore();

  return {
    // State
    user: authStore.user,
    accessToken: authStore.accessToken,
    isAuthenticated: authStore.isAuthenticated,
    isLoading: authStore.isLoading,
    error: authStore.error,

    // Methods
    setAccessToken: authStore.setAccessToken,
    setUser: authStore.setUser,
    setLoading: authStore.setLoading,
    setError: authStore.setError,
    logout: authStore.logout,

    // Helpers
    displayName: authStore.user?.name || authStore.user?.preferred_username || authStore.user?.email || 'User',
    initials: (
      authStore.user?.name ||
      authStore.user?.preferred_username ||
      authStore.user?.email ||
      'User'
    )
      .split(' ')
      .map((n: string) => n[0])
      .join('')
      .toUpperCase()
      .slice(0, 2),
  };
}
