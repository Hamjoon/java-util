package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsIgnoreCaseWithTrim_7_SBUTest {

    @Test
    public void testEqualsIgnoreCaseWithTrim() {
        // Both null should be considered equal
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim(null, null));

        // One null and one non‑null should be considered not equal
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim(null, "text"));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("text", null));

        // Simple case‑insensitive match with surrounding whitespace
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim(" Text ", "text"));
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("\tHello\n", "  hello  "));

        // Different strings after trimming
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("Hello", "World"));

        // Same characters but internal whitespace differences are not ignored
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("Hello World", "HelloWorld"));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("Foo Bar", "foobar"));

        // Leading/trailing whitespace only – should match after trim
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("  FooBar  ", "foobar"));
    }
}
