export interface User {
  id: number;
  email: string;
}

export interface Keyset {
  id: number;
  publicKey: string;
  encryptedPrivateKey: Uint8Array;
  encryptedMPKey: Uint8Array;
  isPrimary: boolean;
}

export interface Vault {
  id: number;
  name: string;
  type: VaultType;
  encryptedData: Uint8Array;
  permission: VaultPermission;
  encryptedVaultKey?: Uint8Array;
  modifiedAt: string;
}

export enum VaultType {
  PRIVATE = 'PRIVATE',
  TEAM_READ_ONLY = 'TEAM_READ_ONLY',
  TEAM_READ_WRITE = 'TEAM_READ_WRITE',
  SHARED = 'SHARED'
}

export enum VaultPermission {
  OWNER = 'OWNER',
  READ_ONLY = 'READ_ONLY',
  READ_WRITE = 'READ_WRITE'
}

export interface PasswordEntry {
  id: string;
  website: string;
  username: string;
  password: string;
  notes?: string;
  createdAt: string;
  modifiedAt: string;
  tags?: string[];
}

export interface DecryptedVault extends Vault {
  entries: PasswordEntry[];
}
