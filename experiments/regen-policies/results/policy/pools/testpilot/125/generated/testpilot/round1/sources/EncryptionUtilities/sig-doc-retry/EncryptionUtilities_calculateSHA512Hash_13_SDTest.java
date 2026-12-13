package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#calculateSHA512Hash(byte[])}.
 */
public class EncryptionUtilities_calculateSHA512Hash_13_SDTest {

    @Test
    public void testCalculateSHA512Hash() throws Exception {
        // 1. Null input should return null
        assertNull("Hash of null should be null", EncryptionUtilities.calculateSHA512Hash(null));

        // 2. Empty byte array – compare with the known SHA‑512 of an empty input
        byte[] empty = new byte[0];
        String expectedEmptyHash = "cf83e1357eefb8bdf1542850d66d8007d620e4050b5715dc83f4a921d36ce9ce"
                                 + "47d0d13c5d85f2b0ff8318d2877eec2f63b931bd47417a81a538327af927da3e";
        String actualEmptyHash = EncryptionUtilities.calculateSHA512Hash(empty);
        // EncryptionUtilities may return upper‑case hex; normalize to lower‑case for comparison
        assertEquals("Hash of empty array does not match expected value",
                     expectedEmptyHash,
                     actualEmptyHash == null ? null : actualEmptyHash.toLowerCase());

        // 3. Non‑empty input – compute expected hash using JDK MessageDigest and compare
        byte[] data = "hello".getBytes(StandardCharsets.UTF_8);
        MessageDigest md = MessageDigest.getInstance("SHA-512");
        byte[] digest = md.digest(data);
        String expectedHash = bytesToHex(digest); // lower‑case

        String actualHash = EncryptionUtilities.calculateSHA512Hash(data);
        assertEquals("Hash of \"hello\" does not match JDK calculation",
                     expectedHash,
                     actualHash == null ? null : actualHash.toLowerCase());

        // 4. Verify the returned string length is exactly 128 characters (512 bits in hex)
        assertEquals("SHA‑512 hash length should be 128 hex characters", 128, actualHash.length());
    }

    // Helper to convert a byte array to a lower‑case hexadecimal string
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
