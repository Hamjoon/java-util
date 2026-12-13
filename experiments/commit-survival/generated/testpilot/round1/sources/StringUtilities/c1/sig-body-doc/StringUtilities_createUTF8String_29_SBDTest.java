package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class StringUtilities_createUTF8String_29_SBDTest {

    @Test
    public void testCreateUTF8String() {
        // Test a typical string containing ASCII, multibyte Unicode characters and an emoji
        String original = "Hello, 世界 🌍!";
        byte[] utf8Bytes = original.getBytes(StandardCharsets.UTF_8);
        String decoded = StringUtilities.createUTF8String(utf8Bytes);
        assertEquals("Decoded string should match the original", original, decoded);

        // Test an empty byte array – should produce an empty string, not null or exception
        byte[] empty = new byte[0];
        String emptyResult = StringUtilities.createUTF8String(empty);
        assertEquals("Empty byte array should result in empty string", "", emptyResult);
    }
}
