package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarutility.util.EncryptionUtilities; // adjust if the class is in the same package
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;
import java.util.Arrays;

public class EncryptionUtilities_getSHA1Digest_10_SBTest {

    @Test
    public void testGetSHA1Digest() throws Exception {
        // Obtain the first MessageDigest instance
        MessageDigest md1 = EncryptionUtilities.getSHA1Digest();
        assertNotNull("The returned MessageDigest should not be null", md1);
        assertEquals("Algorithm should be SHA-1", "SHA-1", md1.getAlgorithm());

        // Compute SHA‑1 for a known input and verify against the expected value
        byte[] input = "test".getBytes("UTF-8");
        byte[] expected = new byte[] {
                (byte)0xa9, (byte)0x4a, (byte)0x8f, (byte)0xe5,
                (byte)0xcc, (byte)0xb1, (byte)0x9b, (byte)0xa6,
                (byte)0x1c, (byte)0x4c, (byte)0x08, (byte)0x73,
                (byte)0xd3, (byte)0x91, (byte)0xe9, (byte)0x87,
                (byte)0x98, (byte)0x2f, (byte)0xbb, (byte)0xd3
        };
        byte[] actual = md1.digest(input);
        assertTrue("SHA‑1 digest does not match expected value", Arrays.equals(expected, actual));

        // Obtain a second MessageDigest instance and ensure it is a separate object
        MessageDigest md2 = EncryptionUtilities.getSHA1Digest();
        assertNotNull("Second MessageDigest should not be null", md2);
        assertEquals("Algorithm of second instance should also be SHA-1", "SHA-1", md2.getAlgorithm());
        assertNotSame("Each call should return a new MessageDigest instance", md1, md2);

        // Verify the second instance produces the same digest
        byte[] actual2 = md2.digest(input);
        assertArrayEquals("Both digests should be identical", actual, actual2);
    }
}
