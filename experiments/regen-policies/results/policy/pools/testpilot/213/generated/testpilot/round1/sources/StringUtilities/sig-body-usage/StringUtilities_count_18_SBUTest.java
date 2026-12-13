package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_count_18_SBUTest {

    @Test
    public void testCount() {
        // Basic cases
        assertEquals("Empty string should have 0 occurrences", 0, StringUtilities.count("", 'a'));
        assertEquals("String with no matching char should return 0", 0, StringUtilities.count("hello world", 'z'));

        // Single occurrence at various positions
        assertEquals("Char at start", 1, StringUtilities.count("apple", 'a'));
        assertEquals("Char at end", 1, StringUtilities.count("banana", 'a'));
        assertEquals("Char in middle", 1, StringUtilities.count("civic", 'v'));

        // Multiple occurrences
        assertEquals("Multiple occurrences", 3, StringUtilities.count("abracadabra", 'a'));
        assertEquals("All characters the same", 5, StringUtilities.count("aaaaa", 'a'));

        // Case‑sensitivity
        assertEquals("Case‑sensitive count (lowercase only)", 2, StringUtilities.count("AaAaA", 'a'));
        assertEquals("Case‑sensitive count (uppercase only)", 2, StringUtilities.count("AaAaA", 'A'));

        // Non‑ASCII characters
        assertEquals("Unicode character count", 2, StringUtilities.count("café naïve café", 'é'));

        // Special characters
        assertEquals("Whitespace character count", 3, StringUtilities.count(" line1\nline2\r\nline3 ", '\n'));
        assertEquals("Tab character count", 2, StringUtilities.count("\tindent\t", '\t'));

        // Null input – expected to return 0 rather than throw
        try {
            int result = StringUtilities.count(null, 'x');
            assertEquals("Null string should be treated as empty", 0, result);
        } catch (Exception e) {
            fail("Method should not throw an exception for null input, but threw: " + e);
        }
    }
}
