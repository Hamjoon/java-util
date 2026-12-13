package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link StringUtilities#encode(byte[])}.
 */
public class StringUtilities_encode_17_STest {

    @Test
    public void testEncode() {
        // Test encoding of a typical non‑empty byte array (hex representation of "Hello")
        byte[] helloBytes = "Hello".getBytes(StandardCharsets.UTF_8);
        String expectedHello = "48656C6C6F"; // hex encoding of "Hello"
        assertEquals("Hex encoding of \"Hello\" is incorrect", expectedHello, StringUtilities.encode(helloBytes));

        // Test encoding of an empty byte array – encoding of empty input should be an empty string
        byte[] empty = new byte[0];
        assertEquals("Hex encoding of an empty array should be empty string", "", StringUtilities.encode(empty));
    }
}
