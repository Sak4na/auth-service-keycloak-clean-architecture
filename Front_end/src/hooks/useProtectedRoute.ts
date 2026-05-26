import { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import { useAuthStore } from '../stores/auth.store';

/**
 * Hook to protect routes that require authentication
 * Redirects to login if user is not authenticated
 * 
 * @param redirectTo - Where to redirect if not authenticated (default: '/login')
 * @returns {isLoading, isAuthenticated, user} - Loading state, auth status, and user info
 * 
 * @example
 * export default function ProtectedPage() {
 *   const { isLoading, isAuthenticated } = useProtectedRoute();
 *   
 *   if (isLoading) return <LoadingSpinner />;
 *   if (!isAuthenticated) return null; // Will be redirected
 *   
 *   return <YourContent />;
 * }
 */
export function useProtectedRoute(redirectTo: string = '/login') {
  const router = useRouter();
  const authStore = useAuthStore();
  const [isLoading, setIsLoading] = useState(true);
  const isAuthenticated = authStore.isAuthenticated && !!authStore.accessToken;

  useEffect(() => {
    if (!isAuthenticated) {
      // Not authenticated, redirect to login
      const timer = setTimeout(() => {
        router.push(redirectTo);
      }, 500);
      return () => clearTimeout(timer);
    }

    // Authenticated, stop loading
    setIsLoading(false);
  }, [isAuthenticated, router, redirectTo]);

  return {
    isLoading,
    isAuthenticated,
    user: authStore.user,
  };
}
