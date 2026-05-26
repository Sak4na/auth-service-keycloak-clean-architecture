import React from 'react';

export default function AuthLayout({ children }: { children: React.ReactNode }) {
  return <section className="min-h-screen bg-slate-100">{children}</section>;
}
