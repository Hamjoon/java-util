package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import java.security.MessageDigest;
import static org.junit.Assert.*;

public class EncryptionUtilities_getSHA256Digest_12_SDTest {

    @Test
    public void testGetSHA256Digest() {
        // Obtain the MessageDigest instance
        MessageDigest md1 = EncryptionUtilities.getSHA256Digest();

        // Verify that the instance is not null
        assertNotNull("The returned MessageDigest should not be null", md1);

        // Verify that the algorithm is SHA-256
        assertEquals("The MessageDigest algorithm should be SHA-256", "SHA-256", md1.getAlgorithm());

        // Verify that a second call returns a new, independent instance
        MessageDigest md2 = EncryptionUtilities.getSHA256Digest();
        assertNotNull("The second MessageDigest should not be null", md2);
        assertEquals("The second MessageDigest algorithm should also be SHA-256", "SHA-256", md2.getAlgorithm());
        assertNotSame("Two calls should return distinct MessageDigest objects", md1, md2);
    }
}
