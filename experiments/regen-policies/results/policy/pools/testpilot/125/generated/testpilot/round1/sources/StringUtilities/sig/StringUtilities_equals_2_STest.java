package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_equals_2_STest {

    @Test
    public void testEquals() {
        // Both arguments null – should be true
        assertTrue(StringUtilities.equals(null, null));

        // One argument null – should be false
        assertFalse(StringUtilities.equals(null, "test"));
        assertFalse(StringUtilities.equals("test", null));

        // Empty strings – should be true
        assertTrue(StringUtilities.equals("", ""));

        // Identical non‑empty strings – should be true
        assertTrue(StringUtilities.equals("hello", "hello"));

        // Different strings – should be false
        assertFalse(StringUtilities.equals("hello", "world"));

        // Case sensitivity – should be false
        assertFalse(StringUtilities.equals("Hello", "hello"));

        // Whitespace differences – should be false
        assertFalse(StringUtilities.equals("hello ", "hello"));

        // Unicode characters (same code point) – should be true
        assertTrue(StringUtilities.equals("\u00E9", "\u00E9")); // é

        // Different Unicode normalization forms – should be false
        assertFalse(StringUtilities.equals("\u00E9", "e\u0301")); // composed vs decomposed
    }
}
