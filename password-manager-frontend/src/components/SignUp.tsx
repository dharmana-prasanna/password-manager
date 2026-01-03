import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { CryptoService } from '../services/CryptoService';
import { SRPService } from '../services/SRPService';
import { StorageService } from '../services/StorageService';
import { AuthAPI } from '../services/AuthAPI';

export const SignUp: React.FC = () => {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const [errors, setErrors] = useState<string[]>([]);
  const navigate = useNavigate();

  const cryptoService = new CryptoService();
  const srpService = new SRPService();
  const storageService = new StorageService();
  const authAPI = new AuthAPI();

  const handleSignUp = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setErrors([]);

    try {
      if (password !== confirmPassword) {
        throw new Error('Passwords do not match');
      }

      if (password.length < 12) {
        throw new Error('Password must be at least 12 characters');
      }

      console.log('🔐 Generating secret key...');
      const secretKey = await cryptoService.generateSecretKey();
      await storageService.storeSecretKey(secretKey);

      console.log('🔑 Deriving encryption keys...');
      const { srpX, muk } = await cryptoService.derive2SKD(email, password, secretKey);

      console.log('🛡️ Generating SRP verifier...');
      const { salt, verifier } = await srpService.generateVerifier(email, srpX);

      console.log('🔐 Generating RSA keypair...');
      const keyPair = await crypto.subtle.generateKey(
        {
          name: 'RSA-OAEP',
          modulusLength: 4096,
          publicExponent: new Uint8Array([1, 0, 1]),
          hash: 'SHA-256'
        },
        true,
        ['encrypt', 'decrypt']
      );

      const publicKeyJwk = await crypto.subtle.exportKey('jwk', keyPair.publicKey);
      const privateKeyJwk = await crypto.subtle.exportKey('jwk', keyPair.privateKey);

      console.log('🔒 Encrypting private key...');
      const encryptedPrivateKey = await cryptoService.encryptWithKey(
        JSON.stringify(privateKeyJwk),
        muk
      );

      console.log('📡 Registering with server...');
      await authAPI.register({
        email,
        salt,
        verifier,
        publicKey: JSON.stringify(publicKeyJwk),
        encryptedPrivateKey: Array.from(encryptedPrivateKey)
      });

      console.log('✅ Registration successful!');
      alert('Registration successful! Please login.');
      navigate('/login');

    } catch (error: any) {
      console.error('❌ Registration failed:', error);
      setErrors([error.message || 'Registration failed. Please try again.']);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={styles.container}>
      <div style={styles.card}>
        <h2>Create Your Account</h2>
        <form onSubmit={handleSignUp} style={styles.form}>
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
              minLength={12}
              style={styles.input}
            />
            <small>At least 12 characters</small>
          </div>

          <div style={styles.formGroup}>
            <label htmlFor="confirm">Confirm Password</label>
            <input
              id="confirm"
              type="password"
              value={confirmPassword}
              onChange={(e) => setConfirmPassword(e.target.value)}
              required
              style={styles.input}
            />
          </div>

          {errors.length > 0 && (
            <div style={styles.errors}>
              {errors.map((error, i) => (
                <div key={i} style={styles.error}>{error}</div>
              ))}
            </div>
          )}

          <button type="submit" disabled={loading} style={styles.button}>
            {loading ? 'Creating Account...' : 'Sign Up'}
          </button>
        </form>

        <div style={styles.footer}>
          <a href="/login">Already have an account? Login</a>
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
  errors: {
    backgroundColor: '#f8d7da',
    color: '#721c24',
    padding: '0.75rem',
    borderRadius: '4px',
  },
  error: {
    marginBottom: '0.5rem',
  },
  footer: {
    marginTop: '1rem',
    textAlign: 'center' as const,
  },
};
