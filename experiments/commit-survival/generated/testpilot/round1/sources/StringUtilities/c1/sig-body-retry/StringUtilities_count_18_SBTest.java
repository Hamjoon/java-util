package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_count_18_SBTest {

    @Test
    public void testCount() {
        // Basic case – multiple occurrences
        String s1 = "hello world";
        // 'l' appears three times in "hello world"
        assertEquals(3, StringUtilities.count(s1, 'l'));

        // Empty source string – should always be zero
        assertEquals(0, StringUtilities.count("", 'a'));

        // No occurrence of the character
        assertEquals(0, StringUtilities.count("abc", 'z'));

        // All characters are the target
        assertEquals(5, StringUtilities.count("aaaaa", 'a'));

        // Counting a whitespace character
        // "a b c d e" contains four spaces
        assertEquals(4, StringUtilities.count("a b c d e", ' '));

        // Counting a newline character
        assertEquals(2, StringUtilities.count("line1\nline2\nline3", '\n'));

        // Counting a special punctuation character
        // "...!..!.!" contains six '.' characters
        assertEquals(6, StringUtilities.count("...!..!.!", '.'));
    }
}
