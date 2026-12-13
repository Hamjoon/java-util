package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.security.MessageDigest;

public class EncryptionUtilities_getDigest_7_SBDTest {

    @Test
    public void testGetDigest() {
        // ----- Valid algorithm -------------------------------------------------
        MessageDigest md = EncryptionUtilities.getDigest("SHA-256");
        assertNotNull("MessageDigest should not be null for a valid algorithm", md);
        assertEquals("Algorithm name should match the requested one", "SHA-256", md.getAlgorithm());

        // ----- Invalid algorithm ------------------------------------------------
        try {
            EncryptionUtilities.getDigest("THIS_ALGORITHM_DOES_NOT_EXIST");
            fail("Expected IllegalArgumentException for an unknown algorithm");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message contains the problematic algorithm name
            assertThat(e.getMessage(), Matchers.containsString("THIS_ALGORITHM_DOES_NOT_EXIST"));
        }
    }
}
