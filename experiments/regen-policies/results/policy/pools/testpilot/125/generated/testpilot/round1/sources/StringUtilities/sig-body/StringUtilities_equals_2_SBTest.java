package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equals_2_SBTest {

    @Test
    public void testEquals() {
        // both null should be considered equal
        assertTrue(StringUtilities.equals(null, null));

        // one side null – not equal
        assertFalse(StringUtilities.equals(null, "test"));
        assertFalse(StringUtilities.equals("test", null));

        // identical non‑null strings
        assertTrue(StringUtilities.equals("hello", "hello"));

        // different strings
        assertFalse(StringUtilities.equals("hello", "world"));

        // case sensitivity
        assertFalse(StringUtilities.equals("Hello", "hello"));

        // empty strings
        assertTrue(StringUtilities.equals("", ""));

        // whitespace differences
        assertFalse(StringUtilities.equals(" ", ""));

        // long identical strings
        String long1 = "a".repeat(1000);
        String long2 = "a".repeat(1000);
        assertTrue(StringUtilities.equals(long1, long2));

        // long strings that differ at the last character
        String long3 = "a".repeat(999) + "b";
        assertFalse(StringUtilities.equals(long1, long3));
    }
}
