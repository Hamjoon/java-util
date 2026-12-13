package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_length_13_STest {

    @Test
    public void testLength() {
        // null input should be treated as length 0
        assertEquals("null should return 0", 0, StringUtilities.length(null));

        // empty string
        assertEquals("empty string should return 0", 0, StringUtilities.length(""));

        // regular ASCII string
        assertEquals("Hello should return 5", 5, StringUtilities.length("Hello"));

        // string with leading/trailing whitespace
        assertEquals(" string with spaces should return 3", 3, StringUtilities.length(" a "));

        // Unicode character that is represented by a surrogate pair (e.g., 😀)
        // In Java, String.length() counts UTF‑16 code units, so the emoji counts as 2.
        assertEquals("emoji surrogate pair should return 2", 2, StringUtilities.length("😀"));

        // Mixed ASCII and Unicode characters
        assertEquals("mixed string should return correct length", 7, StringUtilities.length("Hi😀!"));
    }
}
