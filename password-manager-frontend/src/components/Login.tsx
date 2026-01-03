import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import { CryptoService } from '../services/CryptoService';
import { SRPService } from '../services/SRPService';
import { StorageService } from '../services/StorageService';
import { AuthAPI } from '../services/AuthAPI';

export const Login: React.FC = () => {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const navigate = useNavigate();
  const { setAuth } = useAuth();

  const cryptoService = new CryptoService();
  const srpService = new SRPService();
  const storageService = new StorageService();
  const authAPI = new AuthAPI();

  const handleLogin = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError('');

    try {
      console.log('🔐 Retrieving secret key...');
      const secretKey = await storageService.retrieveSecretKey();

      console.log('📡 Getting login challenge...');
      const challenge = await authAPI.getLoginChallenge(email);

      console.log('🔑 Deriving keys...');
      const { srpX } = await cryptoService.derive2SKD(email, password, secretKey);

      console.log('🔒 Computing SRP proof...');
      const { clientPublicEphemeral, clientProof } = await srpService.computeClientProof(
        email,
        srpX,
        challenge.salt,
        challenge.serverPublicEphemeral
      );

      console.log('📡 Verifying with server...');
      const response = await authAPI.verifyLogin({
        sessionId: challenge.sessionId,
        email,
        clientPublicEphemeral,
        clientProof
      });

      console.log('✅ Login successful!');
      setAuth(
        { id: 0, email: response.email },
        response.accessToken
      );

      navigate('/vault');

    } catch (error: any) {
      console.error('❌ Login failed:', error);
      setError(error.message || 'Login failed. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={styles.container}>
      <div style={styles.card}>
        <h2>Login to Your Vault</h2>
        <form onSubmit={handleLogin} style={styles.form}>
          <div style={styles.formGroup}>
            <label htmlFor="email">Email</label>
            <input
              id="email"
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              required
              style={styles.input}
            />
          </div>

          <div style={styles.formGroup}>
            <label htmlFor="password">Master Password</label>
            <input
              id="password"
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
              style={styles.input}
            />
          </div>

          {error && (
            <div style={styles.error}>
              {error}
            </div>
          )}

          <button type="submit" disabled={loading} style={styles.button}>
            {loading ? 'Logging in...' : 'Login'}
          </button>
        </form>

        <div style={styles.footer}>
          <a href="/signup">Don't have an account? Sign up</a>
        </div>
      </div>
    </div>
  );
};

const styles = {
  container: {
    display: 'flex',
    justifyContent: 'center',
    alignItems: 'center',
    minHeight: '100vh',
    backgroundColor: '#f5f5f5',
  },
  card: {
    backgroundColor: 'white',
    padding: '2rem',
    borderRadius: '8px',
    boxShadow: '0 2px 10px rgba(0,0,0,0.1)',
    maxWidth: '400px',
    width: '100%',
  },
  form: {
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '1rem',
  },
  formGroup: {
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '0.5rem',
  },
  input: {
    padding: '0.5rem',
    border: '1px solid #ddd',
    borderRadius: '4px',
    fontSize: '1rem',
  },
  button: {
    padding: '0.75rem',
    backgroundColor: '#007bff',
    color: 'white',
    border: 'none',
    borderRadius: '4px',
    fontSize: '1rem',
    cursor: 'pointer',
  },
  error: {
    backgroundColor: '#f8d7da',
    color: '#721c24',
    padding: '0.75rem',
    borderRadius: '4px',
  },
  footer: {
    marginTop: '1rem',
    textAlign: 'center' as const,
  },
};
