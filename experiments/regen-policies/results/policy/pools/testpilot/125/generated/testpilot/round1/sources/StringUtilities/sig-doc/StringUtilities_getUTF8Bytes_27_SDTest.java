package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class StringUtilities_getUTF8Bytes_27_SDTest {

    @Test
    public void testGetUTF8Bytes() {
        // Simple ASCII string
        String ascii = "Hello, World!";
        byte[] expectedAscii = ascii.getBytes(StandardCharsets.UTF_8);
        byte[] actualAscii = StringUtilities.getUTF8Bytes(ascii);
        assertArrayEquals("UTF‑8 bytes for ASCII string should match", expectedAscii, actualAscii);

        // String containing multi‑byte characters (accented, emoji)
        String multi = "Café 😊";
        byte[] expectedMulti = multi.getBytes(StandardCharsets.UTF_8);
        byte[] actualMulti = StringUtilities.getUTF8Bytes(multi);
        assertArrayEquals("UTF‑8 bytes for multi‑byte characters should match", expectedMulti, actualMulti);

        // Empty string
        String empty = "";
        byte[] expectedEmpty = empty.getBytes(StandardCharsets.UTF_8);
        byte[] actualEmpty = StringUtilities.getUTF8Bytes(empty);
        assertArrayEquals("UTF‑8 bytes for empty string should be an empty array", expectedEmpty, actualEmpty);
    }
}
