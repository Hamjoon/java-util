package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_count_18_STest {

    @Test
    public void testCount() {
        // Empty string – should return 0 for any character
        assertEquals(0, StringUtilities.count("", 'a'));

        // Character not present – should return 0
        assertEquals(0, StringUtilities.count("hello world", 'z'));

        // Simple repeated character
        assertEquals(3, StringUtilities.count("banana", 'a'));

        // Multiple occurrences, mixed case (method is case‑sensitive)
        // "Mississippi" contains four 's' characters
        assertEquals(4, StringUtilities.count("Mississippi", 's'));

        // Character at the beginning and end of the string
        assertEquals(2, StringUtilities.count("abca", 'a'));

        // Unicode character (Latin small letter e with acute)
        String unicodeString = "\u00E9clair \u00E9clair";
        assertEquals(2, StringUtilities.count(unicodeString, '\u00E9'));

        // Verify using Hamcrest matcher for readability
        assertThat(StringUtilities.count("abracadabra", 'a'), Matchers.is(5));
    }
}
