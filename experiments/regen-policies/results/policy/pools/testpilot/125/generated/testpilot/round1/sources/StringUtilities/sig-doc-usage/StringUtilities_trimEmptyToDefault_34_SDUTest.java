package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimEmptyToDefault_34_SDUTest {

    @Test
    public void testTrimEmptyToDefault() {
        // When the input is null, the default value should be returned.
        assertEquals("def", StringUtilities.trimEmptyToDefault(null, "def"));

        // When the input is only whitespace, it trims to empty and the default is returned.
        assertEquals("def", StringUtilities.trimEmptyToDefault("   ", "def"));

        // When the input contains non‑whitespace characters, the trimmed value is returned.
        assertEquals("abc", StringUtilities.trimEmptyToDefault("  abc  ", "def"));

        // Already trimmed input should be returned unchanged.
        assertEquals("xyz", StringUtilities.trimEmptyToDefault("xyz", "def"));

        // If both the input and the default are null, the method should return null.
        assertNull(StringUtilities.trimEmptyToDefault(null, null));

        // If the default is an empty string, it should be returned when the input trims to empty.
        assertEquals("", StringUtilities.trimEmptyToDefault("   ", ""));
    }
}
