package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_getSHA512Digest_14_STest {

    @Test
    public void testGetSHA512Digest() throws NoSuchAlgorithmException {
        // Obtain the digest from the utility method
        MessageDigest digestFromUtil = EncryptionUtilities.getSHA512Digest();
        assertNotNull("Digest should not be null", digestFromUtil);
        assertEquals("Algorithm should be SHA-512", "SHA-512", digestFromUtil.getAlgorithm());

        // Obtain a digest directly from the JDK for comparison
        MessageDigest digestFromJDK = MessageDigest.getInstance("SHA-512");
        assertNotNull("JDK digest should not be null", digestFromJDK);
        assertEquals("Algorithm should be SHA-512", "SHA-512", digestFromJDK.getAlgorithm());

        // Verify that the two digests are distinct objects
        assertNotSame("Utility and JDK digests should be different instances", digestFromUtil, digestFromJDK);

        // Compute a hash for a known input using both digests
        byte[] input = "test".getBytes(StandardCharsets.UTF_8);
        byte[] expected = digestFromJDK.digest(input);
        byte[] actual = digestFromUtil.digest(input);

        // The resulting byte arrays must be identical
        assertArrayEquals("SHA-512 hash produced by the utility must match JDK result", expected, actual);
    }
}
