package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class EncryptionUtilities_encrypt_20_SBTest {

    @Test
    public void testEncrypt_nullKey_throwsIllegalStateException() {
        try {
            EncryptionUtilities.encrypt(null, "some content");
            fail("Expected IllegalStateException to be thrown");
        } catch (IllegalStateException e) {
            // Verify the exception message indicates an encryption error
            assertThat(e.getMessage(), Matchers.containsString("Error occurred encrypting data"));
            // The original cause should not be null (e.g., NullPointerException from the cipher creation)
            assertNotNull("Cause should be present", e.getCause());
        }
    }
}
