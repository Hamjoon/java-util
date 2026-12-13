package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_decode_16_SUTest {

    @Test
    public void testDecode() {
        // No escape sequences – should return the same string
        assertEquals("hello", StringUtilities.decode("hello"));

        // Simple escape sequences
        assertEquals("\n", StringUtilities.decode("\\n"));
        assertEquals("\t", StringUtilities.decode("\\t"));
        assertEquals("\\", StringUtilities.decode("\\\\"));
        assertEquals("\"", StringUtilities.decode("\\\""));

        // Unicode escape sequence
        assertEquals("A", StringUtilities.decode("\\u0041"));

        // Mixed content with several escape types
        assertEquals("Line1\nLine2\tA", StringUtilities.decode("Line1\\nLine2\\t\\u0041"));

        // Null input should safely return null
        assertNull(StringUtilities.decode(null));
    }
}
