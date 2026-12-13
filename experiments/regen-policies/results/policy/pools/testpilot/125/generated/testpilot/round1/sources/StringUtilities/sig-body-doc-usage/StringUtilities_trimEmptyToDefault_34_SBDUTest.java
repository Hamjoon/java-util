package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimEmptyToDefault_34_SBDUTest {

    @Test
    public void testTrimEmptyToDefault() {
        // null input should return the supplied default
        assertEquals("default", StringUtilities.trimEmptyToDefault(null, "default"));

        // input that trims to empty should return the supplied default
        assertEquals("def", StringUtilities.trimEmptyToDefault("   ", "def"));

        // non‑empty input should be trimmed and returned
        assertEquals("text", StringUtilities.trimEmptyToDefault("  text  ", "default"));

        // already trimmed non‑empty input should be returned unchanged
        assertEquals("hello", StringUtilities.trimEmptyToDefault("hello", "fallback"));

        // when defaultValue is null and input is null, result should be null
        assertNull(StringUtilities.trimEmptyToDefault(null, null));

        // when defaultValue is null and input trims to empty, result should be null
        assertNull(StringUtilities.trimEmptyToDefault("   ", null));

        // when defaultValue is null and input is non‑empty, trimmed value should be returned
        assertEquals("abc", StringUtilities.trimEmptyToDefault("  abc  ", null));
    }
}
