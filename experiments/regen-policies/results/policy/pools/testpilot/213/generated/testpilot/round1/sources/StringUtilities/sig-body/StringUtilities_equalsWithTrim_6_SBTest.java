package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsWithTrim_6_SBTest {

    @Test
    public void testEqualsWithTrim() {
        // Both null – should be true
        assertTrue(StringUtilities.equalsWithTrim(null, null));

        // One null – should be false
        assertFalse(StringUtilities.equalsWithTrim(null, "test"));
        assertFalse(StringUtilities.equalsWithTrim("test", null));

        // Exact match without any trimming
        assertTrue(StringUtilities.equalsWithTrim("abc", "abc"));

        // Equality after trimming leading/trailing whitespace
        assertTrue(StringUtilities.equalsWithTrim("  abc  ", "abc"));
        assertTrue(StringUtilities.equalsWithTrim("\t\nabc\r\n", " abc "));

        // Different content – should be false
        assertFalse(StringUtilities.equalsWithTrim("abc", "def"));
        assertFalse(StringUtilities.equalsWithTrim(" abc", "def"));

        // Strings that are only whitespace – after trim both become empty
        assertTrue(StringUtilities.equalsWithTrim("   ", " "));
        assertTrue(StringUtilities.equalsWithTrim("   ", ""));

        // Same characters but different internal spacing – should be false after trim
        assertFalse(StringUtilities.equalsWithTrim(" abc ", "ab c"));
    }
}
