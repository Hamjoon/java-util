package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimEmptyToDefault_34_SBTest {

    @Test
    public void testTrimEmptyToDefault() {
        // default value should be returned when the input is null
        assertEquals("default", StringUtilities.trimEmptyToDefault(null, "default"));

        // default value should be returned when the input is an empty string
        assertEquals("default", StringUtilities.trimEmptyToDefault("", "default"));

        // default value should be returned when the input is only whitespace
        assertEquals("default", StringUtilities.trimEmptyToDefault("   \t\n", "default"));

        // when the input contains non‑whitespace characters, it should be trimmed and returned
        assertEquals("value", StringUtilities.trimEmptyToDefault("  value  ", "default"));

        // when defaultValue itself is null, the method should propagate null for null/empty inputs
        assertNull(StringUtilities.trimEmptyToDefault(null, null));
        assertNull(StringUtilities.trimEmptyToDefault("", null));
        assertNull(StringUtilities.trimEmptyToDefault("   ", null));

        // non‑null default should be returned even if the input is a string that becomes null after trimming
        assertEquals("fallback", StringUtilities.trimEmptyToDefault("   ", "fallback"));
    }
}
