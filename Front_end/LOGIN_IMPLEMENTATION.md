# Login Implementation - Token Storage Best Practices

## Overview
This document outlines the complete login implementation with industry best practices for token storage and security.

## Architecture

### Token Storage Strategy

```
┌─────────────────────────────────────────────────────────┐
│                    Login Response                       │
│  {accessToken, refreshToken, idToken, expiresIn}       │
└──────────────────────┬──────────────────────────────────┘
                       │
         ┌─────────────┼─────────────┐
         │             │             │
         ▼             ▼             ▼
    Access Token  Refresh Token   ID Token
         │             │             │
         ▼             ▼             ▼
    In Memory      Secure Cookie  Secure Cookie
    (authStore)    (HttpOnly*)     (HttpOnly*)
         │             │             │
         └─────────────┼─────────────┘
                       │
                ▼ Request Headers
         Authorization: Bearer {accessToken}
         x-session-id: {sessionId}
```

### 1. **Access Token** → Memory (authStore)
- **Location**: `authStore.accessToken` (in-memory)
- **Why**: Prevents XSS attacks from stealing via JavaScript
- **Duration**: 5 minutes (from server: `expiresIn: 300`)
- **Usage**: Automatically attached to every API request by axios interceptor

### 2. **Refresh Token** → Secure Cookie
- **Location**: Cookie with `secure` and `sameSite` flags
- **Key**: `CookiesKey.RefreshToken`
- **Duration**: 7 days
- **Why**: Needed for token refresh without user re-authentication
- **Security**: Marked as secure, httpOnly recommended at server level

### 3. **ID Token** → Secure Cookie
- **Location**: Cookie with `secure` and `sameSite` flags
- **Key**: `CookiesKey.IdToken`
- **Duration**: 5 minutes (matches access token)
- **Why**: Contains user identity information
- **Security**: Marked as secure, httpOnly recommended at server level

## Implementation Details

### Files Modified/Created

1. **[src/types/auth.ts](src/types/auth.ts)** - Added login types
   - `LoginPayload`: {email, password}
   - `TokenResponse`: Token data structure
   - `LoginResponse`: Complete login response

2. **[src/adapters/cookies.adapter.ts](src/adapters/cookies.adapter.ts)** - NEW
   - `CookiesAdapterImpl`: Cookie management
   - `CookiesKey`: Enum for cookie keys
   - Methods: `get()`, `set()`, `delete()`, `clear()`

3. **[src/services/auth.api.ts](src/services/auth.api.ts)** - Added login endpoint
   - `loginApi()`: Calls POST `/api/auth/login`

4. **[src/repositories/auth.repository.ts](src/repositories/auth.repository.ts)** - Added token storage
   - `loginUser()`: Calls API and stores tokens in cookies
   - Auto-saves refreshToken and idToken to cookies

5. **[src/stores/auth.store.ts](src/stores/auth.store.ts)** - Enhanced state management
   - `accessToken`: Stored in memory
   - `user`: User data
   - `isAuthenticated`: Auth status
   - Methods: `setAccessToken()`, `setUser()`, `logout()`

6. **[src/usecases/login.usecase.ts](src/usecases/login.usecase.ts)** - Business logic
   - `loginUseCase()`: Orchestrates login flow
   - Returns success/error with tokens

7. **[components/ui/login/LoginForm.tsx](components/ui/login/LoginForm.tsx)** - Updated UI
   - Integrated login form with usecase
   - Displays error messages
   - Redirects to dashboard on success
   - Disabled states during loading

### Flow Diagram

```
User Input (email, password)
         │
         ▼
  LoginForm.handleSubmit()
         │
         ▼
   loginUseCase(payload)
         │
         ▼
   loginUser() in repository
         │
         ▼
   loginApi() to POST /api/auth/login
         │
         ▼
  Store tokens in cookies
         │
    ┌────┴────┐
    ▼         ▼
accessToken  refreshToken & idToken
    │        stored in cookies
    ▼
authStore.setAccessToken()
    │
    ▼
router.push('/dashboard')
```

## Usage Example

