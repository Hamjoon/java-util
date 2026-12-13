package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class EncryptionUtilities_calculateSHA512Hash_13_SBUTest {

    @Test
    public void testCalculateSHA512Hash() throws Exception {
        // Test vector 1 – typical non‑empty input
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        String expected = toHexString(digestSHA512(data));
        String actual = EncryptionUtilities.calculateSHA512Hash(data);
        // EncryptionUtilities returns upper‑case hex; normalise both to lower‑case before comparison
        assertEquals("SHA‑512 hash should match the reference implementation",
                     expected.toLowerCase(),
                     actual.toLowerCase());

        // Test vector 2 – empty input (edge case)
        byte[] empty = new byte[0];
        String expectedEmpty = toHexString(digestSHA512(empty));
        String actualEmpty = EncryptionUtilities.calculateSHA512Hash(empty);
        assertEquals("SHA‑512 hash of empty array should match the reference implementation",
                     expectedEmpty.toLowerCase(),
                     actualEmpty.toLowerCase());
    }

    /** Helper that computes the SHA‑512 digest using the JDK MessageDigest. */
    private static byte[] digestSHA512(byte[] input) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("SHA-512");
        return md.digest(input);
    }

    /** Convert a byte array to a lower‑case hexadecimal string. */
    private static String toHexString(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
