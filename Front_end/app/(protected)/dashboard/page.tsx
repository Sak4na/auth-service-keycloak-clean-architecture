'use client';

import { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import Link from 'next/link';
import { Box, CircularProgress, Button } from '@mui/material';
import { useAuthStore } from '../../../src/stores/auth.store';
import { logoutUseCase } from '../../../src/usecases/logout.usecase';
import { CookiesAdapterImpl, CookiesKey } from '../../../src/adapters/cookies.adapter';

const Dashboard = () => {
  const router = useRouter();
  const authStore = useAuthStore();
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    // Check if user is authenticated
    if (!authStore.isAuthenticated || !authStore.accessToken) {
      // Not authenticated, redirect to login
      const timer = setTimeout(() => {
        router.push('/login');
      }, 500);
      return () => clearTimeout(timer);
    }

    // Authenticated, stop loading
    setIsLoading(false);
  }, [authStore.isAuthenticated, authStore.accessToken, router]);

  const handleLogout = async () => {
    const cookiesAdapter = new CookiesAdapterImpl();
    const refreshToken = cookiesAdapter.get(CookiesKey.RefreshToken);
    const result = await logoutUseCase(refreshToken, authStore.accessToken);
    if (result.success) {
      authStore.logout();
      router.push('/login');
    } else {
      console.error('Logout error:', result.error);
      // Still clear local auth state and redirect
      authStore.logout();
      router.push('/login');
    }
  };

  // Show loading state while checking authentication
  if (isLoading) {
    return (
      <main className="min-h-screen flex items-center justify-center bg-slate-50">
        <Box sx={{ display: 'flex', flexDirection: 'column', alignItems: 'center', gap: 2 }}>
          <CircularProgress />
          <p className="text-slate-600">Loading...</p>
        </Box>
      </main>
    );
  }

  const user = authStore.user;

  const displayName = user?.name || user?.preferred_username || user?.email || 'User';
  const initials = displayName
    .split(' ')
    .map((n) => n[0])
    .join('')
    .toUpperCase()
    .slice(0, 2);

  return (
    <main className="min-h-screen bg-slate-50 p-10">
      <section className="mx-auto max-w-4xl rounded-3xl bg-white p-10 shadow-sm">
        {/* User Avatar */}
        <div className="mb-8 flex items-center gap-4">
          <div className="flex h-16 w-16 items-center justify-center rounded-full bg-indigo-600 text-xl font-bold text-white">
            {initials}
          </div>
          <div>
            <h2 className="text-2xl font-bold text-slate-900">{displayName}</h2>
            {user?.email && <p className="text-sm text-slate-600">{user.email}</p>}
          </div>
        </div>

        <h1 className="text-4xl font-semibold text-slate-900">Protected Dashboard</h1>
        <p className="mt-4 text-slate-600">
          Welcome! This page is part of the protected app route group. You have been successfully authenticated.
        </p>

        {/* User Info Section */}
        {user && (
          <div className="mt-8 rounded-lg bg-slate-50 p-6">
            <h3 className="mb-4 text-lg font-semibold text-slate-900">Account Information</h3>
            <div className="space-y-3">
              {user.name && (
                <div className="flex justify-between border-b border-slate-200 pb-2">
                  <span className="text-slate-600">Full Name:</span>
                  <span className="font-medium text-slate-900">{user.name}</span>
                </div>
              )}
              {user.email && (
                <div className="flex justify-between border-b border-slate-200 pb-2">
                  <span className="text-slate-600">Email:</span>
                  <span className="font-medium text-slate-900">{user.email}</span>
                </div>
              )}
              {user.preferred_username && (
                <div className="flex justify-between border-b border-slate-200 pb-2">
                  <span className="text-slate-600">Username:</span>
                  <span className="font-medium text-slate-900">{user.preferred_username}</span>
                </div>
              )}
              {user.email_verified !== undefined && (
                <div className="flex justify-between border-b border-slate-200 pb-2">
                  <span className="text-slate-600">Email Verified:</span>
                  <span className={`font-medium ${user.email_verified ? 'text-green-600' : 'text-red-600'}`}>
                    {user.email_verified ? '✓ Yes' : '✗ No'}
                  </span>
                </div>
              )}
            </div>
          </div>
        )}

        <div className="mt-8 flex gap-4">
          <Button
            variant="contained"
            color="error"
            onClick={handleLogout}
          >
            Logout
          </Button>
          <Link href="/login" className="text-indigo-600 hover:text-indigo-800">
            Back to login
          </Link>
        </div>
      </section>
    </main>
  );
};

export default Dashboard;
