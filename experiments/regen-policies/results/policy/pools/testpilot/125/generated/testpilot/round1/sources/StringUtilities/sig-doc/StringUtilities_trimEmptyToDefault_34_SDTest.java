package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimEmptyToDefault_34_SDTest {

    @Test
    public void testTrimEmptyToDefault() {
        // When the input is null we should get the default value.
        assertEquals("default", StringUtilities.trimEmptyToDefault(null, "default"));

        // Empty string should also yield the default.
        assertEquals("def", StringUtilities.trimEmptyToDefault("", "def"));

        // Whitespace‑only strings are considered empty after trimming.
        assertEquals("fallback", StringUtilities.trimEmptyToDefault("   \t\n", "fallback"));

        // A non‑empty string is trimmed and returned.
        assertEquals("hello", StringUtilities.trimEmptyToDefault("  hello  ", "default"));

        // Already trimmed strings are returned unchanged.
        assertEquals("world", StringUtilities.trimEmptyToDefault("world", "default"));

        // If the default value is null and the input trims to empty, null is returned.
        assertNull(StringUtilities.trimEmptyToDefault("   ", null));

        // When the input is non‑empty, the default value is ignored.
        assertEquals("data", StringUtilities.trimEmptyToDefault(" data ", "other"));
    }
}
