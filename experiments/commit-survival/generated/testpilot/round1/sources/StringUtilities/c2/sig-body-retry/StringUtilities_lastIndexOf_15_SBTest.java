package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_lastIndexOf_15_SBTest {

    @Test
    public void testLastIndexOf() {
        // Null input should return -1
        assertEquals(-1, StringUtilities.lastIndexOf(null, 'a'));

        // Empty string should return -1
        assertEquals(-1, StringUtilities.lastIndexOf("", 'a'));

        // Character not present in the string
        assertEquals(-1, StringUtilities.lastIndexOf("hello", 'z'));

        // Character present exactly once
        assertEquals(1, StringUtilities.lastIndexOf("ab", 'b'));

        // Multiple occurrences – should return the last index
        assertEquals(4, StringUtilities.lastIndexOf("ababa", 'a'));

        // Character at the end of the string (zero‑based index)
        assertEquals(4, StringUtilities.lastIndexOf("12345", '5'));

        // Character at the beginning of the string
        assertEquals(0, StringUtilities.lastIndexOf("xyz", 'x'));
    }
}
