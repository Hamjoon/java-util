package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.security.MessageDigest;

public class EncryptionUtilities_getDigest_7_SBTest {

    @Test
    public void testGetDigest() {
        // Valid algorithm should return a non‑null MessageDigest with the correct algorithm name
        MessageDigest md = EncryptionUtilities.getDigest("SHA-256");
        assertNotNull("MessageDigest should not be null for a valid algorithm", md);
        assertEquals("SHA-256", md.getAlgorithm());

        // Invalid algorithm should throw IllegalArgumentException with the expected message
        try {
            EncryptionUtilities.getDigest("NO-SUCH-ALG");
            fail("Expected IllegalArgumentException for an unknown algorithm");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("The requested MessageDigest (NO-SUCH-ALG) does not exist"));
        }
    }
}
