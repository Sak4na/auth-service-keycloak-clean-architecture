import { Box } from '@mui/material';
import HeroPanel from '../../../components/ui/login/HeroPanel';
import RegisterPanel from '../../../components/ui/login/RegisterPanel';

export default function RegisterPage() {
  return (
    <Box
      sx={{
        display: 'flex',
        flexDirection: { xs: 'column', md: 'row' },
        minHeight: '100vh',
        width: '100%',
      }}
    >
      <HeroPanel />
      <Box
        sx={{
          flex: 1,
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          padding: { xs: '40px 28px', md: '72px 80px' },
          backgroundColor: '#ffffff',
        }}
      >
        <RegisterPanel />
      </Box>
    </Box>
  );
}
