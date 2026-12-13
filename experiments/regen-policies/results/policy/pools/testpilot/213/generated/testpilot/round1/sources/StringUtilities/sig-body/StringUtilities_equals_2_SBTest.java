package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equals_2_SBTest {

    @Test
    public void testEquals() {
        // Both null should be considered equal
        assertTrue(StringUtilities.equals(null, null));

        // One null and one non‑null should be false
        assertFalse(StringUtilities.equals(null, "abc"));
        assertFalse(StringUtilities.equals("abc", null));

        // Identical non‑null strings should be true
        assertTrue(StringUtilities.equals("hello", "hello"));

        // Different strings should be false
        assertFalse(StringUtilities.equals("hello", "world"));

        // Empty strings are equal
        assertTrue(StringUtilities.equals("", ""));

        // Strings that differ only by case are not equal (case‑sensitive)
        assertFalse(StringUtilities.equals("Test", "test"));

        // Whitespace strings are equal when identical
        assertTrue(StringUtilities.equals(" ", " "));

        // Different String objects with same content are equal
        String s1 = new String("same");
        String s2 = new String("same");
        assertTrue(StringUtilities.equals(s1, s2));
    }
}
