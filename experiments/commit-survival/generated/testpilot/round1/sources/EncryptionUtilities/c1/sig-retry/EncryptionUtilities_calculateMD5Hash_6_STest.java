package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link EncryptionUtilities#calculateMD5Hash(byte[])}.
 */
public class EncryptionUtilities_calculateMD5Hash_6_STest {

    @Test
    public void testCalculateMD5Hash() {
        // Arrange: an empty byte array – its MD5 hash is a well‑known constant.
        byte[] empty = new byte[0];

        // Act: calculate the MD5 hash using the utility method.
        String actualHash = EncryptionUtilities.calculateMD5Hash(empty);

        // Assert: the hash matches the expected value (case‑insensitive).
        String expectedHash = "d41d8cd98f00b204e9800998ecf8427e";

        // JUnit's assertEquals – compare after normalising to lower‑case.
        assertEquals("MD5 hash of an empty byte array should match the known value (case‑insensitive)",
                     expectedHash, actualHash.toLowerCase());

        // Hamcrest matcher – also case‑insensitive for demonstration.
        assertThat(actualHash, Matchers.equalToIgnoringCase(expectedHash));
    }
}
