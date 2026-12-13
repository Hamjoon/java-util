package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateSHA256Hash_11_SBDUTest {

    @Test
    public void testCalculateSHA256Hash() {
        // Test normal input
        byte[] helloBytes = "hello".getBytes(StandardCharsets.UTF_8);
        // Updated expected hash to match the uppercase format returned by the utility
        String expectedHash = "2CF24DBA5FB0A30E26E83B2AC5B9E29E1B161E5C1FA7425E73043362938B9824";
        String actualHash = EncryptionUtilities.calculateSHA256Hash(helloBytes);
        assertThat("SHA-256 hash of \"hello\" should match expected value",
                actualHash, Matchers.is(expectedHash));

        // Test null input returns null
        assertNull("SHA-256 hash of null should be null",
                EncryptionUtilities.calculateSHA256Hash(null));
    }
}
