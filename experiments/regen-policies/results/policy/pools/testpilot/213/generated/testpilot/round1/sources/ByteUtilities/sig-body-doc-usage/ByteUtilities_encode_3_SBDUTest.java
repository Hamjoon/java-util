package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_encode_3_SBDUTest {

    @Test
    public void testEncode() {
        // Normal case – known bytes
        byte[] data = new byte[] {(byte)0x1F, (byte)0x8B, (byte)0x3C};
        assertEquals("1F8B3C", ByteUtilities.encode(data));

        // Empty array should produce an empty string
        assertEquals("", ByteUtilities.encode(new byte[0]));

        // Verify that each possible nibble is encoded correctly
        byte[] allNibbles = new byte[16];
        for (int i = 0; i < 16; i++) {
            allNibbles[i] = (byte) i;
        }
        StringBuilder expected = new StringBuilder();
        for (int i = 0; i < 16; i++) {
            expected.append(String.format("%02X", i));
        }
        assertEquals(expected.toString(), ByteUtilities.encode(allNibbles));

        // Null input should result in a NullPointerException
        try {
            ByteUtilities.encode(null);
            fail("Expected NullPointerException when encoding null");
        } catch (NullPointerException ignored) {
            // expected behavior
        }
    }
}
