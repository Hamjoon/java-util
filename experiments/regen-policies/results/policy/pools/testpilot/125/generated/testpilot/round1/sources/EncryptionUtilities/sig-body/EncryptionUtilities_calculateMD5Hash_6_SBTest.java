package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#calculateMD5Hash(byte[])}.
 */
public class EncryptionUtilities_calculateMD5Hash_6_SBTest {

    @Test
    public void testCalculateMD5Hash() {
        // Test MD5 of an empty byte array
        byte[] empty = new byte[0];
        String emptyHash = EncryptionUtilities.calculateMD5Hash(empty);
        assertEquals("d41d8cd98f00b204e9800998ecf8427e", emptyHash);

        // Test MD5 of the string "hello"
        byte[] hello = "hello".getBytes(StandardCharsets.UTF_8);
        String helloHash = EncryptionUtilities.calculateMD5Hash(hello);
        assertEquals("5d41402abc4b2a76b9719d911017c592", helloHash);
    }
}
