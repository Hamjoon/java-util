package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_decode_1_STest {

    @Test
    public void testDecode() {
        // Simple hex string without separators
        String hex = "0A1b2C";
        byte[] expected = new byte[] { (byte)0x0A, (byte)0x1B, (byte)0x2C };
        assertArrayEquals("Decoding plain hex string failed", expected, ByteUtilities.decode(hex));

        // Hex string with spaces – should be ignored by the decoder
        String spacedHex = "0A 1b 2C";
        assertArrayEquals("Decoding spaced hex string failed", expected, ByteUtilities.decode(spacedHex));

        // Empty string should yield an empty byte array
        String empty = "";
        assertArrayEquals("Decoding empty string should return empty array", new byte[0], ByteUtilities.decode(empty));
    }
}
