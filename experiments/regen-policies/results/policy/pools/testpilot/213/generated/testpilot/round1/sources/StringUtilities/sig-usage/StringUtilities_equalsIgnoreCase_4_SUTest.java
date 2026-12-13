package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsIgnoreCase_4_SUTest {

    @Test
    public void testEqualsIgnoreCase() {
        // Both arguments null – should be considered equal
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));

        // One argument null – should be unequal
        assertFalse(StringUtilities.equalsIgnoreCase(null, "test"));
        assertFalse(StringUtilities.equalsIgnoreCase("test", null));

        // Same string, same case
        assertTrue(StringUtilities.equalsIgnoreCase("Hello", "Hello"));

        // Same letters, different case
        assertTrue(StringUtilities.equalsIgnoreCase("Hello", "hELLo"));

        // Completely different strings
        assertFalse(StringUtilities.equalsIgnoreCase("Hello", "World"));

        // Empty strings
        assertTrue(StringUtilities.equalsIgnoreCase("", ""));

        // Empty vs whitespace – not equal
        assertFalse(StringUtilities.equalsIgnoreCase("", " "));

        // Leading/trailing spaces are significant but case is ignored
        assertTrue(StringUtilities.equalsIgnoreCase("  abc  ", "  ABC  "));

        // Unicode characters with case differences
        assertTrue(StringUtilities.equalsIgnoreCase("café", "CAFÉ"));
    }
}
