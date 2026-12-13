package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_lastIndexOf_15_STest {

    @Test
    public void testLastIndexOf() {
        // Simple case – character present once
        assertEquals("Single occurrence", 2, StringUtilities.lastIndexOf("abcde", 'c'));

        // Multiple occurrences – should return the last index
        // "abcaabc" -> a at indices 0,3,4 ; last is 4
        assertEquals("Multiple occurrences", 4, StringUtilities.lastIndexOf("abcaabc", 'a'));

        // Character not present – should return -1
        assertEquals("Character absent", -1, StringUtilities.lastIndexOf("hello", 'z'));

        // Empty string – should return -1 for any character
        assertEquals("Empty string", -1, StringUtilities.lastIndexOf("", 'a'));

        // Null string – should throw NullPointerException
        try {
            StringUtilities.lastIndexOf(null, 'x');
            fail("Expected NullPointerException when path is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
