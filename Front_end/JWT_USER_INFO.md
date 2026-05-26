# JWT Decoding & User Info Display

## Overview
After login, the application now:
1. ✅ Decodes JWT tokens to extract user information
2. ✅ Displays a welcome message with the user's name
3. ✅ Shows full user profile on dashboard
4. ✅ Handles email verification status

## What Changed

### 1. **JWT Decoder Utility** - `src/utils/jwt.decoder.ts` (NEW)
Decodes JWT tokens without signature verification (client-side safe):

```typescript
// Extract all user claims from token
const userClaims = extractUserClaims(accessToken);

// Get individual fields
console.log(userClaims.name);                // "puriphath korkoeaw"
console.log(userClaims.given_name);          // "puriphath"
console.log(userClaims.family_name);         // "korkoeaw"
console.log(userClaims.email);               // "dodozaza4242@gmail.com"
console.log(userClaims.email_verified);      // true/false
console.log(userClaims.preferred_username);  // "puriphath"
console.log(userClaims.sub);                 // user ID
```

### 2. **Auth Types** - `src/types/auth.ts` (UPDATED)
Added `User` interface with all JWT claims:
```typescript
export interface User {
  id?: string;
  email?: string;
  name?: string;
  given_name?: string;
  family_name?: string;
  email_verified?: boolean;
  preferred_username?: string;
}
```

### 3. **Auth Store** - `src/stores/auth.store.ts` (UPDATED)
Now uses the `User` type from auth.ts for consistency.

### 4. **useAuth Hook** - `src/hooks/useAuth.ts` (UPDATED)
Enhanced with helper properties:
```typescript
const { 
  user,                    // Full user object
  displayName,            // Auto-generated from name/username/email
  initials,              // Two-letter initials (e.g., "PK")
  isAuthenticated,       // true/false
  accessToken,           // JWT token
  logout                 // Function to logout
} = useAuth();
```

### 5. **Login Form** - `components/ui/login/LoginForm.tsx` (UPDATED)
- Decodes JWT after successful login
- Extracts user information
- Stores in auth store
- Shows "Welcome, {name}!" message
- Redirects after 1.5 seconds

**Flow:**
```
Login submitted
    ↓
API call to POST /api/auth/login
    ↓
Extract tokens (accessToken, refreshToken, idToken)
    ↓
Decode accessToken JWT
    ↓
Extract claims (name, email, username, etc.)
    ↓
Store in authStore
    ↓
Show "Welcome, puriphath korkoeaw! Redirecting..."
    ↓
Redirect to /dashboard
```

### 6. **Dashboard** - `app/(protected)/dashboard/page.tsx` (UPDATED)
Now displays:
- User avatar with initials
- Full name
- Email address
- Username
- Email verification status
- Account information section

## JWT Token Structure

Your JWT from Keycloak contains:

```json
{
  "header": {
    "alg": "RS256",
    "typ": "JWT",
    "kid": "..."
  },
  "payload": {
    "exp": 1779552156,
    "iat": 1779551856,
    "name": "puriphath korkoeaw",
    "given_name": "puriphath",
    "family_name": "korkoeaw",
    "email": "dodozaza4242@gmail.com",
    "email_verified": false,
    "preferred_username": "puriphath",
    "sub": "59552...",
    "realm_access": { "roles": [...] },
    "resource_access": { "account": { "roles": [...] } }
  },
  "signature": "..."
}
```

## Login Flow Diagram

```
┌─────────────────────────────────┐
│  User enters email & password   │
└──────────────┬──────────────────┘
               │
               ▼
      ┌────────────────────┐
      │   Login Form       │
      │  handleSubmit()    │
      └────────┬───────────┘
               │
               ▼
      ┌────────────────────┐
      │  loginUseCase()    │
      │ (Call API)         │
      └────────┬───────────┘
               │
               ▼
   ┌──────────────────────────┐
   │ API Response:            │
   │ {accessToken, refresh...}│
   └────────┬─────────────────┘
            │
            ▼
   ┌──────────────────────────┐
   │ extractUserClaims()      │
   │ Decode JWT payload       │
   └────────┬─────────────────┘
            │
      ┌─────┴──────────────────┐
      │                        │
      ▼                        ▼
  "Welcome,              Store in
   puriphath             authStore"
   korkoeaw!"            (user object)
      │                        │
      └────────────┬───────────┘
                   │
                   ▼ (1.5 sec delay)
            Navigate to
              /dashboard
```

## Usage in Components

### Show user info:
```typescript
import { useAuth } from '@/src/hooks/useAuth';

export function MyComponent() {
  const { user, displayName, initials, isAuthenticated } = useAuth();

  if (!isAuthenticated) return <div>Not logged in</div>;

  return (
    <div>
      <img alt={displayName} src={`/avatars/${initials}.png`} />
      <p>{displayName}</p>
      <p>{user?.email}</p>
    </div>
  );
}
```

### Logout:
```typescript
const { logout } = useAuth();

<button onClick={logout}>Logout</button>
```

## Security Notes

✅ **Decoder is safe for client-side:**
- Only decodes and doesn't verify signature
- Signature verification happens on server
- No sensitive data is exposed

✅ **JWT in memory is protected:**
- XSS protection: Not in cookies
- Only in JavaScript memory (authStore)
- Axios interceptor auto-adds to requests

✅ **Refresh/ID tokens in cookies:**
- HttpOnly flag recommended at server level
- Secure and SameSite flags enabled
- Protected from CSRF attacks

## Testing

1. Navigate to `/login`
2. Enter: `dodozaza4242@gmail.com` / `dodo1234_`
3. See: "Welcome, puriphath korkoeaw! Redirecting..."
4. Redirected to `/dashboard`
5. Dashboard shows user avatar with "PK" initials
6. Account information displayed below

## Files Overview

```
✅ src/utils/jwt.decoder.ts          (NEW - JWT decoding)
✅ src/types/auth.ts                 (UPDATED - User type)
✅ src/stores/auth.store.ts          (UPDATED - User type)
✅ src/hooks/useAuth.ts              (UPDATED - Helper properties)
✅ components/ui/login/LoginForm.tsx (UPDATED - JWT decoding + display)
✅ app/(protected)/dashboard/page.tsx (UPDATED - Show user profile)
```

## Next Steps

1. ✅ User name display after login
2. ✅ User profile on dashboard
3. ⏳ Add logout functionality
4. ⏳ Add token refresh logic
5. ⏳ Add protected route middleware
6. ⏳ Add user settings page
7. ⏳ Add profile picture display
