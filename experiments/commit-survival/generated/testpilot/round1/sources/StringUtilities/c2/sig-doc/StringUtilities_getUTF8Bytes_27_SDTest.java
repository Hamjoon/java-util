package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class StringUtilities_getUTF8Bytes_27_SDTest {

    @Test
    public void testGetUTF8Bytes() {
        // ASCII only string
        String ascii = "Hello, World!";
        byte[] expectedAscii = ascii.getBytes(StandardCharsets.UTF_8);
        assertArrayEquals("UTF‑8 bytes for ASCII string should match", expectedAscii,
                StringUtilities.getUTF8Bytes(ascii));

        // String containing multibyte Unicode characters
        String unicode = "こんにちは世界"; // Japanese greeting + "world"
        byte[] expectedUnicode = unicode.getBytes(StandardCharsets.UTF_8);
        assertArrayEquals("UTF‑8 bytes for Unicode string should match", expectedUnicode,
                StringUtilities.getUTF8Bytes(unicode));

        // Empty string should yield an empty byte array
        String empty = "";
        byte[] expectedEmpty = new byte[0];
        assertArrayEquals("UTF‑8 bytes for empty string should be empty array", expectedEmpty,
                StringUtilities.getUTF8Bytes(empty));

        // Null input should return null (consistent with typical utility implementations)
        assertNull("UTF‑8 bytes for null input should be null", StringUtilities.getUTF8Bytes(null));
    }
}
