import { NextResponse } from 'next/server'
import type { NextRequest } from 'next/server'

// Public paths ที่ไม่ต้อง login
const PUBLIC_PATHS = ['/auth/login', '/auth/register', '/auth/forgot-password']

// Paths ที่ไม่ควรเข้าถ้า login แล้ว (เช่น ไม่ให้กลับไปหน้า login)
const AUTH_PATHS = ['/auth/login', '/auth/register']

export function middleware(request: NextRequest) {
  const { pathname } = request.nextUrl
  const token = request.cookies.get('token')?.value  // หรือ session cookie ของคุณ

  const isPublicPath = PUBLIC_PATHS.some(path => pathname.startsWith(path))
  const isAuthPath = AUTH_PATHS.some(path => pathname.startsWith(path))

  // 1. ยังไม่ login → redirect ไป /auth/login
  if (!token && !isPublicPath) {
    const loginUrl = new URL('/auth/login', request.url)
    loginUrl.searchParams.set('callbackUrl', pathname) // เก็บหน้าที่จะกลับไป
    return NextResponse.redirect(loginUrl)
  }

  // 2. Login แล้ว แต่พยายามเข้าหน้า auth → redirect ไป dashboard
  if (token && isAuthPath) {
    return NextResponse.redirect(new URL('/dashboard', request.url))
  }

  // 3. Redirect / ไป dashboard หรือ login
  if (pathname === '/') {
    return NextResponse.redirect(
      new URL(token ? '/dashboard' : '/auth/login', request.url)
    )
  }

  return NextResponse.next()
}

export const config = {
  matcher: [
    /*
     * ข้าม path พวกนี้ทั้งหมด
     * - _next/static, _next/image (Next.js internals)
     * - favicon, images, public files
     * - api routes (จัดการ auth เอง)
     */
    '/((?!_next/static|_next/image|favicon.ico|api|.*\\.(?:svg|png|jpg|jpeg|gif|webp)$).*)',
  ],
}