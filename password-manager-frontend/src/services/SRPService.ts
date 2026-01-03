// Simplified SRP implementation for browser
// In production, use a proper SRP library like 'secure-remote-password'

import { CryptoService } from './CryptoService';

export class SRPService {
  private cryptoService = new CryptoService();
  
  // RFC 5054 2048-bit prime (same as backend)
  private N = BigInt(
    '0xFFFFFFFFFFFFFFFFC90FDAA22168C234C4C6628B80DC1CD1' +
    '29024E088A67CC74020BBEA63B139B22514A08798E3404DD' +
    'EF9519B3CD3A431B302B0A6DF25F14374FE1356D6D51C245' +
    'E485B576625E7EC6F44C42E9A637ED6B0BFF5CB6F406B7ED' +
    'EE386BFB5A899FA5AE9F24117C4B1FE649286651ECE45B3D' +
    'C2007CB8A163BF0598DA48361C55D39A69163FA8FD24CF5F' +
    '83655D23DCA3AD961C62F356208552BB9ED529077096966D' +
    '670C354E4ABC9804F1746C08CA18217C32905E462E36CE3B' +
    'E39E772C180E86039B2783A2EC07A28FB5C55DF06F4C52C9' +
    'DE2BCBF6955817183995497CEA956AE515D2261898FA0510' +
    '15728E5A8AACAA68FFFFFFFFFFFFFFFF'
  );
  
  private g = BigInt(2);
  private k = BigInt(3);

  async generateVerifier(email: string, srpX: Uint8Array): Promise<{ salt: string; verifier: string }> {
    const salt = crypto.getRandomValues(new Uint8Array(16));
    const saltHex = this.cryptoService.bytesToHex(salt);
    
    const x = BigInt('0x' + this.cryptoService.bytesToHex(srpX));
    const v = this.modPow(this.g, x, this.N);
    
    return {
      salt: saltHex,
      verifier: v.toString(16)
    };
  }

  async computeClientProof(
    email: string,
    srpX: Uint8Array,
    salt: string,
    serverPublicEphemeralHex: string
  ): Promise<{ clientPublicEphemeral: string; clientProof: string }> {
    
    const x = BigInt('0x' + this.cryptoService.bytesToHex(srpX));
    const B = BigInt('0x' + serverPublicEphemeralHex);
    
    // Generate random a
    const aBytes = crypto.getRandomValues(new Uint8Array(32));
    const a = BigInt('0x' + this.cryptoService.bytesToHex(aBytes));
    
    // Compute A = g^a mod N
    const A = this.modPow(this.g, a, this.N);
    
    // Compute u = H(A | B)
    const u = await this.computeU(A, B);
    
    // Compute S = (B - kg^x)^(a + ux) mod N
    const gx = this.modPow(this.g, x, this.N);
    const kgx = (this.k * gx) % this.N;
    let base = (B - kgx) % this.N;
    if (base < 0n) base += this.N;
    
    const exponent = (a + u * x) % (this.N - 1n);
    const S = this.modPow(base, exponent, this.N);
    
    // Compute K = H(S)
    const K = await this.sha256(this.bigIntToBytes(S));
    
    // Compute M1 = H(A | B | K)
    const M1 = await this.computeM1(A, B, K);
    
    return {
      clientPublicEphemeral: A.toString(16),
      clientProof: this.cryptoService.bytesToHex(M1)
    };
  }

  async verifyServerProof(
    A: string,
    M1: string,
    K: Uint8Array,
    serverProofHex: string
  ): Promise<boolean> {
    const ABytes = this.hexToBytes(A);
    const M1Bytes = this.hexToBytes(M1);
    
    const data = this.concat(ABytes, M1Bytes, K);
    const M2 = await this.sha256(data);
    const M2Hex = this.cryptoService.bytesToHex(M2);
    
    return M2Hex.toLowerCase() === serverProofHex.toLowerCase();
  }

  private async computeU(A: bigint, B: bigint): Promise<bigint> {
    const data = this.concat(
      this.bigIntToBytes(A),
      this.bigIntToBytes(B)
    );
    const hash = await this.sha256(data);
    return BigInt('0x' + this.cryptoService.bytesToHex(hash));
  }

  private async computeM1(A: bigint, B: bigint, K: Uint8Array): Promise<Uint8Array> {
    const data = this.concat(
      this.bigIntToBytes(A),
      this.bigIntToBytes(B),
      K
    );
    return await this.sha256(data);
  }

  private async sha256(data: Uint8Array): Promise<Uint8Array> {
    const hash = await crypto.subtle.digest('SHA-256', data);
    return new Uint8Array(hash);
  }

  private modPow(base: bigint, exponent: bigint, modulus: bigint): bigint {
    if (modulus === 1n) return 0n;
    let result = 1n;
    base = base % modulus;
    while (exponent > 0n) {
      if (exponent % 2n === 1n) {
        result = (result * base) % modulus;
      }
      exponent = exponent / 2n;
      base = (base * base) % modulus;
    }
    return result;
  }

  private bigIntToBytes(num: bigint): Uint8Array {
    const hex = num.toString(16);
    const paddedHex = hex.length % 2 ? '0' + hex : hex;
    return this.hexToBytes(paddedHex);
  }

  private hexToBytes(hex: string): Uint8Array {
    const bytes = new Uint8Array(hex.length / 2);
    for (let i = 0; i < hex.length; i += 2) {
      bytes[i / 2] = parseInt(hex.substr(i, 2), 16);
    }
    return bytes;
  }

  private concat(...arrays: Uint8Array[]): Uint8Array {
    const totalLength = arrays.reduce((sum, arr) => sum + arr.length, 0);
    const result = new Uint8Array(totalLength);
    let offset = 0;
    for (const arr of arrays) {
      result.set(arr, offset);
      offset += arr.length;
    }
    return result;
  }
}
