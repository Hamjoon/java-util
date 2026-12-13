package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_createUtf8String_26_SBTest {

    @Test
    public void testCreateUtf8String() throws Exception {
        // Null input should return null (mirrors typical utility behavior)
        assertNull(StringUtilities.createUtf8String(null));

        // Empty byte array should produce an empty string
        assertEquals("", StringUtilities.createUtf8String(new byte[0]));

        // Simple ASCII characters
        byte[] ascii = "Hello World".getBytes("UTF-8");
        assertEquals("Hello World", StringUtilities.createUtf8String(ascii));

        // Multibyte UTF‑8 characters (accented, CJK, emoji)
        String original = "Café 漢字 🌍";
        byte[] utf8Bytes = original.getBytes("UTF-8");
        assertEquals(original, StringUtilities.createUtf8String(utf8Bytes));

        // Malformed UTF‑8 sequence – Java replaces it with the Unicode replacement character ()
        byte[] malformed = new byte[] {(byte) 0xC3, (byte) 0x28}; // invalid 2‑byte sequence
        String expected = new String(malformed, "UTF-8");
        assertEquals(expected, StringUtilities.createUtf8String(malformed));
    }
}
