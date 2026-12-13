package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimEmptyToDefault_34_STest {

    @Test
    public void testTrimEmptyToDefault() {
        // Default value should be returned when the input is null
        assertEquals("def", StringUtilities.trimEmptyToDefault(null, "def"));

        // Default value should be returned when the input is an empty string
        assertEquals("def", StringUtilities.trimEmptyToDefault("", "def"));

        // Default value should be returned when the input contains only whitespace
        assertEquals("def", StringUtilities.trimEmptyToDefault("   \t\n", "def"));

        // Non‑empty input should be trimmed and returned
        assertEquals("abc", StringUtilities.trimEmptyToDefault(" abc ", "def"));
        assertEquals("abc", StringUtilities.trimEmptyToDefault("abc", "def"));
        assertEquals("abc", StringUtilities.trimEmptyToDefault("   abc   ", "def"));

        // When defaultValue itself is null, a null should be returned for null/empty inputs
        assertNull(StringUtilities.trimEmptyToDefault(null, null));
        assertNull(StringUtilities.trimEmptyToDefault("   ", null));
    }
}
