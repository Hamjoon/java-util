package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimEmptyToDefault_34_SDTest {

    @Test
    public void testTrimEmptyToDefault() {
        // When the input value is null we should get the default value
        assertEquals("default", StringUtilities.trimEmptyToDefault(null, "default"));
        // When both value and default are null the result should be null
        assertNull(StringUtilities.trimEmptyToDefault(null, null));

        // Empty string should be treated as "empty" and return the default
        assertEquals("def", StringUtilities.trimEmptyToDefault("", "def"));

        // Whitespace‑only strings are considered empty after trimming
        assertEquals("def2", StringUtilities.trimEmptyToDefault("   \t\n", "def2"));

        // Non‑empty strings are trimmed and returned
        assertEquals("hello", StringUtilities.trimEmptyToDefault("  hello  ", "def"));
        assertEquals("world", StringUtilities.trimEmptyToDefault("world", "def"));

        // Default value can be an empty string; whitespace input should yield that empty string
        assertEquals("", StringUtilities.trimEmptyToDefault("   ", ""));

        // Default value can be null; whitespace input should yield null
        assertNull(StringUtilities.trimEmptyToDefault("   ", null));
    }
}
