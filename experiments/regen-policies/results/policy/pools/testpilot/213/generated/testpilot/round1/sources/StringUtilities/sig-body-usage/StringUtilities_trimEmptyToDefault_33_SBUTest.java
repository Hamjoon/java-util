package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimEmptyToDefault_33_SBUTest {

    @Test
    public void testTrimEmptyToDefault() {
        // Case 1: value is null -> should return the default value unchanged
        assertEquals("default", StringUtilities.trimEmptyToDefault(null, "default"));
        assertNull(StringUtilities.trimEmptyToDefault(null, null));

        // Case 2: value is empty string -> should be treated as empty after trim and return default
        assertEquals("fallback", StringUtilities.trimEmptyToDefault("", "fallback"));
        assertEquals("fallback", StringUtilities.trimEmptyToDefault("   ", "fallback"));
        assertNull(StringUtilities.trimEmptyToDefault("   ", null));

        // Case 3: value contains non‑whitespace characters -> should be trimmed and returned
        assertEquals("text", StringUtilities.trimEmptyToDefault("  text  ", "ignored"));
        assertEquals("a", StringUtilities.trimEmptyToDefault("\ta\n", "ignored"));
        // default value should not be used when trimmed value is non‑empty
        assertEquals("value", StringUtilities.trimEmptyToDefault("value", "default"));
    }
}
