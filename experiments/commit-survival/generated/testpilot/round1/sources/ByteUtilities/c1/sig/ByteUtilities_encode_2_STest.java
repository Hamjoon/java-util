package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_encode_2_STest {

    @Test
    public void testEncode() {
        // Typical byte array – verify hex representation (lower‑case)
        byte[] data = new byte[] {0x00, 0x0F, (byte) 0xA5, (byte) 0xFF};
        String encoded = ByteUtilities.encode(data);
        assertEquals("000fa5ff", encoded);

        // Empty array should yield an empty string
        assertEquals("", ByteUtilities.encode(new byte[0]));

        // Null argument – the implementation is expected to throw NPE
        try {
            ByteUtilities.encode(null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException ignored) {
            // expected behaviour
        }
    }
}
