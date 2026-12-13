package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsIgnoreCase_4_SBDUTest {

    @Test
    public void testEqualsIgnoreCase() {
        // both null → true
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));

        // one null → false
        assertFalse(StringUtilities.equalsIgnoreCase(null, "test"));
        assertFalse(StringUtilities.equalsIgnoreCase("test", null));

        // identical strings (same case) → true
        assertTrue(StringUtilities.equalsIgnoreCase("Hello", "Hello"));

        // identical strings (different case) → true
        assertTrue(StringUtilities.equalsIgnoreCase("HeLLo", "hELLo"));

        // different strings → false
        assertFalse(StringUtilities.equalsIgnoreCase("Hello", "World"));

        // empty strings → true
        assertTrue(StringUtilities.equalsIgnoreCase("", ""));

        // whitespace matters (no trimming) → false
        assertFalse(StringUtilities.equalsIgnoreCase(" test", "test"));
        assertFalse(StringUtilities.equalsIgnoreCase("test ", "test"));

        // Unicode characters with case differences → true
        assertTrue(StringUtilities.equalsIgnoreCase("café", "CAFÉ"));
        assertTrue(StringUtilities.equalsIgnoreCase("Straße", "STRASSE")); // ß vs SS is handled by equalsIgnoreCase
    }
}
