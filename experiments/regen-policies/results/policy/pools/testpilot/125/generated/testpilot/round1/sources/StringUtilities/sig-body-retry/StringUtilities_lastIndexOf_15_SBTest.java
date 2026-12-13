package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_lastIndexOf_15_SBTest {

    @Test
    public void testLastIndexOf() {
        // Null input should return -1
        assertEquals(-1, StringUtilities.lastIndexOf(null, 'a'));

        // Empty string should return -1
        assertEquals(-1, StringUtilities.lastIndexOf("", 'a'));

        // Character not present in the string
        assertEquals(-1, StringUtilities.lastIndexOf("hello", 'z'));

        // Character present at the beginning
        assertEquals(0, StringUtilities.lastIndexOf("abc", 'a'));

        // Character present at the end
        assertEquals(2, StringUtilities.lastIndexOf("abc", 'c'));

        // Multiple occurrences – should return the last index
        assertEquals(4, StringUtilities.lastIndexOf("abcaab", 'a'));

        // Unicode character handling
        assertEquals(2, StringUtilities.lastIndexOf("ééé", 'é'));

        // Special character (e.g., path separator)
        assertEquals(5, StringUtilities.lastIndexOf("a/b/c/d", '/'));
    }
}
