package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimEmptyToDefault_34_SUTest {

    @Test
    public void testTrimEmptyToDefault() {
        // null input should return the default value
        assertEquals("default", StringUtilities.trimEmptyToDefault(null, "default"));

        // empty string should return the default value
        assertEquals("default", StringUtilities.trimEmptyToDefault("", "default"));

        // whitespace‑only string should be treated as empty and return the default value
        assertEquals("default", StringUtilities.trimEmptyToDefault("   \t\n", "default"));

        // non‑empty string should be trimmed and returned
        assertEquals("text", StringUtilities.trimEmptyToDefault("  text  ", "default"));
        assertEquals("text", StringUtilities.trimEmptyToDefault("text", "default"));

        // when the default value itself is null, an empty/blank input should yield null
        assertNull(StringUtilities.trimEmptyToDefault("   ", null));
        assertNull(StringUtilities.trimEmptyToDefault("", null));
        assertNull(StringUtilities.trimEmptyToDefault(null, null));
    }
}
