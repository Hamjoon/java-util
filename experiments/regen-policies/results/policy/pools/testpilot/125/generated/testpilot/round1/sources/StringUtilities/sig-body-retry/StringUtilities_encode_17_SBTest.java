package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_encode_17_SBTest {

    @Test
    public void testEncode() {
        // Typical byte array – verify hex conversion (upper‑case, as StringUtilities.encode returns upper‑case)
        byte[] data = new byte[] {0x00, 0x0F, 0x10, (byte)0xFF};
        String expected = "000F10FF";
        assertEquals("Encoding of typical byte array failed", expected, StringUtilities.encode(data));

        // Empty array – should produce an empty string
        assertEquals("Encoding of empty array should be empty string", "", StringUtilities.encode(new byte[0]));

        // Null input – should throw NullPointerException
        try {
            StringUtilities.encode(null);
            fail("Expected NullPointerException when encoding a null byte array");
        } catch (NullPointerException ignored) {
            // Expected exception
        }
    }
}
