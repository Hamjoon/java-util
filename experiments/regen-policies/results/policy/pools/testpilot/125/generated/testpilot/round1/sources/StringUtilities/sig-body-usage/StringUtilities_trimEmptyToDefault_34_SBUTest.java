package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimEmptyToDefault_34_SBUTest {

    @Test
    public void testTrimEmptyToDefault() {
        // Case 1: null input returns the default value unchanged
        assertEquals("default", StringUtilities.trimEmptyToDefault(null, "default"));

        // Case 2: whitespace‑only input returns the default value
        assertEquals("default", StringUtilities.trimEmptyToDefault("   ", "default"));

        // Case 3: non‑empty input is trimmed and returned
        assertEquals("abc", StringUtilities.trimEmptyToDefault("  abc  ", "default"));
        assertEquals("xyz", StringUtilities.trimEmptyToDefault("xyz", "default"));

        // Case 4: default value itself can be null; method should return null when input is null or empty
        assertNull(StringUtilities.trimEmptyToDefault(null, null));
        assertNull(StringUtilities.trimEmptyToDefault("   ", null));

        // Case 5: default value is returned unchanged (no trimming) when input is null
        assertEquals("  default  ", StringUtilities.trimEmptyToDefault(null, "  default  "));
    }
}
