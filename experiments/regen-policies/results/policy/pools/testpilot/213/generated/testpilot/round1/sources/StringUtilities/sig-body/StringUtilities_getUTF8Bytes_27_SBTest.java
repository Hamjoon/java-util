package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.nio.charset.StandardCharsets;

public class StringUtilities_getUTF8Bytes_27_SBTest {

    @Test
    public void testGetUTF8Bytes() {
        // Test null input returns null
        assertNull("Null input should return null", StringUtilities.getUTF8Bytes(null));

        // Test a regular ASCII string
        String ascii = "Hello, World!";
        byte[] asciiExpected = ascii.getBytes(StandardCharsets.UTF_8);
        byte[] asciiResult = StringUtilities.getUTF8Bytes(ascii);
        assertArrayEquals("ASCII string bytes should match", asciiExpected, asciiResult);

        // Test a string containing non‑ASCII characters (e.g., Chinese characters and an emoji)
        String mixed = "Hello, 世界 🌍";
        byte[] mixedExpected = mixed.getBytes(StandardCharsets.UTF_8);
        byte[] mixedResult = StringUtilities.getUTF8Bytes(mixed);
        assertArrayEquals("Mixed Unicode string bytes should match", mixedExpected, mixedResult);
    }
}
