package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.security.MessageDigest;

/**
 * Tests for {@link EncryptionUtilities#getDigest(String)}.
 */
public class EncryptionUtilities_getDigest_7_SDTest {

    @Test
    public void testGetDigest() {
        // ----- valid algorithm -------------------------------------------------
        MessageDigest md = EncryptionUtilities.getDigest("SHA-256");
        assertNotNull("Digest should not be null for a valid algorithm", md);
        assertEquals("Algorithm name should match the requested one", "SHA-256", md.getAlgorithm());

        // ----- unknown algorithm ------------------------------------------------
        try {
            EncryptionUtilities.getDigest("THIS-ALGORITHM-DOES-NOT-EXIST");
            fail("Expected IllegalArgumentException for an unknown algorithm");
        } catch (IllegalArgumentException e) {
            // Expected path – verify the message mentions the problem
            assertThat(e.getMessage(), Matchers.containsString("does not exist"));
        }

        // ----- null algorithm ---------------------------------------------------
        try {
            EncryptionUtilities.getDigest(null);
            fail("Expected IllegalArgumentException for a null algorithm");
        } catch (IllegalArgumentException e) {
            // Expected – no further checks needed
        }
    }
}
