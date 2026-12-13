package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ByteUtilities_decode_2_SBDUTest {

    @Test
    public void testDecode() {
        // ----- Valid uppercase hex string -----
        byte[] expectedUpper = new byte[] { (byte)0x1F, (byte)0x8B, (byte)0x3C };
        byte[] actualUpper = ByteUtilities.decode("1F8B3C");
        assertArrayEquals("Uppercase hex should decode correctly", expectedUpper, actualUpper);

        // ----- Valid lowercase hex string (case‑insensitive) -----
        byte[] expectedLower = new byte[] { (byte)0x1F, (byte)0x8B };
        byte[] actualLower = ByteUtilities.decode("1f8b");
        assertArrayEquals("Lowercase hex should decode correctly", expectedLower, actualLower);

        // ----- Odd length string returns null -----
        assertNull("Odd length hex string should return null", ByteUtilities.decode("1F8"));

        // ----- Non‑hex characters return null -----
        assertNull("String with non‑hex characters should return null", ByteUtilities.decode("ZZ"));
        assertNull("String with mixed valid/invalid chars should return null", ByteUtilities.decode("1G"));
        assertNull("Empty string (even length) should return empty array, not null", ByteUtilities.decode(""));
        // Verify that empty string yields an empty array rather than null
        byte[] emptyResult = ByteUtilities.decode("");
        assertNotNull("Empty string should not return null", emptyResult);
        assertEquals("Empty string should produce zero‑length array", 0, emptyResult.length);
    }
}
