package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equals_2_SBDTest {

    @Test
    public void testEquals() {
        // both null -> true
        assertTrue(StringUtilities.equals((String) null, null));

        // one null -> false
        assertFalse(StringUtilities.equals("abc", null));
        assertFalse(StringUtilities.equals(null, "abc"));

        // identical non‑null strings -> true
        assertTrue(StringUtilities.equals("test", "test"));

        // case‑sensitive mismatch -> false
        assertFalse(StringUtilities.equals("test", "Test"));

        // empty strings -> true
        assertTrue(StringUtilities.equals("", ""));

        // whitespace vs empty -> false
        assertFalse(StringUtilities.equals(" ", ""));

        // long identical strings -> true
        String longA = "a".repeat(1000);
        String longB = "a".repeat(1000);
        assertTrue(StringUtilities.equals(longA, longB));

        // long different strings -> false
        String longC = "a".repeat(999) + "b";
        assertFalse(StringUtilities.equals(longA, longC));
    }
}
