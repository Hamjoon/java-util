package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimEmptyToDefault_34_SBTest {

    @Test
    public void testTrimEmptyToDefault() {
        // When the input value is null, the default value should be returned.
        assertEquals("default", StringUtilities.trimEmptyToDefault(null, "default"));

        // Empty string should be treated as null after trimming, so default is returned.
        assertEquals("def", StringUtilities.trimEmptyToDefault("", "def"));

        // Whitespace‑only string should also be treated as null after trimming.
        assertEquals("fallback", StringUtilities.trimEmptyToDefault("   \t\n", "fallback"));

        // Non‑empty string with surrounding whitespace should be trimmed and returned.
        assertEquals("hello", StringUtilities.trimEmptyToDefault("  hello  ", "default"));

        // Non‑empty string without surrounding whitespace is returned unchanged.
        assertEquals("world", StringUtilities.trimEmptyToDefault("world", "default"));

        // When both value and default are null, the method should return null.
        assertNull(StringUtilities.trimEmptyToDefault(null, null));

        // Whitespace‑only value with a null default should also return null.
        assertNull(StringUtilities.trimEmptyToDefault("   ", null));

        // Non‑empty value with a null default should return the trimmed value.
        assertEquals("data", StringUtilities.trimEmptyToDefault(" data ", null));
    }
}
