package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateMD5Hash_6_SBDTest {

    @Test
    public void testCalculateMD5Hash() {
        // Test a known input produces the correct MD5 hex string (uppercase as returned by the utility)
        byte[] data = "hello".getBytes(StandardCharsets.UTF_8);
        String expected = "5D41402ABC4B2A76B9719D911017C592";
        String actual = EncryptionUtilities.calculateMD5Hash(data);
        assertEquals("MD5 hash of \"hello\" should match the known value", expected, actual);

        // Test that a null input returns null
        assertNull("MD5 hash of null should be null", EncryptionUtilities.calculateMD5Hash(null));
    }
}
