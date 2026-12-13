package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_lastIndexOf_15_SBTest {

    @Test
    public void testLastIndexOf() {
        // Normal case: multiple occurrences, should return the last index
        String path = "a/b/c/d";
        assertEquals("Last '/' should be at index 5", 5, StringUtilities.lastIndexOf(path, '/'));

        // Character not present in the string
        assertEquals("Character not present should return -1", -1, StringUtilities.lastIndexOf(path, 'x'));

        // Null input should be handled gracefully
        assertEquals("Null string should return -1", -1, StringUtilities.lastIndexOf(null, '/'));

        // Character at the very beginning of the string
        assertEquals("Character at start should be index 0", 0, StringUtilities.lastIndexOf("abc", 'a'));

        // Character at the very end of the string
        assertEquals("Character at end should be last index", 2, StringUtilities.lastIndexOf("abc", 'c'));

        // Unicode character handling
        String unicode = "αβγδβ";
        // The last occurrence of 'β' is at index 4
        assertEquals("Unicode character last index", 4, StringUtilities.lastIndexOf(unicode, 'β'));
    }
}
