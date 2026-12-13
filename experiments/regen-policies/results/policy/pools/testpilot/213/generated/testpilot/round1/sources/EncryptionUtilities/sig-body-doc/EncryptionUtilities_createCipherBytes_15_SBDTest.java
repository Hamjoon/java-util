package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#createCipherBytes(String, int)}.
 */
public class EncryptionUtilities_createCipherBytes_15_SBDTest {

    @Test
    public void testCreateCipherBytes() {
        // Arrange
        String password = "password";
        int bitsNeeded = 128; // typical AES‑128 key size

        // The MD5 hash of "password" (in hex) is:
        // 5f4dcc3b5aa765d61d8327deb882cf99
        // The method takes the first bitsNeeded/8 characters of that string.
        // bitsNeeded/8 = 16, so expected substring = "5f4dcc3b5aa765d6"
        String expectedHexSubstring = "5f4dcc3b5aa765d6";
        byte[] expectedBytes = expectedHexSubstring.getBytes(StandardCharsets.UTF_8);

        // Act
        byte[] actual = EncryptionUtilities.createCipherBytes(password, bitsNeeded);

        // Assert
        assertNotNull("Result should not be null", actual);
        assertEquals("Result length should be bitsNeeded/8", bitsNeeded / 8, actual.length);
        assertArrayEquals("Result bytes should match expected UTF‑8 bytes of the MD5 substring",
                expectedBytes, actual);
    }
}
