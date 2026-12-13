package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsWithTrim_6_STest {

    @Test
    public void testEqualsWithTrim() {
        // Both null should be considered equal
        assertTrue(StringUtilities.equalsWithTrim(null, null));

        // One null and one non‑null should be false
        assertFalse(StringUtilities.equalsWithTrim(null, "nonNull"));
        assertFalse(StringUtilities.equalsWithTrim("nonNull", null));

        // Simple trimmed equality
        assertTrue(StringUtilities.equalsWithTrim("  abc  ", "abc"));
        assertTrue(StringUtilities.equalsWithTrim("\t\nabc\r\n", " abc "));

        // Different content after trimming
        assertFalse(StringUtilities.equalsWithTrim("abc", "abd"));
        assertFalse(StringUtilities.equalsWithTrim(" abc ", "ab c"));

        // Empty strings and strings that become empty after trim
        assertTrue(StringUtilities.equalsWithTrim("", ""));
        assertTrue(StringUtilities.equalsWithTrim("   ", ""));
        assertTrue(StringUtilities.equalsWithTrim("\n\r\t", ""));

        // Strings that are equal without any trimming needed
        assertTrue(StringUtilities.equalsWithTrim("same", "same"));
    }
}
