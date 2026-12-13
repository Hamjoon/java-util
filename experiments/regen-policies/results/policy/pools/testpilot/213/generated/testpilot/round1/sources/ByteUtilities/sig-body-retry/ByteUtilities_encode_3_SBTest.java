package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_encode_3_SBTest {

    @Test
    public void testEncode() {
        // Empty array should produce an empty string
        assertEquals("", ByteUtilities.encode(new byte[0]));

        // Single byte values
        assertEquals("00", ByteUtilities.encode(new byte[]{0x00}));
        assertEquals("FF", ByteUtilities.encode(new byte[]{(byte) 0xFF}));

        // Multiple bytes, including values that require both high and low nibbles
        byte[] mixed = new byte[]{0x01, 0x23, (byte) 0xAB, (byte) 0xCD, (byte) 0xEF};
        assertEquals("0123ABCDEF", ByteUtilities.encode(mixed));

        // Negative byte values (Java bytes are signed, but encode treats them as unsigned)
        byte[] negatives = new byte[]{(byte) -1, (byte) -128};
        assertEquals("FF80", ByteUtilities.encode(negatives));
    }
}
