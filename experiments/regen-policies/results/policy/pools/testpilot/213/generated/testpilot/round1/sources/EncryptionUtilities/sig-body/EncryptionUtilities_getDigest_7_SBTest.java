package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;

public class EncryptionUtilities_getDigest_7_SBTest {

    @Test
    public void testGetDigest() {
        // Valid algorithm should return a non‑null MessageDigest with the correct algorithm name
        MessageDigest md = EncryptionUtilities.getDigest("SHA-256");
        assertNotNull("MessageDigest should not be null for a valid algorithm", md);
        assertEquals("Algorithm name should match the requested one", "SHA-256", md.getAlgorithm());

        // Invalid algorithm should result in an IllegalArgumentException
        try {
            EncryptionUtilities.getDigest("THIS-ALGORITHM-DOES-NOT-EXIST");
            fail("Expected IllegalArgumentException for an unknown algorithm");
        } catch (IllegalArgumentException e) {
            // Verify the exception message contains the requested algorithm name
            assertTrue("Exception message should contain the invalid algorithm name",
                    e.getMessage().contains("THIS-ALGORITHM-DOES-NOT-EXIST"));
        }
    }
}
