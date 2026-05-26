import { Box } from '@mui/material';
import HeroPanel from '../../../components/ui/login/HeroPanel';
import LoginPanel from '../../../components/ui/login/LoginPanel';

export default function LoginPage() {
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
      <LoginPanel />
    </Box>
  );
}