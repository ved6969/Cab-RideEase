package com.rideease.util;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Profile format v2 uses PBKDF2-HMAC-SHA256 with a fresh salt per account. */
public final class PasswordHash {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int ITERATIONS = 600_000;
    private static final int SALT_BYTES = 16;
    private static final int HASH_BYTES = 32;
    public static final int ENCODED_BYTES = SALT_BYTES + HASH_BYTES;

    private final byte[] salt;
    private final byte[] hash;

    private PasswordHash(byte[] salt, byte[] hash) {
        this.salt = salt;
        this.hash = hash;
    }

    public static PasswordHash create(char[] password) {
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        return new PasswordHash(salt, derive(password, salt));
    }

    public boolean matches(char[] password) {
        byte[] candidate = derive(password, salt);
        try {
            return MessageDigest.isEqual(hash, candidate);
        } finally {
            Arrays.fill(candidate, (byte) 0);
        }
    }

    public byte[] encode() {
        byte[] encoded = Arrays.copyOf(salt, ENCODED_BYTES);
        System.arraycopy(hash, 0, encoded, SALT_BYTES, HASH_BYTES);
        return encoded;
    }

    public static PasswordHash decode(byte[] encoded) {
        if (encoded.length != ENCODED_BYTES) {
            throw new IllegalArgumentException("Incomplete credential.");
        }
        return new PasswordHash(Arrays.copyOf(encoded, SALT_BYTES),
                Arrays.copyOfRange(encoded, SALT_BYTES, ENCODED_BYTES));
    }

    private static byte[] derive(char[] password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, HASH_BYTES * 8);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Password hashing is unavailable.", ex);
        } finally {
            spec.clearPassword();
        }
    }
}
