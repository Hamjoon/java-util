package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsIgnoreCase_3_STest {

    @Test
    public void testEqualsIgnoreCase() {
        // null handling
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));
        assertFalse(StringUtilities.equalsIgnoreCase(null, "abc"));
        assertFalse(StringUtilities.equalsIgnoreCase("abc", null));

        // identical strings (same case)
        assertTrue(StringUtilities.equalsIgnoreCase("Hello", "Hello"));

        // identical strings (different case)
        assertTrue(StringUtilities.equalsIgnoreCase("Hello", "hELLo"));

        // different strings
        assertFalse(StringUtilities.equalsIgnoreCase("Hello", "World"));

        // different lengths
        assertFalse(StringUtilities.equalsIgnoreCase("Hello", "Helloo"));

        // CharSequence implementations (StringBuilder)
        StringBuilder sb = new StringBuilder("TeSt");
        assertTrue(StringUtilities.equalsIgnoreCase(sb, "test"));

        // empty strings
        assertTrue(StringUtilities.equalsIgnoreCase("", ""));

        // whitespace strings
        assertTrue(StringUtilities.equalsIgnoreCase("  ", "  "));
        assertTrue(StringUtilities.equalsIgnoreCase(" \t\n", " \t\n"));

        // numeric characters (case‑insensitive has no effect)
        assertTrue(StringUtilities.equalsIgnoreCase("12345", "12345"));
        assertTrue(StringUtilities.equalsIgnoreCase("123a5", "123A5"));
    }
}
