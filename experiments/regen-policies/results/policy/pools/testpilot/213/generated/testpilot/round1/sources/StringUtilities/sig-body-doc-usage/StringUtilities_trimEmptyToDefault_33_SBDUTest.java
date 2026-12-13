package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimEmptyToDefault_33_SBDUTest {

    @Test
    public void testTrimEmptyToDefault() {
        // When the input is null we should get the default value
        assertEquals("default", StringUtilities.trimEmptyToDefault(null, "default"));

        // When the input trims to empty we should also get the default value
        assertEquals("default", StringUtilities.trimEmptyToDefault("   ", "default"));
        assertEquals("default", StringUtilities.trimEmptyToDefault("\t\n", "default"));

        // When the input contains non‑whitespace characters we should get the trimmed value
        assertEquals("abc", StringUtilities.trimEmptyToDefault("  abc  ", "default"));

        // If the default value itself is null we should receive null for both null and empty inputs
        assertNull(StringUtilities.trimEmptyToDefault(null, null));
        assertNull(StringUtilities.trimEmptyToDefault("   ", null));

        // When the trimmed value is non‑empty the default is ignored
        assertEquals("value", StringUtilities.trimEmptyToDefault(" value ", "fallback"));
    }
}
