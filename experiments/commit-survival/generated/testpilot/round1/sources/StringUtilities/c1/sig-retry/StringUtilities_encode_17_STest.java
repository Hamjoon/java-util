package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_encode_17_STest {

    @Test
    public void testEncode() {
        // Empty array should encode to an empty string
        assertEquals("", StringUtilities.encode(new byte[0]));

        // Simple ASCII string – expect hexadecimal representation
        byte[] helloBytes = "Hello, World!".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        String expectedHelloHex = "48656C6C6F2C20576F726C6421";
        assertEquals(expectedHelloHex, StringUtilities.encode(helloBytes));

        // Arbitrary binary data – expect hexadecimal representation
        byte[] binary = new byte[] { (byte) 0xFF, 0x00, 0x7F, (byte) 0x80 };
        String expectedBinaryHex = "FF007F80";
        assertEquals(expectedBinaryHex, StringUtilities.encode(binary));
    }
}
