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
        // Whitespace‑only string should also return the default
        assertEquals("def2", StringUtilities.trimEmptyToDefault("   \t\n", "def2"));

        // Non‑empty strings are trimmed and returned
        assertEquals("hello", StringUtilities.trimEmptyToDefault("  hello  ", "def"));
        // Strings without surrounding whitespace are returned unchanged
        assertEquals("world", StringUtilities.trimEmptyToDefault("world", "def"));

        // If the default itself is an empty string, it should be returned when the value trims to empty
        assertEquals("", StringUtilities.trimEmptyToDefault("   ", ""));

        // When the value is non‑empty but the default is null, the trimmed value is returned
        assertEquals("test", StringUtilities.trimEmptyToDefault(" test ", null));
    }
}
