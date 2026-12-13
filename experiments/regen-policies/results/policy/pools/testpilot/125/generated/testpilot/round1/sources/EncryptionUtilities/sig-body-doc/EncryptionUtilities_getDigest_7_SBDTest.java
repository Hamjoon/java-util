package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import java.security.MessageDigest;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class EncryptionUtilities_getDigest_7_SBDTest {

    @Test
    public void testGetDigest() {
        // Valid algorithm should return a non‑null MessageDigest with the correct algorithm name
        MessageDigest md = EncryptionUtilities.getDigest("SHA-256");
        assertNotNull("MessageDigest should not be null for a valid algorithm", md);
        assertEquals("Algorithm name should match the requested one", "SHA-256", md.getAlgorithm());

        // Invalid algorithm should throw IllegalArgumentException containing the bad name
        try {
            EncryptionUtilities.getDigest("THIS-ALGO-DOES-NOT-EXIST");
            fail("Expected IllegalArgumentException for an unknown algorithm");
        } catch (IllegalArgumentException e) {
            assertThat("Exception message should contain the invalid algorithm name",
                       e.getMessage(), Matchers.containsString("THIS-ALGO-DOES-NOT-EXIST"));
        }
    }
}
