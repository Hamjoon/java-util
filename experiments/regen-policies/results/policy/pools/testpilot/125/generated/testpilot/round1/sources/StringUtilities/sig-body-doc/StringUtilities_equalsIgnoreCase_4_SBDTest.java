package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsIgnoreCase_4_SBDTest {

    @Test
    public void testEqualsIgnoreCase() {
        // Both null should be considered equal
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));

        // One null and one non‑null should be unequal
        assertFalse(StringUtilities.equalsIgnoreCase(null, "test"));
        assertFalse(StringUtilities.equalsIgnoreCase("test", null));

        // Identical strings, same case
        assertTrue(StringUtilities.equalsIgnoreCase("Hello", "Hello"));

        // Identical strings, different case
        assertTrue(StringUtilities.equalsIgnoreCase("Hello", "hELLo"));

        // Different strings
        assertFalse(StringUtilities.equalsIgnoreCase("Hello", "World"));

        // Empty strings
        assertTrue(StringUtilities.equalsIgnoreCase("", ""));

        // Empty vs non‑empty
        assertFalse(StringUtilities.equalsIgnoreCase("", "a"));

        // Strings with leading/trailing whitespace, different case
        assertTrue(StringUtilities.equalsIgnoreCase("  abc  ", "  ABC  "));
    }
}
