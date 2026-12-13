package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_encode_2_SBTest {

    @Test
    public void testEncode() {
        // Empty input should produce an empty string
        byte[] empty = new byte[0];
        assertEquals("Empty array should encode to empty string", "", ByteUtilities.encode(empty));

        // Verify correct hex encoding for a variety of byte values,
        // including values that require sign‑extension when stored in a signed byte.
        byte[] data = new byte[] {
                0x00,               // 0  -> "00"
                0x0F,               // 15 -> "0F"
                0x10,               // 16 -> "10"
                (byte) 0xAB,       // -85 -> "AB"
                (byte) 0xFF        // -1  -> "FF"
        };
        // ByteUtilities.encode returns upper‑case hex characters, so the expected string must match that.
        String expected = "000F10ABFF";
        assertEquals("Byte array should be encoded as upper‑case hex string", expected, ByteUtilities.encode(data));
    }
}
