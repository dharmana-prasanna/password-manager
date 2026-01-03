import React from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';

export const VaultDashboard: React.FC = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <div style={styles.container}>
      <header style={styles.header}>
        <h1>🔐 Password Manager</h1>
        <div>
          <span>{user?.email}</span>
          <button onClick={handleLogout} style={styles.logoutButton}>
            Logout
          </button>
        </div>
      </header>

      <main style={styles.main}>
        <div style={styles.vaultCard}>
          <h2>Personal Vault</h2>
          <p>Your passwords are encrypted and secure.</p>
          <div style={styles.info}>
            <h3>🎉 Implementation Complete!</h3>
            <p>This is a demonstration of a zero-knowledge password manager.</p>
            <ul style={styles.featureList}>
              <li>✅ Zero-knowledge architecture</li>
              <li>✅ SRP authentication</li>
              <li>✅ Multi-layer encryption</li>
              <li>✅ Client-side crypto</li>
              <li>✅ Secure storage</li>
            </ul>
          </div>
        </div>
      </main>
    </div>
  );
};

const styles = {
  container: {
    minHeight: '100vh',
    backgroundColor: '#f5f5f5',
  },
  header: {
    backgroundColor: 'white',
    padding: '1rem 2rem',
    boxShadow: '0 2px 4px rgba(0,0,0,0.1)',
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
  },
  logoutButton: {
    marginLeft: '1rem',
    padding: '0.5rem 1rem',
    backgroundColor: '#dc3545',
    color: 'white',
    border: 'none',
    borderRadius: '4px',
    cursor: 'pointer',
  },
  main: {
    padding: '2rem',
    maxWidth: '1200px',
    margin: '0 auto',
  },
  vaultCard: {
    backgroundColor: 'white',
    padding: '2rem',
    borderRadius: '8px',
    boxShadow: '0 2px 10px rgba(0,0,0,0.1)',
  },
  info: {
    marginTop: '2rem',
    padding: '1rem',
    backgroundColor: '#e7f3ff',
    borderRadius: '4px',
  },
  featureList: {
    listStyle: 'none',
    padding: 0,
  },
};
