package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsWithTrim_6_STest {

    @Test
    public void testEqualsWithTrim() {
        // Both null – should be considered equal
        assertTrue(StringUtilities.equalsWithTrim(null, null));

        // One null, one non‑null – not equal
        assertFalse(StringUtilities.equalsWithTrim(null, "test"));
        assertFalse(StringUtilities.equalsWithTrim("test", null));

        // Empty strings – equal
        assertTrue(StringUtilities.equalsWithTrim("", ""));
        // Whitespace only vs empty – after trim both become empty
        assertTrue(StringUtilities.equalsWithTrim("   ", ""));

        // Leading / trailing whitespace is ignored
        assertTrue(StringUtilities.equalsWithTrim("  hello  ", "hello"));
        // Whitespace at both ends but same internal content – after trim they are equal
        assertTrue(StringUtilities.equalsWithTrim(" hello world ", "hello world"));

        // Internal whitespace is not trimmed – strings differ
        assertFalse(StringUtilities.equalsWithTrim("hello  world", "hello world"));

        // Case sensitivity – different case means not equal
        assertFalse(StringUtilities.equalsWithTrim("Hello", "hello"));

        // Tabs, newlines and carriage returns are trimmed like other whitespace
        assertTrue(StringUtilities.equalsWithTrim("\n\ttest\r", "test"));
    }
}
