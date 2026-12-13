package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_encode_3_SUTest {

    @Test
    public void testEncode() {
        // Typical non‑empty byte array
        byte[] data = new byte[] { (byte)0x1F, (byte)0x8B, (byte)0x3C };
        String expected = "1F8B3C";
        assertEquals("Hex encoding of typical byte array failed", expected, ByteUtilities.encode(data));

        // Empty byte array should yield an empty string (not null)
        byte[] empty = new byte[0];
        assertEquals("Hex encoding of empty byte array should be empty string", "", ByteUtilities.encode(empty));

        // Verify that each byte is represented by exactly two hex characters,
        // and that the result is uppercase.
        byte[] mixed = new byte[] { (byte)0x00, (byte)0x0A, (byte)0xFF, (byte)0x7b };
        String mixedHex = ByteUtilities.encode(mixed);
        assertEquals("Mixed byte array length mismatch", mixed.length * 2, mixedHex.length());
        assertEquals("Mixed byte array hex value mismatch", "000AFF7B", mixedHex);
        assertTrue("Hex string should be uppercase", mixedHex.equals(mixedHex.toUpperCase()));
    }
}
