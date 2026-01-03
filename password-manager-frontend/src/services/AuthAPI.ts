const API_BASE_URL = import.meta.env.VITE_API_URL || '/api';

export class AuthAPI {
  
  async register(data: {
    email: string;
    salt: string;
    verifier: string;
    publicKey: string;
    encryptedPrivateKey: number[];
  }) {
    const response = await fetch(`${API_BASE_URL}/auth/register`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data)
    });
    
    if (!response.ok) {
      throw new Error('Registration failed');
    }
    
    return response.json();
  }

  async getLoginChallenge(email: string) {
    const response = await fetch(`${API_BASE_URL}/auth/login/challenge`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email })
    });
    
    if (!response.ok) {
      throw new Error('Failed to get login challenge');
    }
    
    return response.json();
  }

  async verifyLogin(data: {
    sessionId: string;
    email: string;
    clientPublicEphemeral: string;
    clientProof: string;
  }) {
    const response = await fetch(`${API_BASE_URL}/auth/login/verify`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      credentials: 'include',
      body: JSON.stringify(data)
    });
    
    if (!response.ok) {
      throw new Error('Login failed');
    }
    
    return response.json();
  }

  async refreshToken() {
    const response = await fetch(`${API_BASE_URL}/auth/refresh`, {
      method: 'POST',
      credentials: 'include'
    });
    
    if (!response.ok) {
      throw new Error('Token refresh failed');
    }
    
    return response.json();
  }
}
