package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_lastIndexOf_15_SBUTest {

    @Test
    public void testLastIndexOf() {
        // null input should return -1
        assertEquals(-1, StringUtilities.lastIndexOf(null, 'a'));

        // empty string should return -1
        assertEquals(-1, StringUtilities.lastIndexOf("", 'a'));

        // character not present in the string
        assertEquals(-1, StringUtilities.lastIndexOf("hello", 'z'));

        // character present exactly once
        assertEquals(1, StringUtilities.lastIndexOf("ab", 'b'));

        // character present multiple times – should return the last occurrence
        assertEquals(5, StringUtilities.lastIndexOf("abcaab", 'a'));

        // character is the last character of the string
        assertEquals(3, StringUtilities.lastIndexOf("test", 't'));

        // Unicode BMP character (e.g., 'é') appearing multiple times
        assertEquals(2, StringUtilities.lastIndexOf("caféé", 'é'));
    }
}
