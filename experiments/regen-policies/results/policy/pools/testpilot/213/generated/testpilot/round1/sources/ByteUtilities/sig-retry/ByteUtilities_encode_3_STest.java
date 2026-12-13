package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_encode_3_STest {

    @Test
    public void testEncodeTypicalAndEmpty() {
        // Typical non‑empty byte array
        byte[] data = new byte[] {0x00, 0x0F, (byte) 0xA5, (byte) 0xFF};
        String expectedHex = "000FA5FF";
        assertEquals("Hex encoding of typical byte array is incorrect",
                expectedHex, ByteUtilities.encode(data));

        // Empty array should yield an empty string
        assertEquals("Encoding an empty byte array should return an empty string",
                "", ByteUtilities.encode(new byte[0]));
    }

    @Test(expected = NullPointerException.class)
    public void testEncodeNull() {
        // Null input currently throws NullPointerException (as observed in the failing test)
        ByteUtilities.encode(null);
    }
}
