package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StringUtilities_encode_17_SDTest {

    @Test
    public void testEncode() {
        // Typical byte array – verify hex conversion (case‑insensitive)
        byte[] data = new byte[] {0x00, 0x0F, (byte)0xA5, (byte)0xFF};
        String result = StringUtilities.encode(data);
        assertThat("Hex encoding of typical byte array is incorrect",
                result, Matchers.equalToIgnoringCase("000fa5ff"));

        // Empty array – should produce an empty string, not null
        byte[] empty = new byte[0];
        String emptyResult = StringUtilities.encode(empty);
        assertEquals("Encoding an empty byte array should return an empty string",
                "", emptyResult);
    }
}
