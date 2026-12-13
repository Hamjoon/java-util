package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#calculateSHA1Hash(byte[])}.
 */
public class EncryptionUtilities_calculateSHA1Hash_9_SBTest {

    @Test
    public void testCalculateSHA1Hash() {
        // Known test vector: SHA‑1("abc") = a9993e364706816aba3e25717850c26c9cd0d89d
        // EncryptionUtilities.calculateSHA1Hash returns the hash in upper‑case hexadecimal,
        // so we use the upper‑case representation for the expected value.
        byte[] input = "abc".getBytes(StandardCharsets.UTF_8);
        String expected = "A9993E364706816ABA3E25717850C26C9CD0D89D";

        String actual = EncryptionUtilities.calculateSHA1Hash(input);

        assertEquals("SHA‑1 hash of \"abc\" should match the known test vector", expected, actual);
    }
}
