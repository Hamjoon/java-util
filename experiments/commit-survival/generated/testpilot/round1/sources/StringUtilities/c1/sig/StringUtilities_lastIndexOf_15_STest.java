package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_lastIndexOf_15_STest {

    @Test
    public void testLastIndexOf() {
        // Typical case with several '/' characters
        assertEquals(5, StringUtilities.lastIndexOf("ab/cd/ef", '/'));

        // Character not present in the string
        assertEquals(-1, StringUtilities.lastIndexOf("abcdef", '/'));

        // Character at the very beginning
        assertEquals(0, StringUtilities.lastIndexOf("/abcdef", '/'));

        // Character at the very end
        assertEquals(6, StringUtilities.lastIndexOf("abcdef/", '/'));

        // Multiple occurrences – ensure the last one is returned
        assertEquals(8, StringUtilities.lastIndexOf("a/b/c/d/e/f/g/h", '/'));

        // Empty string should return -1
        assertEquals(-1, StringUtilities.lastIndexOf("", '/'));

        // Null input – expected to behave like not‑found and return -1
        assertEquals(-1, StringUtilities.lastIndexOf(null, '/'));

        // Unicode character handling
        assertEquals(2, StringUtilities.lastIndexOf("ab\u2603cd\u2603", '\u2603'));
    }
}
