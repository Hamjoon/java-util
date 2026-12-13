package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equals_2_SBDUTest {

    @Test
    public void testEquals() {
        // Both strings are equal (case‑sensitive)
        assertTrue(StringUtilities.equals("hello", "hello"));
        // Different case should be false
        assertFalse(StringUtilities.equals("Hello", "hello"));
        // Empty strings are equal
        assertTrue(StringUtilities.equals("", ""));
        // Strings with only whitespace are equal only if they match exactly
        assertTrue(StringUtilities.equals(" ", " "));
        assertFalse(StringUtilities.equals(" ", ""));
        // Null handling: both null should be true
        assertTrue(StringUtilities.equals(null, null));
        // One null and one non‑null should be false
        assertFalse(StringUtilities.equals(null, "test"));
        assertFalse(StringUtilities.equals("test", null));
        // Different content should be false
        assertFalse(StringUtilities.equals("abc", "def"));
        // Same reference should be true
        String same = "sameString";
        assertTrue(StringUtilities.equals(same, same));
    }
}
