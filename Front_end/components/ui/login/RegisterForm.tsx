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
} from '@mui/material';
import VisibilityOffOutlinedIcon from '@mui/icons-material/VisibilityOffOutlined';
import VisibilityOutlinedIcon from '@mui/icons-material/VisibilityOutlined';
import GoogleLoginButton from './GoogleLoginButton';
import { registerUseCase } from '../../../src/usecases/register.usecase';
import { CookiesAdapterImpl, CookiesKey } from '../../../src/adapters/cookies.adapter';
import { useAuthStore } from '../../../src/stores/auth.store';
import { extractUserClaims } from '../../../src/utils/jwt.decoder';
import type { RegisterPayload } from '../../../src/types/auth';

export default function RegisterForm() {
  const authStore = useAuthStore();
  const [username, setUsername] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [firstName, setFirstName] = useState('');
  const [lastName, setLastName] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [status, setStatus] = useState<string | null>(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  const router = useRouter();

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setStatus(null);
    setIsSubmitting(true);

    const payload: RegisterPayload = {
      username,
      email,
      password,
      firstName,
      lastName,
    };

    try {
      const response = await registerUseCase(payload);
      const body = response.data as any;

      // If backend returns token data (auto-login), handle it like callback
      const tokenData = body?.data;
      if (tokenData && tokenData.accessToken) {
        const cookies = new CookiesAdapterImpl();
        if (tokenData.refreshToken) {
          cookies.set(CookiesKey.RefreshToken, tokenData.refreshToken, {
            maxAge: 7 * 24 * 60 * 60,
            path: '/',
            secure: window.location.protocol === 'https:',
            sameSite: 'Lax',
          });
        }
        if (tokenData.idToken) {
          cookies.set(CookiesKey.IdToken, tokenData.idToken, {
            maxAge: tokenData.expiresIn || 300,
            path: '/',
            secure: window.location.protocol === 'https:',
            sameSite: 'Lax',
          });
        }

        authStore.setAccessToken(tokenData.accessToken);
        const claims = extractUserClaims(tokenData.accessToken);
        if (claims) {
          authStore.setUser({
            id: claims.sub || '',
            email: claims.email,
            name: claims.name,
            given_name: claims.given_name,
            family_name: claims.family_name,
            preferred_username: claims.preferred_username,
            email_verified: claims.email_verified,
          });
        }

        router.push('/dashboard');
        return;
      }

      if (response.status === 201 || body.status === 201) {
        router.push('/login');
        return;
      }

      setStatus(body.message || 'Registration failed.');
    } catch (error) {
      setStatus('Registration request failed.');
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <Box
      component="form"
      onSubmit={handleSubmit}
      sx={{ display: 'flex', flexDirection: 'column', gap: 2.5, width: '100%' }}
      noValidate
    >
      <TextField
        label="Username"
        value={username}
        onChange={(e) => setUsername(e.target.value)}
        variant="standard"
        fullWidth
        slotProps={{ input: { sx: { fontSize: '1rem', pb: 0.5 } } }}
      />

      <TextField
        label="First name"
        value={firstName}
        onChange={(e) => setFirstName(e.target.value)}
        variant="standard"
        fullWidth
        slotProps={{ input: { sx: { fontSize: '1rem', pb: 0.5 } } }}
      />

      <TextField
        label="Last name"
        value={lastName}
        onChange={(e) => setLastName(e.target.value)}
        variant="standard"
        fullWidth
        slotProps={{ input: { sx: { fontSize: '1rem', pb: 0.5 } } }}
      />

      <TextField
        label="Email"
        type="email"
        value={email}
        onChange={(e) => setEmail(e.target.value)}
        variant="standard"
        fullWidth
        slotProps={{ input: { sx: { fontSize: '1rem', pb: 0.5 } } }}
      />

      <TextField
        label="Password"
        type={showPassword ? 'text' : 'password'}
        value={password}
        onChange={(e) => setPassword(e.target.value)}
        variant="standard"
        fullWidth
        slotProps={{
          input: {
            sx: { fontSize: '1rem', pb: 0.5 },
            endAdornment: (
              <InputAdornment position="end">
                <IconButton
                  size="small"
                  onClick={() => setShowPassword(!showPassword)}
                  edge="end"
                  sx={{ color: '#999' }}
                >
                  {showPassword ? (
                    <VisibilityOutlinedIcon fontSize="small" />
                  ) : (
                    <VisibilityOffOutlinedIcon fontSize="small" />
                  )}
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
        disabled={isSubmitting}
        variant="contained"
        fullWidth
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
        }}
      >
        {isSubmitting ? 'Registering…' : 'Register Now'}
      </Button>

      <GoogleLoginButton label="Register with Google" />

      <Box sx={{ textAlign: 'center', mt: 0.5 }}>
        <Typography component="span" sx={{ fontSize: '0.88rem', color: '#999' }}>
          Already have an account?{' '}
        </Typography>
        <Link
          href="/login"
          underline="always"
          sx={{
            fontSize: '0.88rem',
            color: '#111',
            fontWeight: 600,
            '&:hover': { color: '#3730e6' },
          }}
        >
          Login here
        </Link>
      </Box>

      {status ? (
        <Typography sx={{ mt: 2, textAlign: 'center', color: '#555' }}>{status}</Typography>
      ) : null}
    </Box>
  );
}
