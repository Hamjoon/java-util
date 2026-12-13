package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link StringUtilities#getUTF8Bytes(String)}.
 */
public class StringUtilities_getUTF8Bytes_27_STest {

    @Test
    public void testGetUTF8Bytes() {
        // 1. Simple ASCII string
        String ascii = "Hello, World!";
        byte[] expectedAscii = ascii.getBytes(StandardCharsets.UTF_8);
        byte[] actualAscii = StringUtilities.getUTF8Bytes(ascii);
        assertArrayEquals("ASCII string should be encoded correctly", expectedAscii, actualAscii);

        // 2. Empty string
        String empty = "";
        byte[] expectedEmpty = empty.getBytes(StandardCharsets.UTF_8);
        byte[] actualEmpty = StringUtilities.getUTF8Bytes(empty);
        assertArrayEquals("Empty string should produce an empty byte array", expectedEmpty, actualEmpty);

        // 3. String with multibyte Unicode characters (e.g., Chinese and emoji)
        String unicode = "汉字😊";
        byte[] expectedUnicode = unicode.getBytes(StandardCharsets.UTF_8);
        byte[] actualUnicode = StringUtilities.getUTF8Bytes(unicode);
        assertArrayEquals("Unicode string should be encoded correctly", expectedUnicode, actualUnicode);

        // 4. Null input – the contract of getUTF8Bytes is to throw NPE (as per typical String#getBytes behavior)
        try {
            StringUtilities.getUTF8Bytes(null);
            fail("Expected NullPointerException when input string is null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
