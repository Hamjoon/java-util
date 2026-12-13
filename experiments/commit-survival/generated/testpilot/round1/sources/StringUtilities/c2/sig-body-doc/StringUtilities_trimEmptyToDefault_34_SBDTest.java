package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimEmptyToDefault_34_SBDTest {

    @Test
    public void testTrimEmptyToDefault() {
        // When the input is null we should get the default value.
        assertEquals("default", StringUtilities.trimEmptyToDefault(null, "default"));

        // Empty string should be treated as empty and return the default.
        assertEquals("def", StringUtilities.trimEmptyToDefault("", "def"));

        // Whitespace‑only strings are trimmed to empty and should return the default.
        assertEquals("fallback", StringUtilities.trimEmptyToDefault("   \t\n", "fallback"));

        // A non‑empty string should be trimmed and returned.
        assertEquals("hello", StringUtilities.trimEmptyToDefault("  hello  ", "unused"));

        // If the default itself is null, a null input should yield null.
        assertNull(StringUtilities.trimEmptyToDefault(null, null));

        // Whitespace‑only input with a null default should also yield null.
        assertNull(StringUtilities.trimEmptyToDefault("   ", null));
    }
}
