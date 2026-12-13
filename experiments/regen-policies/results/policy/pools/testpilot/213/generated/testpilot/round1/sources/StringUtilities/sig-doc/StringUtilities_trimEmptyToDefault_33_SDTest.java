package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimEmptyToDefault_33_SDTest {

    @Test
    public void testTrimEmptyToDefault() {
        // Default value should be returned for null input
        assertEquals("def", StringUtilities.trimEmptyToDefault(null, "def"));

        // Default value should be returned for empty string
        assertEquals("def", StringUtilities.trimEmptyToDefault("", "def"));

        // Default value should be returned for whitespace‑only string
        assertEquals("def", StringUtilities.trimEmptyToDefault("   \t\n", "def"));

        // Non‑empty string should be trimmed and returned
        assertEquals("abc", StringUtilities.trimEmptyToDefault("  abc  ", "def"));

        // String without surrounding whitespace should be returned unchanged
        assertEquals("xyz", StringUtilities.trimEmptyToDefault("xyz", "def"));

        // When defaultValue is null, null should be returned for null/empty input
        assertNull(StringUtilities.trimEmptyToDefault(null, null));
        assertNull(StringUtilities.trimEmptyToDefault("", null));
        assertNull(StringUtilities.trimEmptyToDefault("   ", null));

        // When defaultValue is null but input is non‑empty, trimmed value is returned
        assertEquals("hello", StringUtilities.trimEmptyToDefault("  hello  ", null));
    }
}
