package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Tests for {@link EncryptionUtilities#calculateHash(MessageDigest, byte[])}.
 */
public class EncryptionUtilities_calculateHash_24_STest {

    @Test
    public void testCalculateHash() throws NoSuchAlgorithmException {
        // Arrange: known input and its SHA‑256 hash (hex string)
        byte[] input = "abc".getBytes(StandardCharsets.UTF_8);
        String expectedSha256 = "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad";

        // Act: use the utility method
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        String actual = EncryptionUtilities.calculateHash(md, input);

        // Assert: the returned hash matches the known value
        assertEquals("Hash should match the known SHA‑256 value for \"abc\"", expectedSha256, actual);
    }
}
