package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimEmptyToDefault_34_STest {

    @Test
    public void testTrimEmptyToDefault() {
        // When the input value is null, the default should be returned (even if default is null)
        assertEquals("def", StringUtilities.trimEmptyToDefault(null, "def"));
        assertNull(StringUtilities.trimEmptyToDefault(null, null));

        // Empty string should be treated as missing and return the default
        assertEquals("default", StringUtilities.trimEmptyToDefault("", "default"));
        assertNull(StringUtilities.trimEmptyToDefault("", null));

        // Whitespace‑only strings should be trimmed to empty and therefore return the default
        assertEquals("fallback", StringUtilities.trimEmptyToDefault("   \t\n  ", "fallback"));
        assertNull(StringUtilities.trimEmptyToDefault("   ", null));

        // Non‑empty strings should be trimmed and returned unchanged (except for surrounding whitespace)
        assertEquals("hello", StringUtilities.trimEmptyToDefault("  hello  ", "ignored"));
        assertEquals("world", StringUtilities.trimEmptyToDefault("\nworld\t", "ignored"));
        // Strings that are already trimmed stay the same
        assertEquals("alreadyTrimmed", StringUtilities.trimEmptyToDefault("alreadyTrimmed", "ignored"));
    }
}
