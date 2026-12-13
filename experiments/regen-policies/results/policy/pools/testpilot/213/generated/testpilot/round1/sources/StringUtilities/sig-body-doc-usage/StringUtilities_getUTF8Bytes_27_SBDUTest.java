package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class StringUtilities_getUTF8Bytes_27_SBDUTest {

    @Test
    public void testGetUTF8Bytes() {
        // Test null input returns null
        assertNull("Null input should return null", StringUtilities.getUTF8Bytes(null));

        // Test empty string returns an empty byte array
        byte[] emptyResult = StringUtilities.getUTF8Bytes("");
        assertNotNull("Result for empty string should not be null", emptyResult);
        assertEquals("Empty string should produce zero-length array", 0, emptyResult.length);

        // Test a regular ASCII string
        String ascii = "Hello, World!";
        byte[] asciiExpected = ascii.getBytes(StandardCharsets.UTF_8);
        byte[] asciiActual = StringUtilities.getUTF8Bytes(ascii);
        assertArrayEquals("ASCII string bytes should match", asciiExpected, asciiActual);

        // Test a string with multibyte UTF‑8 characters (accented, CJK, emoji)
        String complex = "Café 漢字 🌟";
        byte[] complexExpected = complex.getBytes(StandardCharsets.UTF_8);
        byte[] complexActual = StringUtilities.getUTF8Bytes(complex);
        assertArrayEquals("Complex UTF‑8 string bytes should match", complexExpected, complexActual);
    }
}
