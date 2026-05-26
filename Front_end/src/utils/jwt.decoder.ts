/**
 * JWT Decoder Utility
 * Decodes JWT tokens without signature verification (client-side only)
 * For signature verification, do it on the server
 */

export interface DecodedToken {
  header: Record<string, unknown>;
  payload: Record<string, unknown>;
}

/**
 * Decode a Base64URL-encoded string (JWT uses Base64URL, not standard Base64)
 * Handles padding restoration and UTF-8 characters in claims
 */
function base64UrlDecode(base64Url: string): string {
  const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/');
  const padded = base64.padEnd(base64.length + (4 - (base64.length % 4)) % 4, '=');
  return decodeURIComponent(
    atob(padded)
      .split('')
      .map(c => '%' + c.charCodeAt(0).toString(16).padStart(2, '0'))
      .join('')
  );
}

/**
 * Decode JWT token
 * @param token JWT token string
 * @returns Decoded token with header and payload
 */
export function decodeJWT(token: string): DecodedToken | null {
  try {
    const parts = token.split('.');

    if (parts.length !== 3) {
      console.error('Invalid JWT format');
      return null;
    }

    const [headerEncoded, payloadEncoded] = parts;

    const header = JSON.parse(base64UrlDecode(headerEncoded));
    const payload = JSON.parse(base64UrlDecode(payloadEncoded));

    return { header, payload };
  } catch (error) {
    console.error('Failed to decode JWT:', error);
    return null;
  }
}

/**
 * Extract user claims from JWT payload
 */
export interface UserClaims {
  name?: string;
  given_name?: string;
  family_name?: string;
  email?: string;
  email_verified?: boolean;
  preferred_username?: string;
  sub?: string;
}

/**
 * Extract user claims from JWT token
 * @param token JWT token string
 * @returns User claims from token payload
 */
export function extractUserClaims(token: string): UserClaims | null {
  const decoded = decodeJWT(token);

  if (!decoded?.payload) {
    return null;
  }

  return {
    name: decoded.payload.name as string | undefined,
    given_name: decoded.payload.given_name as string | undefined,
    family_name: decoded.payload.family_name as string | undefined,
    email: decoded.payload.email as string | undefined,
    email_verified: decoded.payload.email_verified as boolean | undefined,
    preferred_username: decoded.payload.preferred_username as string | undefined,
    sub: decoded.payload.sub as string | undefined,
  };
}

/**
 * Get expiration time from JWT
 * @param token JWT token string
 * @returns Expiration time as Date, or null if invalid
 */
export function getTokenExpiration(token: string): Date | null {
  const decoded = decodeJWT(token);

  if (!decoded?.payload || typeof decoded.payload.exp !== 'number') {
    return null;
  }

  return new Date(decoded.payload.exp * 1000);
}

/**
 * Check if token is expired
 * @param token JWT token string
 * @returns true if token is expired, false otherwise
 */
export function isTokenExpired(token: string): boolean {
  const expiration = getTokenExpiration(token);
  return expiration === null || expiration < new Date();
}