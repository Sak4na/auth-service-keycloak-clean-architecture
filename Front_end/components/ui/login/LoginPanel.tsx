'use client';

import { Box, Typography, Link } from '@mui/material';
import LoginForm from './LoginForm';

export default function LoginPanel() {
  return (
    <Box
      sx={{
        flex: 1,
        display: 'flex',
        flexDirection: 'column',
        justifyContent: 'center',
        padding: { xs: '40px 32px', sm: '56px 64px', md: '72px 80px' },
        backgroundColor: '#ffffff',
        maxWidth: { md: '560px' },
        minWidth: { md: '480px' },
      }}
    >
      <Typography
        variant="h6"
        sx={{
          fontWeight: 700,
          fontSize: '1.25rem',
          letterSpacing: '-0.02em',
          mb: 6,
          color: '#111',
        }}
      >
        SaleSkip
      </Typography>

      <Typography
        variant="h4"
        sx={{
          fontWeight: 800,
          fontSize: { xs: '1.8rem', md: '2.1rem' },
          letterSpacing: '-0.03em',
          color: '#0d0d0d',
          mb: 1,
        }}
      >
        Welcome Back!
      </Typography>

      <Typography sx={{ fontSize: '0.9rem', color: '#777', mb: 4, lineHeight: 1.6 }}>
        Don&apos;t have an account?{' '}
        <Link
          href="/register"
          underline="always"
          sx={{
            color: '#111',
            fontWeight: 600,
            textDecorationColor: '#111',
            '&:hover': { color: '#3730e6' },
          }}
        >
          Create a new account now
        </Link>
        , it&apos;s FREE! Takes less than a minute.
      </Typography>

      <LoginForm />
    </Box>
  );
}