package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Base64;
import java.nio.charset.StandardCharsets;

public class StringUtilities_encode_17_STest {

    @Test
    public void testEncode() {
        // Empty array should encode to an empty string (Base64 of empty is empty)
        assertEquals("", StringUtilities.encode(new byte[0]));

        // Simple ASCII string
        byte[] helloBytes = "Hello, World!".getBytes(StandardCharsets.UTF_8);
        String expectedHello = Base64.getEncoder().encodeToString(helloBytes);
        assertEquals(expectedHello, StringUtilities.encode(helloBytes));

        // Arbitrary binary data
        byte[] binary = new byte[] { (byte) 0xFF, 0x00, 0x7F, (byte) 0x80 };
        String expectedBinary = Base64.getEncoder().encodeToString(binary);
        assertEquals(expectedBinary, StringUtilities.encode(binary));
    }
}
