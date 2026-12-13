package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsIgnoreCaseWithTrim_7_STest {

    @Test
    public void testEqualsIgnoreCaseWithTrim() {
        // Both null should be considered equal
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim(null, null));

        // One null and one non‑null should be unequal
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim(null, "test"));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("test", null));

        // Exact match (no trimming needed)
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("Hello", "Hello"));

        // Case‑insensitive match
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("Hello", "heLLo"));

        // Leading / trailing whitespace should be ignored
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("  Hello  ", "hello"));
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("\tHello\n", "  hello  "));

        // Internal whitespace is *not* trimmed, therefore should be unequal
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("He llo", "hello"));

        // Completely different strings
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("Hello", "World"));
    }
}
