package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_count_18_STest {

    @Test
    public void testCount() {
        // Basic functionality
        assertEquals("banana contains three 'a's", 3, StringUtilities.count("banana", 'a'));
        assertEquals("banana contains no 'z'", 0, StringUtilities.count("banana", 'z'));

        // Empty string
        assertEquals("empty string contains no characters", 0, StringUtilities.count("", 'a'));

        // All characters are the target
        assertEquals("string of five 'a's", 5, StringUtilities.count("aaaaa", 'a'));

        // Unicode character (é) handling
        assertEquals("café contains one 'é'", 1, StringUtilities.count("café", 'é'));

        // Null input – the contract of StringUtilities.count is to return 0 for null strings
        try {
            int result = StringUtilities.count(null, 'a');
            assertEquals("null string should be treated as empty", 0, result);
        } catch (Exception e) {
            fail("StringUtilities.count should not throw an exception for null input, but threw: " + e);
        }
    }
}
