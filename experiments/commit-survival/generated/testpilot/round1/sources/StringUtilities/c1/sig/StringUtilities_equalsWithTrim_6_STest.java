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
        assertFalse(StringUtilities.equalsWithTrim(null, "test"));
        assertFalse(StringUtilities.equalsWithTrim("test", null));

        // Simple equal strings without whitespace
        assertTrue(StringUtilities.equalsWithTrim("abc", "abc"));

        // Leading and trailing whitespace should be ignored
        assertTrue(StringUtilities.equalsWithTrim("  abc  ", "abc"));
        assertTrue(StringUtilities.equalsWithTrim("\t abc\n", " abc "));

        // Different content after trimming should be false
        assertFalse(StringUtilities.equalsWithTrim("abc", "abd"));

        // Equality is case‑sensitive
        assertFalse(StringUtilities.equalsWithTrim("ABC", "abc"));

        // Internal whitespace is not trimmed, so strings differ
        assertFalse(StringUtilities.equalsWithTrim("a b c", "abc"));

        // Strings that become empty after trimming should match an empty string
        assertTrue(StringUtilities.equalsWithTrim("   ", ""));
        assertTrue(StringUtilities.equalsWithTrim("\n\t", ""));
    }
}
