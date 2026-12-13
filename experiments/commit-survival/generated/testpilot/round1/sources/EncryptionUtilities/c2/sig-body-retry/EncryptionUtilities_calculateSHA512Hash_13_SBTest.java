package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class EncryptionUtilities_calculateSHA512Hash_13_SBTest {

    @Test
    public void testCalculateSHA512Hash() {
        // Helper to convert a byte array to an UPPER‑CASE hex string (matches the utility's output)
        java.util.function.Function<byte[], String> toHex = bytes -> {
            StringBuilder sb = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) {
                sb.append(String.format("%02X", b));
            }
            return sb.toString();
        };

        // 1. Normal non‑empty input
        byte[] data = "OpenAI".getBytes(StandardCharsets.UTF_8);
        String expected = null;
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-512");
            expected = toHex.apply(md.digest(data));
        } catch (NoSuchAlgorithmException e) {
            fail("SHA‑512 algorithm not available: " + e.getMessage());
        }
        String actual = EncryptionUtilities.calculateSHA512Hash(data);
        assertEquals("SHA‑512 hash of \"OpenAI\" does not match", expected, actual);

        // 2. Empty input – should produce the well‑known SHA‑512 of an empty byte array
        byte[] empty = new byte[0];
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-512");
            expected = toHex.apply(md.digest(empty));
        } catch (NoSuchAlgorithmException e) {
            fail("SHA‑512 algorithm not available: " + e.getMessage());
        }
        actual = EncryptionUtilities.calculateSHA512Hash(empty);
        assertEquals("SHA‑512 hash of empty array does not match", expected, actual);

        // 3. Null input – the utility is expected to throw a NullPointerException
        try {
            EncryptionUtilities.calculateSHA512Hash(null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException ignored) {
            // expected path
        }
    }
}
