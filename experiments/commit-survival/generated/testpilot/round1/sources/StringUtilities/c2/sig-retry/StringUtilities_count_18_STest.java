package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_count_18_STest {

    @Test
    public void testCount() {
        // Basic functionality: count occurrences of a character
        assertEquals("banana should contain three 'a's", 3, StringUtilities.count("banana", 'a'));

        // No occurrences
        assertEquals("hello contains no 'z'", 0, StringUtilities.count("hello", 'z'));

        // All characters are the target
        assertEquals("aaaaa should contain five 'a's", 5, StringUtilities.count("aaaaa", 'a'));

        // Empty string should always return 0
        assertEquals("empty string contains no characters", 0, StringUtilities.count("", 'x'));

        // Special characters
        assertEquals("!@#!! should contain two '!'", 2, StringUtilities.count("!@#!!", '!'));

        // Unicode character within the BMP (e.g., 'é')
        assertEquals("ééé should contain three 'é'", 3, StringUtilities.count("ééé", 'é'));
    }
}
