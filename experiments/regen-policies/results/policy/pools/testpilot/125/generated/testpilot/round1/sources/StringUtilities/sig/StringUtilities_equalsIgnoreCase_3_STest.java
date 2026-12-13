package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsIgnoreCase_3_STest {

    @Test
    public void testEqualsIgnoreCase() {
        // Both null should be considered equal
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));

        // One null and one non‑null should be unequal
        assertFalse(StringUtilities.equalsIgnoreCase(null, "abc"));
        assertFalse(StringUtilities.equalsIgnoreCase("abc", null));

        // Same strings, same case
        assertTrue(StringUtilities.equalsIgnoreCase("Hello", "Hello"));

        // Same strings, different case
        assertTrue(StringUtilities.equalsIgnoreCase("HeLLo", "hELLo"));

        // Different lengths
        assertFalse(StringUtilities.equalsIgnoreCase("Hello", "Helloo"));

        // Using other CharSequence implementations (StringBuilder)
        CharSequence sb1 = new StringBuilder("TestCase");
        CharSequence sb2 = new StringBuilder("testcase");
        assertTrue(StringUtilities.equalsIgnoreCase(sb1, sb2));

        // Mixed CharSequence types
        assertTrue(StringUtilities.equalsIgnoreCase("Mixed", new StringBuilder("mixed")));

        // Non‑ASCII characters (case‑insensitive comparison)
        assertTrue(StringUtilities.equalsIgnoreCase("café", "CAFÉ"));

        // Different characters
        assertFalse(StringUtilities.equalsIgnoreCase("abc", "abd"));
    }
}
