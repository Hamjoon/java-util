package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsWithTrim_6_SUTest {

    @Test
    public void testEqualsWithTrim() {
        // both null -> true (as per typical contract)
        assertTrue("Both null should be equal", StringUtilities.equalsWithTrim(null, null));

        // one null, one non‑null -> false
        assertFalse("Null vs non‑null should be false", StringUtilities.equalsWithTrim(null, "text"));
        assertFalse("Non‑null vs null should be false", StringUtilities.equalsWithTrim("text", null));

        // identical strings without whitespace -> true
        assertTrue("Exact match should be true", StringUtilities.equalsWithTrim("hello", "hello"));

        // strings differ only by leading/trailing whitespace -> true
        assertTrue("Leading/trailing whitespace should be ignored",
                StringUtilities.equalsWithTrim("  hello  ", "hello"));
        assertTrue("Mixed whitespace should be ignored",
                StringUtilities.equalsWithTrim("\t\nhello\r\n", "hello"));

        // case‑sensitive comparison – different case -> false
        assertFalse("Case difference should be false",
                StringUtilities.equalsWithTrim("Hello", "hello"));

        // internal whitespace is not trimmed – should be false
        assertFalse("Internal whitespace should not be ignored",
                StringUtilities.equalsWithTrim("he llo", "hello"));

        // both strings have whitespace but are otherwise equal – true
        assertTrue("Both strings with surrounding whitespace should be true",
                StringUtilities.equalsWithTrim("  world  ", "  world  "));

        // strings with only whitespace – after trim both become empty -> true
        assertTrue("Both strings become empty after trim",
                StringUtilities.equalsWithTrim("   ", ""));

        // strings with different lengths after trim -> false
        assertFalse("Different trimmed lengths should be false",
                StringUtilities.equalsWithTrim("  abc  ", "ab"));
    }
}
