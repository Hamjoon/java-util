package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_count_18_STest {

    @Test
    public void testCount() {
        // Basic functionality
        assertEquals(2, StringUtilities.count("hello", 'l'));
        assertEquals(0, StringUtilities.count("", 'a'));
        assertEquals(4, StringUtilities.count("aaaa", 'a'));
        assertEquals(0, StringUtilities.count("abc", 'd'));

        // Count of a whitespace / control character
        assertEquals(2, StringUtilities.count("a\nb\nc", '\n'));

        // Verify that a null string argument results in a NullPointerException
        try {
            StringUtilities.count(null, 'a');
            fail("Expected NullPointerException when counting characters in a null string");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}
