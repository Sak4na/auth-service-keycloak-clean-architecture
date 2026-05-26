export enum CookiesKey {
  AccessToken = 'accessToken',
  RefreshToken = 'refreshToken',
  IdToken = 'idToken',
  SessionID = 'sessionId',
}

export class CookiesAdapterImpl {
  /**
   * Get cookie value by key
   * @param key Cookie key
   * @param defaultValue Default value if cookie not found
   * @returns Cookie value or defaultValue
   */
  get(key: string, defaultValue: string | null = null): string | null {
    if (typeof window === 'undefined') return defaultValue;

    const name = `${key}=`;
    const decodedCookie = decodeURIComponent(document.cookie);
    const cookieArray = decodedCookie.split(';');

    for (let i = 0; i < cookieArray.length; i++) {
      let cookie = cookieArray[i].trim();
      if (cookie.indexOf(name) === 0) {
        return cookie.substring(name.length, cookie.length);
      }
    }
    return defaultValue;
  }

  /**
   * Set cookie value
   * @param key Cookie key
   * @param value Cookie value
   * @param options Cookie options (maxAge in seconds, path, etc.)
   */
  set(
    key: string,
    value: string,
    options: {
      maxAge?: number; // seconds
      path?: string;
      domain?: string;
      secure?: boolean;
      sameSite?: 'Strict' | 'Lax' | 'None';
    } = {}
  ): void {
    if (typeof window === 'undefined') return;

    const {
      maxAge = 7 * 24 * 60 * 60, // default 7 days
      path = '/',
      // default `secure` to true in production/https, but allow false on http localhost
      secure = typeof window !== 'undefined' ? window.location.protocol === 'https:' : true,
      sameSite = 'Lax',
      domain,
    } = options as any;

    let cookieString = `${key}=${encodeURIComponent(value)}`;
    if (maxAge) {
      cookieString += `; max-age=${maxAge}`;
    }
    if (path) {
      cookieString += `; path=${path}`;
    }
    if (domain) {
      cookieString += `; domain=${domain}`;
    }
    if (secure) {
      cookieString += '; secure';
    }
    if (sameSite) {
      cookieString += `; SameSite=${sameSite}`;
    }

    document.cookie = cookieString;
  }

  /**
   * Delete cookie by key
   * @param key Cookie key
   */
  delete(key: string, path: string = '/'): void {
    if (typeof window === 'undefined') return;

    document.cookie = `${key}=; expires=Thu, 01 Jan 1970 00:00:00 UTC; path=${path};`;
  }

  /**
   * Clear all cookies
   */
  clear(): void {
    if (typeof window === 'undefined') return;

    const cookies = document.cookie.split(';');
    cookies.forEach((cookie) => {
      const eqPos = cookie.indexOf('=');
      const name = eqPos > -1 ? cookie.substring(0, eqPos).trim() : cookie.trim();
      this.delete(name);
    });
  }
}
