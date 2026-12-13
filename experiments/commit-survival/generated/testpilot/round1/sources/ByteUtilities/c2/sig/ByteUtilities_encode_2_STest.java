package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ByteUtilities_encode_2_STest {

    @Test
    public void testEncode() {
        // Test a typical non‑empty byte array
        byte[] data = new byte[] { 0x00, 0x01, 0x7F, (byte) 0x80, (byte) 0xFF };
        String encoded = ByteUtilities.encode(data);
        // Expected hex representation (uppercase, two characters per byte)
        assertEquals("00017F80FF", encoded);
        // Length should be exactly two characters per input byte
        assertThat(encoded.length(), Matchers.is(data.length * 2));

        // Test an empty array – should produce an empty string
        assertEquals("", ByteUtilities.encode(new byte[0]));
    }
}
