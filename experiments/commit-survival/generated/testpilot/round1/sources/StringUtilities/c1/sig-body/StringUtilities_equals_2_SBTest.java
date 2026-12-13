package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equals_2_SBTest {

    @Test
    public void testEquals() {
        // both null should be considered equal
        assertTrue(StringUtilities.equals(null, null));

        // one null and one non‑null should be false
        assertFalse(StringUtilities.equals(null, "test"));
        assertFalse(StringUtilities.equals("test", null));

        // identical literals
        assertTrue(StringUtilities.equals("hello", "hello"));

        // different literals
        assertFalse(StringUtilities.equals("hello", "world"));

        // different objects with same content
        String a = new String("abc");
        String b = new String("abc");
        assertTrue(StringUtilities.equals(a, b));

        // case sensitivity
        assertFalse(StringUtilities.equals("Case", "case"));

        // Unicode characters
        assertTrue(StringUtilities.equals("\u00E9", "\u00E9")); // é

        // whitespace strings
        assertTrue(StringUtilities.equals("  ", "  "));

        // empty strings
        assertTrue(StringUtilities.equals("", ""));

        // different lengths
        assertFalse(StringUtilities.equals("a", "ab"));
    }
}
