package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ByteUtilities#encode(byte[])}.
 */
public class ByteUtilities_encode_2_SDTest {

    @Test
    public void testEncode() {
        // Empty array should produce an empty string
        assertEquals("", ByteUtilities.encode(new byte[0]));

        // Single byte values
        assertThat(ByteUtilities.encode(new byte[]{0x00}), Matchers.equalToIgnoringCase("00"));
        assertThat(ByteUtilities.encode(new byte[]{0x0F}), Matchers.equalToIgnoringCase("0f"));
        assertThat(ByteUtilities.encode(new byte[]{(byte) 0xFF}), Matchers.equalToIgnoringCase("ff"));
        assertThat(ByteUtilities.encode(new byte[]{(byte) 0x80}), Matchers.equalToIgnoringCase("80"));

        // Multiple bytes, including signed negative values
        byte[] mixed = new byte[]{0x00, 0x0F, 0x10, (byte) 0xFF, (byte) 0x80, (byte) 0x7A};
        // Expected hex string (lower‑case) – two characters per byte
        String expected = "000f10ff807a";
        assertThat(ByteUtilities.encode(mixed), Matchers.equalToIgnoringCase(expected));
    }
}
