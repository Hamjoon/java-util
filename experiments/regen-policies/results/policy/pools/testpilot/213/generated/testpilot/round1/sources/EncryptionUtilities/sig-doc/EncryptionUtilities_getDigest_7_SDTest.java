package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import java.security.MessageDigest;

/**
 * Tests for {@link EncryptionUtilities#getDigest(String)}.
 */
public class EncryptionUtilities_getDigest_7_SDTest {

    @Test
    public void testGetDigest() {
        // Positive case: a known algorithm should return a non‑null MessageDigest with the correct name.
        MessageDigest md = EncryptionUtilities.getDigest("SHA-256");
        assertNotNull("Digest should not be null for a valid algorithm", md);
        assertThat(md.getAlgorithm(), equalToIgnoringCase("SHA-256"));

        // Negative case: an unknown algorithm must cause IllegalArgumentException.
        try {
            EncryptionUtilities.getDigest("THIS-ALGORITHM-DOES-NOT-EXIST");
            fail("Expected IllegalArgumentException for an unknown algorithm");
        } catch (IllegalArgumentException expected) {
            // Verify that the exception message mentions the unknown algorithm (optional, but helpful).
            assertThat(expected.getMessage(), containsString("THIS-ALGORITHM-DOES-NOT-EXIST"));
        }
    }
}
