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
        String expectedHash = "2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824";
        String actualHash = EncryptionUtilities.calculateSHA256Hash(helloBytes);
        assertThat("SHA-256 hash of \"hello\" should match expected value", actualHash, Matchers.is(expectedHash));

        // Test null input returns null
        assertNull("SHA-256 hash of null should be null", EncryptionUtilities.calculateSHA256Hash(null));
    }
}
