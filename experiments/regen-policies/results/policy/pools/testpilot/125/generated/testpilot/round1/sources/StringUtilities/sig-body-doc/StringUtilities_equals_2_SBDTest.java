package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equals_2_SBDTest {

    @Test
    public void testEquals() {
        // Both null – should be true
        assertTrue(StringUtilities.equals(null, null));

        // One null, one non‑null – should be false
        assertFalse(StringUtilities.equals(null, "nonNull"));
        assertFalse(StringUtilities.equals("nonNull", null));

        // Empty strings – should be true
        assertTrue(StringUtilities.equals("", ""));
        assertTrue(StringUtilities.equals(new String(""), new String("")));

        // Identical content, different objects – should be true
        assertTrue(StringUtilities.equals(new String("abc"), new String("abc")));

        // Same reference – should be true
        String same = "sameReference";
        assertTrue(StringUtilities.equals(same, same));

        // Different strings – should be false
        assertFalse(StringUtilities.equals("abc", "abcd"));
        assertFalse(StringUtilities.equals("abc", "abC")); // case‑sensitive

        // Strings with whitespace – should be true only when exactly equal
        assertTrue(StringUtilities.equals("  leading", "  leading"));
        assertFalse(StringUtilities.equals("trailing  ", "trailing"));
    }
}
