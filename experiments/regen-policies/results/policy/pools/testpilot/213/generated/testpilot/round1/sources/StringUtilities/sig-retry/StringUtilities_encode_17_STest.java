package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_encode_17_STest {

    @Test
    public void testEncodeNormalAndEmptyArrays() {
        // Normal byte array – expected hex string (uppercase, no delimiters)
        byte[] data = new byte[] {0x00, 0x0F, (byte) 0xA5, (byte) 0xFF};
        String encoded = StringUtilities.encode(data);
        assertEquals("000FA5FF", encoded);

        // Empty array should yield an empty string
        assertEquals("", StringUtilities.encode(new byte[0]));
    }

    @Test
    public void testEncodeNullInputThrowsNPE() {
        // The current implementation throws NullPointerException for null input.
        // Verify that this behaviour is as expected.
        assertThrows(NullPointerException.class, () -> StringUtilities.encode(null));
    }
}
