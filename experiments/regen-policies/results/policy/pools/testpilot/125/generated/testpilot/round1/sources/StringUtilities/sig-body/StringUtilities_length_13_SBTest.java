package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_length_13_SBTest {

    @Test
    public void testLength() {
        // Null input should be treated as length 0
        assertEquals("null should return 0", 0, StringUtilities.length(null));

        // Empty string
        assertEquals("empty string should return 0", 0, StringUtilities.length(""));

        // Simple ASCII string
        assertEquals("hello should return 5", 5, StringUtilities.length("hello"));

        // String with spaces
        assertEquals("hello world should return 11", 11, StringUtilities.length("hello world"));

        // Unicode character (emoji) – represented by a surrogate pair, length 2 in Java
        String emoji = "😀";
        assertEquals("emoji length should be 2", 2, StringUtilities.length(emoji));

        // Mixed ASCII and Unicode characters
        String mixed = "abc😀def";
        assertEquals("mixed string length should be 8", 8, StringUtilities.length(mixed));
    }
}