### Login Request
```bash
curl -X 'POST' \
  'http://localhost:8084/api/auth/login' \
  -H 'Content-Type: application/json' \
  -d '{
    "email": "dodozaza4242@gmail.com",
    "password": "dodo1234_"
  }'
```

### Login Response
```json
{
  "data": {
    "accessToken": "eyJhbGciOiJSUzI1NiIs...",
    "refreshToken": "eyJhbGciOiJIUzUxMiIs...",
    "idToken": "eyJhbGciOiJSUzI1NiIs...",
    "expiresIn": 300,
    "tokenType": "Bearer"
  },
  "message": "Login success",
  "status": 200
}
```

### In Component
```typescript
import { loginUseCase } from '@/src/usecases/login.usecase';
import { useAuthStore } from '@/src/stores/auth.store';

// In your component
const result = await loginUseCase({
  email: 'user@example.com',
  password: 'password123'
});

if (result.success) {
  authStore.setAccessToken(result.accessToken);
  router.push('/dashboard');
}
```

## Axios Interceptor Integration

### Request Interceptor
Automatically adds access token to all requests:
```typescript
Authorization: Bearer {accessToken}
```

### Response Interceptor
Handles token refresh on 401:
```typescript
if (401) {
  // Get refreshToken from cookie
  // Call refresh-token endpoint
  // Update accessToken in authStore
  // Retry original request
}
```

## Security Considerations

### ✅ Best Practices Implemented
1. **Access Token in Memory**: Protected from XSS attacks reading cookies
2. **Refresh Token in Cookies**: Protected from CSRF with same-site policy
3. **Secure Flag**: Cookies only sent over HTTPS
4. **SameSite Policy**: Prevents CSRF attacks
5. **Token Expiration**: Short-lived access tokens (5 min)
6. **Separation of Concerns**: Each layer (API, Repository, UseCase, ViewModel) has a single responsibility

### ⚠️ Production Recommendations
1. **HttpOnly Flag**: Configure at server level for cookies
2. **HTTPS Only**: Always use in production
3. **CORS Configuration**: Whitelist allowed origins
4. **Token Rotation**: Refresh token rotation on each refresh
5. **Rate Limiting**: Limit login attempts
6. **Audit Logging**: Log all authentication events

## Testing

### Manual Test
1. Navigate to `/login`
2. Enter credentials: 
   - Email: `dodozaza4242@gmail.com`
   - Password: `dodo1234_`
3. Click "Login Now"
4. Should redirect to `/dashboard`
5. Check browser cookies for `refreshToken` and `idToken`

### Verify Cookie Storage
```javascript
// In browser console
document.cookie // Should show refreshToken and idToken
```

### Verify Access Token in Memory
```javascript
// In your component or store
console.log(authStore.accessToken) // Should show JWT token
```

## Token Refresh Flow

When access token expires:
1. Axios interceptor catches 401 response
2. Retrieves refresh token from cookie
3. Calls POST `/api/auth/refresh-token`
4. Updates access token in authStore
5. Retries original request with new token

## Files Overview

```
src/
├── adapters/
│   ├── axios.adapter.ts       (HTTP client with interceptors)
│   ├── cookies.adapter.ts     (NEW - Cookie management)
│   └── storage.adapter.ts     (localStorage)
├── types/
│   └── auth.ts                (Login types - UPDATED)
├── services/
│   └── auth.api.ts            (API calls - UPDATED)
├── repositories/
│   └── auth.repository.ts     (Data layer - UPDATED)
├── usecases/
│   └── login.usecase.ts       (Business logic - UPDATED)
├── stores/
│   └── auth.store.ts          (State management - UPDATED)
└── viewmodels/
    └── login.viewmodel.ts     (View models)

components/
└── ui/login/
    └── LoginForm.tsx          (UI Component - UPDATED)
```

## Next Steps

1. ✅ Login form with email/password
2. ✅ Token storage strategy
3. ⏳ Token refresh endpoint
4. ⏳ Logout functionality
5. ⏳ Protected routes middleware
6. ⏳ User profile endpoint integration
7. ⏳ Session timeout handling
