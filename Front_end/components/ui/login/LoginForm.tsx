'use client';

import { useState } from 'react';
import { useRouter } from 'next/navigation';
import {
  Box,
  TextField,
  Button,
  Typography,
  Link,
  InputAdornment,
  IconButton,
  Alert,
} from '@mui/material';
import VisibilityOffOutlinedIcon from '@mui/icons-material/VisibilityOffOutlined';
import VisibilityOutlinedIcon from '@mui/icons-material/VisibilityOutlined';
import GoogleLoginButton from './GoogleLoginButton';
import { loginUseCase } from '../../../src/usecases/login.usecase';
import { useAuthStore } from '../../../src/stores/auth.store';
import { extractUserClaims } from '../../../src/utils/jwt.decoder';
import type { LoginPayload } from '../../../src/types/auth';

export default function LoginForm() {
  const router = useRouter();
  const authStore = useAuthStore();

  const [email, setEmail] = useState('dodozaza4242@gmail.com');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [successMessage, setSuccessMessage] = useState<string | null>(null);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setSuccessMessage(null);
    setIsLoading(true);

    try {
      const payload: LoginPayload = { email, password };
      const result = await loginUseCase(payload);

      if (result.success && result.accessToken) {
        // Store access token in auth store (memory)
        authStore.setAccessToken(result.accessToken);

        // Decode JWT to extract user information
        const userClaims = extractUserClaims(result.accessToken);

        if (userClaims) {
          authStore.setUser({
            id: userClaims.sub || '',
            email: userClaims.email || email,
            name: userClaims.name,
            given_name: userClaims.given_name,
            family_name: userClaims.family_name,
            preferred_username: userClaims.preferred_username,
            email_verified: userClaims.email_verified,
          });

          // Display welcome message
          const displayName = userClaims.name || userClaims.preferred_username || email;
          setSuccessMessage(`Welcome, ${displayName}! Redirecting...`);
        }

        // Redirect to dashboard after 1.5 seconds
        setTimeout(() => {
          router.push('/dashboard');
        }, 1500);
      } else {
        setError(result.error || 'Login failed');
      }
    } catch (err) {
      const errorMessage = err instanceof Error ? err.message : 'An error occurred during login';
      setError(errorMessage);
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <Box
      component="form"
      onSubmit={handleSubmit}
      sx={{ display: 'flex', flexDirection: 'column', gap: 2.5, width: '100%' }}
      noValidate
    >
      {error && (
        <Alert severity="error" sx={{ mb: 2 }}>
          {error}
        </Alert>
      )}

      {successMessage && (
        <Alert severity="success" sx={{ mb: 2 }}>
          {successMessage}
        </Alert>
      )}

      <TextField
        label="Email"
        type="email"
        variant="standard"
        fullWidth
        value={email}
        onChange={(e) => setEmail(e.target.value)}
        disabled={isLoading}
        slotProps={{
          input: { sx: { fontSize: '1rem', pb: 0.5 } },
          inputLabel: { sx: { fontSize: '0.95rem' } },
        }}
        sx={{
          '& .MuiInput-underline:before': { borderBottomColor: '#d0d0d0' },
          '& .MuiInput-underline:hover:before': { borderBottomColor: '#888' },
        }}
      />

      <TextField
        label="Password"
        type={showPassword ? 'text' : 'password'}
        variant="standard"
        fullWidth
        value={password}
        onChange={(e) => setPassword(e.target.value)}
        disabled={isLoading}
        slotProps={{
          input: {
            sx: { fontSize: '1rem', pb: 0.5 },
            endAdornment: (
              <InputAdornment position="end">
                <IconButton
                  size="small"
                  onClick={() => setShowPassword(!showPassword)}
                  edge="end"
                  disabled={isLoading}
                  sx={{ color: '#999' }}
                >
                  {showPassword
                    ? <VisibilityOutlinedIcon fontSize="small" />
                    : <VisibilityOffOutlinedIcon fontSize="small" />}
                </IconButton>
              </InputAdornment>
            ),
          },
          inputLabel: { sx: { fontSize: '0.95rem' } },
        }}
        sx={{
          '& .MuiInput-underline:before': { borderBottomColor: '#d0d0d0' },
          '& .MuiInput-underline:hover:before': { borderBottomColor: '#888' },
        }}
      />

      <Button
        type="submit"
        variant="contained"
        fullWidth
        disabled={isLoading}
        sx={{
          mt: 1,
          bgcolor: '#111111',
          color: 'white',
          py: 1.7,
          fontSize: '1rem',
          fontWeight: 600,
          borderRadius: 2,
          boxShadow: 'none',
          '&:hover': { bgcolor: '#2a2a2a', boxShadow: 'none' },
          '&:disabled': { bgcolor: '#cccccc', color: '#666666' },
        }}
      >
        {isLoading ? 'Logging in...' : 'Login Now'}
      </Button>

      <GoogleLoginButton />

      <Box sx={{ textAlign: 'center', mt: 0.5 }}>
        <Typography component="span" sx={{ fontSize: '0.88rem', color: '#999' }}>
          Forget password{' '}
        </Typography>
        <Link
          href="#"
          underline="always"
          sx={{
            fontSize: '0.88rem',
            color: '#111',
            fontWeight: 600,
            '&:hover': { color: '#3730e6' },
          }}
        >
          Click here
        </Link>
      </Box>
    </Box>
  );
}
