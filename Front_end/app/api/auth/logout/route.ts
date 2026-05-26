import { NextResponse } from 'next/server';
import type { NextRequest } from 'next/server';

export async function POST(request: NextRequest) {
  try {
    const body = await request.json();
    const { refreshToken } = body;

    if (!refreshToken) {
      return NextResponse.json(
        { message: 'Refresh token is required' },
        { status: 400 }
      );
    }

    // Clear authentication cookies
    const response = NextResponse.json(
      { message: 'Logged out successfully' },
      { status: 200 }
    );

    // Remove refresh token cookie
    response.cookies.set('refreshToken', '', {
      maxAge: 0,
      path: '/',
      secure: true,
      sameSite: 'Lax',
    });

    // Remove ID token cookie
    response.cookies.set('idToken', '', {
      maxAge: 0,
      path: '/',
      secure: true,
      sameSite: 'Lax',
    });

    return response;
  } catch (error) {
    const errorMessage = error instanceof Error ? error.message : 'Logout failed';
    return NextResponse.json(
      { message: errorMessage },
      { status: 500 }
    );
  }
}
