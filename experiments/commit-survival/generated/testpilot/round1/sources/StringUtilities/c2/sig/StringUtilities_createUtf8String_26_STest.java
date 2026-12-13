package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class StringUtilities_createUtf8String_26_STest {

    @Test
    public void testCreateUtf8String() {
        // Test with simple ASCII characters
        byte[] asciiBytes = "Hello World".getBytes(StandardCharsets.UTF_8);
        String asciiResult = StringUtilities.createUtf8String(asciiBytes);
        assertEquals("Hello World", asciiResult);

        // Test with Unicode characters (Japanese)
        String unicode = "こんにちは世界"; // "Hello World" in Japanese
        byte[] unicodeBytes = unicode.getBytes(StandardCharsets.UTF_8);
        String unicodeResult = StringUtilities.createUtf8String(unicodeBytes);
        assertEquals(unicode, unicodeResult);

        // Test with an empty byte array
        byte[] empty = new byte[0];
        String emptyResult = StringUtilities.createUtf8String(empty);
        assertEquals("", emptyResult);
    }
}
