package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_length_13_SDUTest {

    @Test
    public void testLength() {
        // null input should be treated as length 0
        assertEquals("null string should have length 0", 0, StringUtilities.length(null));

        // empty string
        assertEquals("empty string should have length 0", 0, StringUtilities.length(""));

        // regular ASCII string
        assertEquals("ASCII string length mismatch", 3, StringUtilities.length("abc"));

        // Unicode characters that are single char units
        assertEquals("Japanese characters length mismatch", 5, StringUtilities.length("こんにちは"));

        // String containing a surrogate pair (emoji). In Java a surrogate pair counts as 2 char units.
        assertEquals("Emoji surrogate pair length mismatch", 2, StringUtilities.length("😀"));
    }
}
