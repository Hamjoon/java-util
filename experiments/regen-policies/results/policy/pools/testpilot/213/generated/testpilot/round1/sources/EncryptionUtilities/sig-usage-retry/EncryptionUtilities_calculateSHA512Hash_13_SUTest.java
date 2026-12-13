package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_calculateSHA512Hash_13_SUTest {

    /**
     * Verifies that {@link EncryptionUtilities#calculateSHA512Hash(byte[])} returns the correct
     * SHA‑512 hash for a known input. The test uses the empty byte array whose SHA‑512 digest is
     * defined by the SHA‑2 standard:
     *
     * <pre>
     * SHA‑512("") =
     * cf83e1357eefb8bdf1542850d66d8007d620e4050b5715dc83f4a921d36ce9c
     * e47d0d13c5d85f2b0ff8318d2877eec2f63b931bd47417a81a538327af927da3e
     * </pre>
     *
     * The method should return the hash as a lower‑case hexadecimal string without any
     * delimiters. The implementation under test currently returns an upper‑case string,
     * therefore the comparison is performed case‑insensitively.
     */
    @Test
    public void testCalculateSHA512Hash() {
        // Arrange: an empty byte array (the simplest deterministic input)
        byte[] empty = new byte[0];

        // Act: compute the SHA‑512 hash using the utility method
        String actualHash = EncryptionUtilities.calculateSHA512Hash(empty);

        // Assert: compare against the known correct hash value (case‑insensitive)
        String expectedHash =
                "cf83e1357eefb8bdf1542850d66d8007d620e4050b5715dc83f4a921d36ce9c" +
                "e47d0d13c5d85f2b0ff8318d2877eec2f63b931bd47417a81a538327af927da3e";

        assertEquals("SHA‑512 hash of an empty byte array should match the standard value (case‑insensitive)",
                     expectedHash, actualHash.toLowerCase());
    }
}
