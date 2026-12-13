package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimEmptyToDefault_34_SBDTest {

    @Test
    public void testTrimEmptyToDefault() {
        String defaultVal = "def";

        // null input should return the default value
        assertEquals(defaultVal, StringUtilities.trimEmptyToDefault(null, defaultVal));

        // empty string should be treated as null after trimming and return the default
        assertEquals(defaultVal, StringUtilities.trimEmptyToDefault("", defaultVal));

        // whitespace‑only string should be treated as null after trimming and return the default
        assertEquals(defaultVal, StringUtilities.trimEmptyToDefault("   ", defaultVal));

        // a normal string with surrounding whitespace should be trimmed and returned
        assertEquals("abc", StringUtilities.trimEmptyToDefault("  abc  ", defaultVal));

        // when the default value itself is null, a null/empty input should yield null
        assertNull(StringUtilities.trimEmptyToDefault(null, null));
        assertNull(StringUtilities.trimEmptyToDefault("", null));
        assertNull(StringUtilities.trimEmptyToDefault("   ", null));

        // non‑null input with a null default should still return the trimmed value
        assertEquals("xyz", StringUtilities.trimEmptyToDefault(" xyz ", null));
    }
}
