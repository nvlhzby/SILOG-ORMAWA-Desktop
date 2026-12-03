package com.mycompany.silog.ormawa.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Utilitas hashing dan verifikasi kata sandi menggunakan SHA-256 (KNF-01).
 */
public final class PasswordUtil {

    private PasswordUtil() {
    }

    /**
     * Menghasilkan representasi heksadesimal 64-karakter dari hash SHA-256.
     */
    public static String hashSha256(String plainPassword) {
        if (plainPassword == null) {
            throw new IllegalArgumentException("Kata sandi tidak boleh null.");
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedHash = digest.digest(plainPassword.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder(encodedHash.length * 2);
            for (byte b : encodedHash) {
                hexString.append(String.format("%02x", b));
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("Algoritma SHA-256 tidak tersedia pada JVM ini.", ex);
        }
    }

    /**
     * Membandingkan kata sandi mentah dengan hash tersimpan secara constant-time.
     */
    public static boolean verifyPassword(String plainPassword, String storedHash) {
        if (plainPassword == null || storedHash == null || storedHash.isBlank()) {
            return false;
        }
        String computedHash = hashSha256(plainPassword);
        return MessageDigest.isEqual(
                computedHash.toLowerCase().getBytes(StandardCharsets.UTF_8),
                storedHash.trim().toLowerCase().getBytes(StandardCharsets.UTF_8));
    }
}
