import Link from 'next/link';

export default function Home() {
  return (
    <div className="min-h-screen bg-slate-50 px-6 py-16">
      <main className="mx-auto max-w-4xl rounded-3xl bg-white p-10 shadow-lg">
        <h1 className="text-4xl font-semibold text-slate-900">App Router Skeleton</h1>
        <p className="mt-4 text-slate-600">
          This project now uses the new app router layout structure with auth and protected route groups.
        </p>
        <div className="mt-8 flex flex-col gap-4 sm:flex-row">
          <Link href="/login" className="rounded-full bg-slate-900 px-5 py-3 text-white hover:bg-slate-800">
            Login
          </Link>
          <Link href="/register" className="rounded-full bg-indigo-600 px-5 py-3 text-white hover:bg-indigo-700">
            Register
          </Link>
          <Link href="/dashboard" className="rounded-full border border-slate-300 px-5 py-3 text-slate-900 hover:bg-slate-100">
            Dashboard
          </Link>
        </div>
      </main>
    </div>
  );
}
