package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.nio.charset.StandardCharsets;

public class StringUtilities_getUTF8Bytes_27_STest {

    @Test
    public void testGetUTF8Bytes() {
        // ASCII characters
        String ascii = "Hello, World!";
        byte[] expectedAscii = ascii.getBytes(StandardCharsets.UTF_8);
        assertArrayEquals("ASCII string should be encoded correctly", expectedAscii,
                StringUtilities.getUTF8Bytes(ascii));

        // Unicode characters, including an emoji
        String unicode = "Привет 🌍";
        byte[] expectedUnicode = unicode.getBytes(StandardCharsets.UTF_8);
        assertArrayEquals("Unicode string should be encoded correctly", expectedUnicode,
                StringUtilities.getUTF8Bytes(unicode));

        // Empty string
        String empty = "";
        assertArrayEquals("Empty string should return empty byte array", new byte[0],
                StringUtilities.getUTF8Bytes(empty));

        // Null input should throw NullPointerException (as per typical contract)
        try {
            StringUtilities.getUTF8Bytes(null);
            fail("Expected NullPointerException when input string is null");
        } catch (NullPointerException expected) {
            // Expected exception
        }
    }
}
