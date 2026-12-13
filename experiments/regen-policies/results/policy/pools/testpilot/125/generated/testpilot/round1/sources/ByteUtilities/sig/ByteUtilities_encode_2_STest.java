package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_encode_2_STest {

    @Test
    public void testEncode() {
        // Empty array should encode to an empty string
        assertEquals("", ByteUtilities.encode(new byte[0]));

        // A known byte pattern
        byte[] original = new byte[] {0x00, 0x0F, (byte) 0xA5, (byte) 0xFF};

        // Encode the byte array
        String encoded = ByteUtilities.encode(original);
        assertNotNull("Encoded string must not be null", encoded);
        assertFalse("Encoded string must not be empty for non‑empty input", encoded.isEmpty());

        // Decode back to a byte array (ByteUtilities.decode is part of the same utility class)
        byte[] decoded = ByteUtilities.decode(encoded);
        assertArrayEquals("Decoded bytes must match the original input", original, decoded);
    }
}
