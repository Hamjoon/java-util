package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_encode_2_SBDUTest {

    @Test
    public void testEncode() {
        // Typical case from the documentation
        byte[] data = new byte[]{0x1F, (byte) 0x8B, 0x3C};
        assertEquals("1F8B3C", ByteUtilities.encode(data));

        // Empty array should produce an empty string
        assertEquals("", ByteUtilities.encode(new byte[]{}));

        // Verify correct handling of boundary nibble values
        byte[] boundary = new byte[]{0x00, 0x0F, 0x10, (byte) 0xFF};
        assertEquals("000F10FF", ByteUtilities.encode(boundary));

        // Negative signed bytes (values > 0x7F) must be treated as unsigned
        byte[] signed = new byte[]{(byte) 0x80, (byte) 0xAB, (byte) 0xCD};
        assertEquals("80ABCD", ByteUtilities.encode(signed));

        // Null input should throw NullPointerException (consistent with typical utility behavior)
        try {
            ByteUtilities.encode(null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}
