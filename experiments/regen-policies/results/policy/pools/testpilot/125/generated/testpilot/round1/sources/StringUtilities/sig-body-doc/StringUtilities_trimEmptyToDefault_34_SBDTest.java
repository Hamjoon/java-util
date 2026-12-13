package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimEmptyToDefault_34_SBDTest {

    @Test
    public void testTrimEmptyToDefault() {
        // When the input value is null, the default value should be returned.
        assertEquals("default", StringUtilities.trimEmptyToDefault(null, "default"));
        // When both the input and the default are null, the result should be null.
        assertNull(StringUtilities.trimEmptyToDefault(null, null));

        // Empty string should be treated as "empty after trim" and return the default.
        assertEquals("def", StringUtilities.trimEmptyToDefault("", "def"));
        // Whitespace‑only strings should also return the default.
        assertEquals("def", StringUtilities.trimEmptyToDefault("   \t\n", "def"));

        // Non‑empty strings should be trimmed and returned.
        assertEquals("hello", StringUtilities.trimEmptyToDefault("  hello  ", "def"));
        // Internal spaces are preserved after trimming the ends.
        assertEquals("a b", StringUtilities.trimEmptyToDefault("  a b  ", "def"));
    }
}
