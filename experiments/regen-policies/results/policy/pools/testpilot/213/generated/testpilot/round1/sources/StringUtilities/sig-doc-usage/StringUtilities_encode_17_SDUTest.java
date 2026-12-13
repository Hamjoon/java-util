package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_encode_17_SDUTest {

    @Test
    public void testEncode() {
        // Typical case – mixed positive bytes
        byte[] data = new byte[] {(byte)0x1F, (byte)0x8B, (byte)0x3C};
        String hex = StringUtilities.encode(data);
        assertEquals("1F8B3C", hex);

        // Edge case – empty array should yield an empty string
        assertEquals("", StringUtilities.encode(new byte[0]));

        // Edge case – bytes with the high‑bit set (negative values in Java)
        byte[] dataWithNegatives = new byte[] {(byte)0xFF, (byte)0x00, (byte)0xAB};
        String hexNeg = StringUtilities.encode(dataWithNegatives);
        assertEquals("FF00AB", hexNeg);
    }
}
