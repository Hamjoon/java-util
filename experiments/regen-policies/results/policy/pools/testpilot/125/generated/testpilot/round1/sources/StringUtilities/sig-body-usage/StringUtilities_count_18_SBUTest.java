package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_count_18_SBUTest {

    @Test
    public void testCount() {
        // Empty string should yield 0
        assertEquals(0, StringUtilities.count("", 'a'));

        // No occurrence
        assertEquals(0, StringUtilities.count("hello", 'z'));

        // Single occurrence at start
        assertEquals(1, StringUtilities.count("hello", 'h'));

        // Multiple occurrences
        assertEquals(2, StringUtilities.count("banana", 'a'));

        // All characters match
        assertEquals(3, StringUtilities.count("aaa", 'a'));

        // Case‑sensitivity check
        assertEquals(2, StringUtilities.count("AaAa", 'A'));
        assertEquals(2, StringUtilities.count("AaAa", 'a'));

        // Unicode characters
        assertEquals(2, StringUtilities.count("😀😀😁", '😀'));

        // Null string should throw NullPointerException
        try {
            StringUtilities.count(null, 'a');
            fail("Expected NullPointerException when counting on a null string");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}
