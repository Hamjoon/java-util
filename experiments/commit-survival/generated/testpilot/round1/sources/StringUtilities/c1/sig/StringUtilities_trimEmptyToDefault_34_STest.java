package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimEmptyToDefault_34_STest {

    @Test
    public void testTrimEmptyToDefault() {
        // 1. value is null -> should return defaultValue unchanged
        assertEquals("default", StringUtilities.trimEmptyToDefault(null, "default"));
        assertNull(StringUtilities.trimEmptyToDefault(null, null));

        // 2. value is empty string -> should return defaultValue
        assertEquals("fallback", StringUtilities.trimEmptyToDefault("", "fallback"));
        assertNull(StringUtilities.trimEmptyToDefault("", null));

        // 3. value is whitespace only -> after trim becomes empty, should return defaultValue
        assertEquals("default2", StringUtilities.trimEmptyToDefault("   \t\n  ", "default2"));
        assertNull(StringUtilities.trimEmptyToDefault(" \r\n ", null));

        // 4. value contains non‑empty content after trim -> should return trimmed value
        assertEquals("hello", StringUtilities.trimEmptyToDefault("  hello  ", "ignored"));
        assertEquals("world", StringUtilities.trimEmptyToDefault("\nworld\t", "ignored"));

        // 5. defaultValue is null but value is non‑empty after trim -> should still return trimmed value
        assertEquals("data", StringUtilities.trimEmptyToDefault("  data ", null));
    }
}
