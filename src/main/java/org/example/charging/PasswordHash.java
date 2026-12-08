package org.example.charging;


import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Stores a salted PBKDF2 hash instead of the model's plaintext password. */
final class PasswordHash {
    private final byte[] salt = new byte[16];
    private final byte[] hash;

    PasswordHash(String password) {
        if (password == null || password.isBlank()) throw new IllegalArgumentException("Password is required");
        new SecureRandom().nextBytes(salt);
        hash = derive(password);
    }

    private byte[] derive(String password) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 120_000, 256);
        try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); }
        catch (GeneralSecurityException ex) { throw new IllegalStateException("Password hashing unavailable", ex); }
        finally { spec.clearPassword(); }
    }
}
