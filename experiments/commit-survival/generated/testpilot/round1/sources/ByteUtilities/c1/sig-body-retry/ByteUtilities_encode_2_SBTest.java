package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_encode_2_SBTest {

    @Test
    public void testEncode() {
        // Normal case – a mixture of low, high and negative values
        byte[] mixed = new byte[]{
                0x00, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07,
                0x00, (byte)0x0A, (byte)0x0B, (byte)0x0C,
                (byte)0x0D, (byte)0x0E, (byte)0x0F, (byte)0xFF
        };
        // ByteUtilities.encode returns upper‑case hex characters
        String expectedMixed = "0001020304050607000A0B0C0D0E0FFF";
        assertEquals("Hex encoding of mixed byte array is incorrect",
                expectedMixed, ByteUtilities.encode(mixed));

        // Empty array should yield an empty string
        assertEquals("Encoding an empty array should return an empty string",
                "", ByteUtilities.encode(new byte[0]));

        // Null argument should throw NullPointerException
        try {
            ByteUtilities.encode(null);
            fail("Expected NullPointerException when encoding a null byte array");
        } catch (NullPointerException ignored) {
            // Expected exception
        }
    }
}
