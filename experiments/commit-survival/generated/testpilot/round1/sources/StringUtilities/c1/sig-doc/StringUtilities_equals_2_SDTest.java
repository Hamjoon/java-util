package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equals_2_SDTest {

    @Test
    public void testEquals() {
        // Both arguments null – should be considered equal
        assertTrue(StringUtilities.equals(null, null));

        // One argument null – should not be equal
        assertFalse(StringUtilities.equals(null, "abc"));
        assertFalse(StringUtilities.equals("abc", null));

        // Identical non‑null strings – should be equal
        assertTrue(StringUtilities.equals("hello", "hello"));
        assertTrue(StringUtilities.equals("", ""));
        assertTrue(StringUtilities.equals(" ", " "));

        // Different strings – should not be equal
        assertFalse(StringUtilities.equals("hello", "Hello")); // case‑sensitive
        assertFalse(StringUtilities.equals("hello", "world"));
        assertFalse(StringUtilities.equals("hello ", "hello"));
        assertFalse(StringUtilities.equals("hello", "hello "));

        // Same content but different object instances – should be equal
        String a = new String("test");
        String b = new String("test");
        assertTrue(StringUtilities.equals(a, b));
    }
}
