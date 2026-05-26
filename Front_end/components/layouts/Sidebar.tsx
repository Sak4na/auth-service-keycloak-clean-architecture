import React from 'react';

export default function Sidebar() {
  return (
    <aside className="w-72 border-r border-slate-200 bg-slate-50 p-6">
      <div className="space-y-4">
        <div className="font-semibold text-slate-900">Navigation</div>
        <a href="/dashboard" className="block rounded-lg px-3 py-2 text-slate-700 hover:bg-white">Dashboard</a>
        <a href="/login" className="block rounded-lg px-3 py-2 text-slate-700 hover:bg-white">Login</a>
      </div>
    </aside>
  );
}
