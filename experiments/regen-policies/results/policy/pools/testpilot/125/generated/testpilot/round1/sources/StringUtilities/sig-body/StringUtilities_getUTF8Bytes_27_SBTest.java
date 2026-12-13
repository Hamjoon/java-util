package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_getUTF8Bytes_27_SBTest {

    @Test
    public void testGetUTF8Bytes() {
        // ASCII characters
        assertArrayEquals(new byte[]{'h', 'e', 'l', 'l', 'o'}, StringUtilities.getUTF8Bytes("hello"));

        // Empty string should yield an empty byte array
        assertArrayEquals(new byte[0], StringUtilities.getUTF8Bytes(""));

        // Single accented character (U+00E9) – UTF‑8: 0xC3 0xA9
        byte[] expectedEAcute = new byte[]{(byte) 0xC3, (byte) 0xA9};
        assertArrayEquals(expectedEAcute, StringUtilities.getUTF8Bytes("é"));

        // Emoji (U+1F600) – UTF‑8: 0xF0 0x9F 0x98 0x80
        byte[] expectedEmoji = new byte[]{(byte) 0xF0, (byte) 0x9F, (byte) 0x98, (byte) 0x80};
        assertArrayEquals(expectedEmoji, StringUtilities.getUTF8Bytes("😀"));

        // Null input should throw NullPointerException
        try {
            StringUtilities.getUTF8Bytes(null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // Expected exception
        }
    }
}
