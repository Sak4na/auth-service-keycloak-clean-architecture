import React from 'react';

export default function Navbar() {
  return (
    <nav className="border-b border-slate-200 bg-white px-6 py-4 shadow-sm">
      <div className="mx-auto flex max-w-6xl items-center justify-between">
        <span className="font-semibold text-slate-900">SaleSkip</span>
        <div className="flex items-center gap-4 text-sm text-slate-600">
          <a href="/login" className="hover:text-slate-900">Login</a>
          <a href="/dashboard" className="hover:text-slate-900">Dashboard</a>
        </div>
      </div>
    </nav>
  );
}
