package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsWithTrim_6_SBTest {

    @Test
    public void testEqualsWithTrim() {
        // Both null -> true
        assertTrue(StringUtilities.equalsWithTrim(null, null));

        // One null -> false
        assertFalse(StringUtilities.equalsWithTrim(null, "test"));
        assertFalse(StringUtilities.equalsWithTrim("test", null));

        // Exact match without whitespace -> true
        assertTrue(StringUtilities.equalsWithTrim("abc", "abc"));

        // Leading/trailing whitespace is ignored -> true
        assertTrue(StringUtilities.equalsWithTrim("  abc", "abc  "));
        assertTrue(StringUtilities.equalsWithTrim("  abc  ", "  abc  "));

        // Different content after trimming -> false
        assertFalse(StringUtilities.equalsWithTrim("abc", "def"));
        assertFalse(StringUtilities.equalsWithTrim(" abc", "def "));

        // Internal whitespace is significant -> false
        assertFalse(StringUtilities.equalsWithTrim("a b c", "abc"));

        // Empty string vs whitespace-only string -> true (both trim to "")
        assertTrue(StringUtilities.equalsWithTrim("", "   "));

        // Whitespace-only vs null -> false
        assertFalse(StringUtilities.equalsWithTrim("   ", null));
    }
}
