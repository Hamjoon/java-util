package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link EncryptionUtilities#decryptBytes(String, String)}.
 */
public class EncryptionUtilities_decryptBytes_23_SBTest {

    @Test
    public void testDecryptBytes() {
        // An intentionally invalid key (AES requires 16/24/32‑byte keys) combined with a
        // syntactically valid hex string. The decryption should fail and be wrapped in
        // an IllegalStateException as defined in the implementation.
        String invalidKey = "short";          // too short for AES
        String hexData   = "deadbeef";        // any hex string

        try {
            EncryptionUtilities.decryptBytes(invalidKey, hexData);
            fail("Expected IllegalStateException due to invalid key");
        } catch (IllegalStateException e) {
            // Verify that the exception message matches the implementation and that a cause is present.
            assertThat(e.getMessage(), Matchers.containsString("Error occurred decrypting data"));
            assertNotNull("Cause should be the underlying crypto exception", e.getCause());
        }
    }
}
