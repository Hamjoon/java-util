package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class StringUtilities_getUTF8Bytes_27_STest {

    @Test
    public void testGetUTF8Bytes() {
        // 1. Typical string containing ASCII and non‑ASCII characters
        String mixed = "Hello, 世界";
        byte[] expectedMixed = mixed.getBytes(StandardCharsets.UTF_8);
        byte[] actualMixed = StringUtilities.getUTF8Bytes(mixed);
        assertArrayEquals("UTF‑8 bytes for mixed string should match", expectedMixed, actualMixed);

        // 2. Empty string should yield an empty byte array
        String empty = "";
        byte[] expectedEmpty = new byte[0];
        byte[] actualEmpty = StringUtilities.getUTF8Bytes(empty);
        assertArrayEquals("UTF‑8 bytes for empty string should be empty", expectedEmpty, actualEmpty);

        // 3. Null input – the implementation returns null rather than throwing an exception
        byte[] actualNull = StringUtilities.getUTF8Bytes(null);
        assertNull("UTF‑8 bytes for null input should be null", actualNull);
    }
}
