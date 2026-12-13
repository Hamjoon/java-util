package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_encode_2_SBTest {

    @Test
    public void testEncode() {
        // Empty array should produce an empty string
        assertEquals("", ByteUtilities.encode(new byte[0]));

        // Single‑byte cases
        assertEquals("00", ByteUtilities.encode(new byte[]{0x00}));
        assertEquals("0F", ByteUtilities.encode(new byte[]{0x0F}));
        assertEquals("FF", ByteUtilities.encode(new byte[]{(byte) 0xFF}));

        // Multiple bytes, including values that require sign‑extension handling
        byte[] mixed = new byte[]{0x12, (byte) 0xAB, 0x00, (byte) 0xCD, 0x7F};
        assertEquals("12AB00CD7F", ByteUtilities.encode(mixed));
    }
}
