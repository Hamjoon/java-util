package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_calculateSHA1Hash_9_SBTest {

    @Test
    public void testCalculateSHA1Hash() {
        // Known SHA‑1 hash for the UTF‑8 bytes of "hello world"
        // EncryptionUtilities returns the hash in upper‑case hexadecimal,
        // so the expected value must also be upper‑case.
        final String expected = "2AAE6C35C94FCFB415DBE95F408B9CE91EE846ED";

        byte[] input = "hello world".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        String actual = EncryptionUtilities.calculateSHA1Hash(input);

        // Verify the hash matches the expected value
        assertEquals("SHA‑1 hash should match the known value", expected, actual);

        // Verify deterministic behavior: calling the method again yields the same result
        String secondCall = EncryptionUtilities.calculateSHA1Hash(input);
        assertEquals("SHA‑1 hash should be deterministic", actual, secondCall);
    }
}
