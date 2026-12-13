package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsWithTrim_6_SBTest {

    @Test
    public void testEqualsWithTrim() {
        // Both null – should be true
        assertTrue(StringUtilities.equalsWithTrim(null, null));

        // One null – should be false
        assertFalse(StringUtilities.equalsWithTrim(null, "abc"));
        assertFalse(StringUtilities.equalsWithTrim("abc", null));

        // Equal after trimming leading/trailing whitespace
        assertTrue(StringUtilities.equalsWithTrim("  hello ", "hello"));
        assertTrue(StringUtilities.equalsWithTrim("\tworld\n", "world"));
        assertTrue(StringUtilities.equalsWithTrim("\n  spaced out  \t", "spaced out"));

        // Different content after trimming – should be false
        assertFalse(StringUtilities.equalsWithTrim("hello", "world"));
        assertFalse(StringUtilities.equalsWithTrim("Hello", "hello")); // case‑sensitive
        assertFalse(StringUtilities.equalsWithTrim("he llo", "hello")); // internal space not trimmed

        // Both strings become the same after trimming – should be true
        assertTrue(StringUtilities.equalsWithTrim("hello ", "hello  "));
    }
}
