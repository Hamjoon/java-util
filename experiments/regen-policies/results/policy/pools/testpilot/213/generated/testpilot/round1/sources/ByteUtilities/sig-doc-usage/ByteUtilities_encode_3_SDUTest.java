package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_encode_3_SDUTest {

    @Test
    public void testEncode() {
        // Typical case – positive byte values
        byte[] data = new byte[]{ (byte)0x1F, (byte)0x8B, (byte)0x3C };
        String hex = ByteUtilities.encode(data);
        assertEquals("1F8B3C", hex);

        // Edge case – empty array should produce an empty string
        byte[] empty = new byte[0];
        String emptyHex = ByteUtilities.encode(empty);
        assertEquals("", emptyHex);

        // Edge case – bytes with the high‑bit set (negative values in Java)
        byte[] signed = new byte[]{ (byte)0xFF, (byte)0x00, (byte)0xAB };
        String signedHex = ByteUtilities.encode(signed);
        assertEquals("FF00AB", signedHex);
    }
}
