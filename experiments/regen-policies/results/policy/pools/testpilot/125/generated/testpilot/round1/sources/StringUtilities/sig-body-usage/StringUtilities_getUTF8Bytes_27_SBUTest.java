package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class StringUtilities_getUTF8Bytes_27_SBUTest {

    @Test
    public void testGetUTF8Bytes() {
        // Regular string containing ASCII, Latin‑1 and emoji characters
        String sample = "Café 😊";
        byte[] expected = sample.getBytes(StandardCharsets.UTF_8);
        byte[] actual = StringUtilities.getUTF8Bytes(sample);
        assertArrayEquals("UTF‑8 bytes must match Java's standard UTF‑8 encoding", expected, actual);

        // Empty string should yield an empty byte array
        assertArrayEquals("Empty string should produce empty byte array",
                new byte[0], StringUtilities.getUTF8Bytes(""));

        // Null input – the utility method forwards to getBytes which returns null for null strings
        assertNull("Null input should return null", StringUtilities.getUTF8Bytes(null));
    }
}
