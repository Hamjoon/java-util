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
public class EncryptionUtilities_getDigest_7_SBTest {

    @Test
    public void testGetDigest() {
        // ----- Positive case: a known algorithm should return a non‑null MessageDigest -----
        MessageDigest md = EncryptionUtilities.getDigest("SHA-256");
        assertNotNull("MessageDigest for SHA-256 should not be null", md);
        // The algorithm name returned by MessageDigest should match the requested one (case‑insensitive)
        assertThat(md.getAlgorithm(), Matchers.equalToIgnoringCase("SHA-256"));

        // ----- Negative case: an unknown algorithm should cause IllegalArgumentException -----
        try {
            EncryptionUtilities.getDigest("THIS-ALGORITHM-DOES-NOT-EXIST");
            fail("Expected IllegalArgumentException for an unknown algorithm");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message contains the name of the bad algorithm
            assertThat(e.getMessage(), Matchers.containsString("THIS-ALGORITHM-DOES-NOT-EXIST"));
        }
    }
}
