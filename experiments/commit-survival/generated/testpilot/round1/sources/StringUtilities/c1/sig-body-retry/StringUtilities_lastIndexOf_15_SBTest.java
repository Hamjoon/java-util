package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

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
        assertEquals(4, StringUtilities.lastIndexOf("hello", 'o'));

        // Character present multiple times – should return the last index
        assertEquals(7, StringUtilities.lastIndexOf("abcaabca", 'a'));

        // Character at both start and end – last occurrence is at the end
        assertEquals(5, StringUtilities.lastIndexOf("abcdea", 'a'));

        // Special characters
        assertEquals(2, StringUtilities.lastIndexOf("##@", '#'));

        // Unicode character (BMP) – each character is a single char in Java strings
        // Using the white smiling face character (U+263A) as an example
        assertEquals(3, StringUtilities.lastIndexOf("☺☺☺☺", '\u263A'));

        // Using Hamcrest matcher for readability
        assertThat(StringUtilities.lastIndexOf("test-test", '-'), Matchers.is(4));
    }
}
