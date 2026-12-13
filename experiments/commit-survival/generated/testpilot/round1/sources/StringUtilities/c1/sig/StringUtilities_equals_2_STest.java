package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equals_2_STest {

    @Test
    public void testEquals() {
        // both null -> true
        assertTrue(StringUtilities.equals(null, null));

        // one null -> false
        assertFalse(StringUtilities.equals(null, "abc"));
        assertFalse(StringUtilities.equals("abc", null));

        // equal strings (same reference)
        assertTrue(StringUtilities.equals("test", "test"));

        // equal strings (different objects)
        assertTrue(StringUtilities.equals(new String("test"), new String("test")));

        // case‑sensitive mismatch
        assertFalse(StringUtilities.equals("test", "Test"));

        // different content
        assertFalse(StringUtilities.equals("test", "testing"));

        // empty strings
        assertTrue(StringUtilities.equals("", ""));

        // whitespace strings
        assertTrue(StringUtilities.equals(" ", " "));

        // Unicode characters
        assertTrue(StringUtilities.equals("\u00E9", "\u00E9")); // é
        assertFalse(StringUtilities.equals("\u00E9", "e"));
    }
}
