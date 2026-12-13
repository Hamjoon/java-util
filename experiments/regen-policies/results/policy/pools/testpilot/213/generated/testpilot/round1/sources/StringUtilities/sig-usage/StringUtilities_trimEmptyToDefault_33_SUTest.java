package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimEmptyToDefault_33_SUTest {

    @Test
    public void testTrimEmptyToDefault() {
        // When the input value is null, the default value should be returned
        assertEquals("def", StringUtilities.trimEmptyToDefault(null, "def"));

        // Empty string should also yield the default value
        assertEquals("def", StringUtilities.trimEmptyToDefault("", "def"));

        // Whitespace‑only strings are considered empty after trimming
        assertEquals("def", StringUtilities.trimEmptyToDefault("   \t\n", "def"));

        // Non‑empty strings are trimmed and returned (default is ignored)
        assertEquals("hello", StringUtilities.trimEmptyToDefault("  hello  ", "def"));
        assertEquals("a b", StringUtilities.trimEmptyToDefault("  a b  ", "def"));
        assertEquals("value", StringUtilities.trimEmptyToDefault("value", "def"));

        // If the default value itself is null, a null result is expected for null/empty inputs
        assertNull(StringUtilities.trimEmptyToDefault(null, null));
        assertNull(StringUtilities.trimEmptyToDefault("   ", null));
    }
}
