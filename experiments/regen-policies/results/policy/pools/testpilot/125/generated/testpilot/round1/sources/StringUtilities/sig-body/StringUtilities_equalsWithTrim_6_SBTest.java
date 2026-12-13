package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsWithTrim_6_SBTest {

    @Test
    public void testEqualsWithTrim() {
        // Both null should be considered equal
        assertTrue(StringUtilities.equalsWithTrim(null, null));

        // One null and one non‑null should be considered not equal
        assertFalse(StringUtilities.equalsWithTrim(null, "abc"));
        assertFalse(StringUtilities.equalsWithTrim("abc", null));

        // Equality after trimming whitespace
        assertTrue(StringUtilities.equalsWithTrim("  hello ", "hello"));
        assertTrue(StringUtilities.equalsWithTrim("\tfoo\n", "foo"));
        assertTrue(StringUtilities.equalsWithTrim("  mixed \t\n", "mixed"));

        // Different strings should not be equal
        assertFalse(StringUtilities.equalsWithTrim("hello", "world"));
        assertFalse(StringUtilities.equalsWithTrim("hello", "hello world"));
        assertFalse(StringUtilities.equalsWithTrim("hello world", "helloworld"));

        // Identical strings without any trimming needed
        assertTrue(StringUtilities.equalsWithTrim("test", "test"));
    }
}
