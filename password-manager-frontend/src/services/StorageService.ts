import { openDB, DBSchema, IDBPDatabase } from 'idb';

interface PasswordManagerDB extends DBSchema {
  keys: {
    key: string;
    value: {
      encrypted: Uint8Array;
      iv: Uint8Array;
      timestamp: number;
    };
  };
}

export class StorageService {
  private dbName = 'password-manager';
  private dbVersion = 1;

  async openDB(): Promise<IDBPDatabase<PasswordManagerDB>> {
    return openDB<PasswordManagerDB>(this.dbName, this.dbVersion, {
      upgrade(db) {
        if (!db.objectStoreNames.contains('keys')) {
          db.createObjectStore('keys');
        }
      },
    });
  }

  async storeSecretKey(secretKey: Uint8Array): Promise<void> {
    const deviceKey = await this.getDeriveDeviceKey();
    const iv = crypto.getRandomValues(new Uint8Array(12));
    
    const encrypted = await crypto.subtle.encrypt(
      { name: 'AES-GCM', iv },
      deviceKey,
      secretKey
    );

    const db = await this.openDB();
    await db.put('keys', {
      encrypted: new Uint8Array(encrypted),
      iv,
      timestamp: Date.now()
    }, 'secret_key');
  }

  async retrieveSecretKey(): Promise<Uint8Array> {
    const db = await this.openDB();
    const stored = await db.get('keys', 'secret_key');

    if (!stored) {
      throw new Error('Secret key not found. Please sign up again.');
    }

    const deviceKey = await this.getDeriveDeviceKey();
    
    const decrypted = await crypto.subtle.decrypt(
      { name: 'AES-GCM', iv: stored.iv },
      deviceKey,
      stored.encrypted
    );

    return new Uint8Array(decrypted);
  }

  async hasSecretKey(): Promise<boolean> {
    const db = await this.openDB();
    const stored = await db.get('keys', 'secret_key');
    return !!stored;
  }

  async clearAll(): Promise<void> {
    const db = await this.openDB();
    await db.clear('keys');
  }

  private async getDeriveDeviceKey(): Promise<CryptoKey> {
    const deviceSalt = await this.getOrCreateDeviceSalt();

    const baseKey = await crypto.subtle.importKey(
      'raw',
      deviceSalt,
      'PBKDF2',
      false,
      ['deriveBits', 'deriveKey']
    );

    return await crypto.subtle.deriveKey(
      {
        name: 'PBKDF2',
        salt: new TextEncoder().encode('device-specific-salt'),
        iterations: 100000,
        hash: 'SHA-256'
      },
      baseKey,
      { name: 'AES-GCM', length: 256 },
      false,
      ['encrypt', 'decrypt']
    );
  }

  private async getOrCreateDeviceSalt(): Promise<Uint8Array> {
    const db = await this.openDB();
    const stored = await db.get('keys', 'device_salt');

    if (stored) {
      return stored.encrypted;
    }

    const salt = crypto.getRandomValues(new Uint8Array(32));
    await db.put('keys', {
      encrypted: salt,
      iv: new Uint8Array(0),
      timestamp: Date.now()
    }, 'device_salt');

    return salt;
  }
}
