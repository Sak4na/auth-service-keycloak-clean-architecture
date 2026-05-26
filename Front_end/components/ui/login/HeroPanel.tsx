'use client';

import { Box, Typography } from '@mui/material';

export default function HeroPanel() {
  return (
    <Box
      sx={{
        flex: 1,
        background: 'linear-gradient(135deg, #4338f5 0%, #3730e6 40%, #2a23d4 100%)',
        display: 'flex',
        flexDirection: 'column',
        justifyContent: 'space-between',
        padding: { xs: '40px 36px', md: '56px 64px' },
        position: 'relative',
        overflow: 'hidden',
        minHeight: { xs: '280px', md: '100vh' },
      }}
    >
      {/* Decorative arc lines */}
      <Box
        component="svg"
        viewBox="0 0 700 800"
        sx={{
          position: 'absolute',
          top: 0,
          right: '-60px',
          width: '85%',
          height: '100%',
          opacity: 0.15,
          pointerEvents: 'none',
        }}
      >
        {[120, 200, 290, 390, 500].map((r, i) => (
          <circle
            key={i}
            cx="700"
            cy="150"
            r={r + 80}
            fill="none"
            stroke="white"
            strokeWidth="1.2"
          />
        ))}
      </Box>

      {/* Logo asterisk */}
      <Box sx={{ position: 'relative', zIndex: 1 }}>
        <Box component="svg" viewBox="0 0 60 60" sx={{ width: 64, height: 64 }}>
          <text
            x="50%"
            y="54%"
            dominantBaseline="middle"
            textAnchor="middle"
            fill="white"
            fontSize="52"
            fontWeight="300"
            fontFamily="serif"
          >
            ✳
          </text>
        </Box>
      </Box>

      {/* Hero text */}
      <Box sx={{ position: 'relative', zIndex: 1, mt: { xs: 4, md: 0 } }}>
        <Typography
          variant="h2"
          sx={{
            color: 'white',
            fontWeight: 800,
            fontSize: { xs: '2.6rem', md: '3.4rem' },
            lineHeight: 1.1,
            letterSpacing: '-0.03em',
            mb: 3,
          }}
        >
          Hello
          <br />
          SaleSkip!{' '}
          <Box component="span" sx={{ fontSize: '0.9em' }}>
            👋
          </Box>
        </Typography>

        <Typography
          sx={{
            color: 'rgba(255,255,255,0.78)',
            fontSize: { xs: '1rem', md: '1.08rem' },
            lineHeight: 1.65,
            maxWidth: '420px',
            fontWeight: 400,
          }}
        >
          Skip repetitive and manual sales-marketing tasks. Get highly productive
          through automation and save tons of time!
        </Typography>
      </Box>

      {/* Footer */}
      <Typography
        sx={{
          color: 'rgba(255,255,255,0.45)',
          fontSize: '0.78rem',
          position: 'relative',
          zIndex: 1,
          mt: { xs: 5, md: 0 },
        }}
      >
        © 2022 SaleSkip. All rights reserved.
      </Typography>
    </Box>
  );
}