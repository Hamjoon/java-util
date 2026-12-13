package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_equalsWithTrim_6_STest {

    @Test
    public void testEqualsWithTrim() {
        // Both null – should be considered equal
        assertTrue("Both null should be equal", StringUtilities.equalsWithTrim(null, null));

        // One null, one non‑null – should be false
        assertFalse("Null vs non‑null should be false", StringUtilities.equalsWithTrim(null, "test"));
        assertFalse("Non‑null vs null should be false", StringUtilities.equalsWithTrim("test", null));

        // Simple trim equality
        assertTrue("Leading/trailing spaces should be ignored",
                StringUtilities.equalsWithTrim("  abc  ", "abc"));
        assertTrue("Tabs and newlines should be ignored",
                StringUtilities.equalsWithTrim("\n\txyz\r", "xyz"));

        // Different after trim
        assertFalse("Different content after trim should be false",
                StringUtilities.equalsWithTrim("  abc  ", "abd"));

        // Internal spaces are significant – should not be collapsed
        assertTrue("Identical internal spaces should be equal",
                StringUtilities.equalsWithTrim("a b c", "a b c"));
        assertFalse("Different internal spacing should be false",
                StringUtilities.equalsWithTrim("a  b c", "a b c"));

        // Strings that become empty after trim
        assertTrue("Strings that trim to empty should be equal",
                StringUtilities.equalsWithTrim("   ", ""));
        assertTrue("Both strings empty after trim should be equal",
                StringUtilities.equalsWithTrim("\t\n", "   "));

        // Case sensitivity – method should be case‑sensitive
        assertFalse("Case differences should be false",
                StringUtilities.equalsWithTrim("ABC", "abc"));
    }
}
