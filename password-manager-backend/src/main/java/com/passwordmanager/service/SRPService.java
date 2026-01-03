package com.passwordmanager.service;

import lombok.Data;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.concurrent.TimeUnit;

@Service
public class SRPService {
    
    // RFC 5054 2048-bit prime
    private static final BigInteger N = new BigInteger(
        "FFFFFFFFFFFFFFFFC90FDAA22168C234C4C6628B80DC1CD1" +
        "29024E088A67CC74020BBEA63B139B22514A08798E3404DD" +
        "EF9519B3CD3A431B302B0A6DF25F14374FE1356D6D51C245" +
        "E485B576625E7EC6F44C42E9A637ED6B0BFF5CB6F406B7ED" +
        "EE386BFB5A899FA5AE9F24117C4B1FE649286651ECE45B3D" +
        "C2007CB8A163BF0598DA48361C55D39A69163FA8FD24CF5F" +
        "83655D23DCA3AD961C62F356208552BB9ED529077096966D" +
        "670C354E4ABC9804F1746C08CA18217C32905E462E36CE3B" +
        "E39E772C180E86039B2783A2EC07A28FB5C55DF06F4C52C9" +
        "DE2BCBF6955817183995497CEA956AE515D2261898FA0510" +
        "15728E5A8AACAA68FFFFFFFFFFFFFFFF",
        16
    );
    
    private static final BigInteger g = BigInteger.valueOf(2);
    private static final BigInteger k = BigInteger.valueOf(3);
    
    private final RedisTemplate<String, Object> redisTemplate;
    
    public SRPService(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }
    
    public SRPChallenge generateChallenge(String verifierHex, String saltHex) {
        try {
            BigInteger v = new BigInteger(verifierHex, 16);
            
            // Generate random b (server private ephemeral)
            SecureRandom random = new SecureRandom();
            BigInteger b = new BigInteger(256, random);
            
            // Compute B = kv + g^b mod N
            BigInteger gb = g.modPow(b, N);
            BigInteger kv = k.multiply(v).mod(N);
            BigInteger B = kv.add(gb).mod(N);
            
            return SRPChallenge.builder()
                .serverPrivateEphemeral(b.toString(16))
                .serverPublicEphemeral(B.toString(16))
                .verifier(verifierHex)
                .salt(saltHex)
                .build();
                
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate SRP challenge", e);
        }
    }
    
    public boolean verifyClientProof(
            SRPChallenge challenge,
            String verifierHex,
            String clientPublicEphemeralHex,
            String clientProofHex) {
        
        try {
            BigInteger A = new BigInteger(clientPublicEphemeralHex, 16);
            BigInteger B = new BigInteger(challenge.getServerPublicEphemeral(), 16);
            BigInteger b = new BigInteger(challenge.getServerPrivateEphemeral(), 16);
            BigInteger v = new BigInteger(verifierHex, 16);
            
            // Compute u = H(A | B)
            BigInteger u = computeU(A, B);
            
            // Compute server's shared secret: S = (A * v^u)^b mod N
            BigInteger vu = v.modPow(u, N);
            BigInteger base = A.multiply(vu).mod(N);
            BigInteger S = base.modPow(b, N);
            
            // Compute session key: K = H(S)
            byte[] K = sha256(S.toByteArray());
            
            // Compute expected M1 = H(A | B | K)
            String expectedM1 = computeM1(A, B, K);
            
            // Store K for server proof generation
            challenge.setSessionKey(bytesToHex(K));
            challenge.setClientPublicEphemeral(clientPublicEphemeralHex);
            
            return expectedM1.equalsIgnoreCase(clientProofHex);
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to verify SRP proof", e);
        }
    }
    
    public String generateServerProof(SRPChallenge challenge) {
        try {
            BigInteger A = new BigInteger(challenge.getClientPublicEphemeral(), 16);
            byte[] K = hexToBytes(challenge.getSessionKey());
            String M1 = computeM1(A, new BigInteger(challenge.getServerPublicEphemeral(), 16), K);
            
            // M2 = H(A | M1 | K)
            byte[] data = concat(
                A.toByteArray(),
                hexToBytes(M1),
                K
            );
            return bytesToHex(sha256(data));
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate server proof", e);
        }
    }
    
    public void storeChallenge(String sessionId, SRPChallenge challenge, long ttlSeconds) {
        redisTemplate.opsForValue().set(
            "srp:challenge:" + sessionId,
            challenge,
            ttlSeconds,
            TimeUnit.SECONDS
        );
    }
    
    public SRPChallenge getChallenge(String sessionId) {
        return (SRPChallenge) redisTemplate.opsForValue().get("srp:challenge:" + sessionId);
    }
    
    public void deleteChallenge(String sessionId) {
        redisTemplate.delete("srp:challenge:" + sessionId);
    }
    
    private BigInteger computeU(BigInteger A, BigInteger B) {
        byte[] hash = sha256(concat(A.toByteArray(), B.toByteArray()));
        return new BigInteger(1, hash);
    }
    
    private String computeM1(BigInteger A, BigInteger B, byte[] K) {
        byte[] data = concat(A.toByteArray(), B.toByteArray(), K);
        return bytesToHex(sha256(data));
    }
    
    private byte[] sha256(byte[] data) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return digest.digest(data);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    
    private byte[] concat(byte[]... arrays) {
        int totalLength = 0;
        for (byte[] array : arrays) {
            totalLength += array.length;
        }
        
        byte[] result = new byte[totalLength];
        int offset = 0;
        for (byte[] array : arrays) {
            System.arraycopy(array, 0, result, offset, array.length);
            offset += array.length;
        }
        return result;
    }
    
    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
    
    private byte[] hexToBytes(String hex) {
        int len = hex.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(hex.charAt(i), 16) << 4)
                + Character.digit(hex.charAt(i + 1), 16));
        }
        return data;
    }
    
    @Data
    @lombok.Builder
    public static class SRPChallenge {
        private String serverPrivateEphemeral;
        private String serverPublicEphemeral;
        private String verifier;
        private String salt;
        private String sessionKey;
        private String clientPublicEphemeral;
    }
}
