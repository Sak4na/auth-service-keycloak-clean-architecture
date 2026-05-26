import RegisterForm from './RegisterForm';

export default function RegisterPanel() {
  return (
    <div>
      <h2 style={{ marginBottom: 24, fontSize: '2rem', fontWeight: 700, color: '#111' }}>
        Create your account
      </h2>
      <p style={{ marginBottom: 32, color: '#5f5f5f', lineHeight: 1.7 }}>
        Enter your details below to start building your workflow automation faster.
      </p>
      <RegisterForm />
    </div>
  );
}
