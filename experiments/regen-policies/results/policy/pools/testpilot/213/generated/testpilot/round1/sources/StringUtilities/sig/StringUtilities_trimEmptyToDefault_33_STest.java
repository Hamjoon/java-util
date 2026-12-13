package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimEmptyToDefault_33_STest {

    @Test
    public void testTrimEmptyToDefault() {
        String defaultVal = "default";

        // null, empty and whitespace-only values should return the default value
        assertEquals(defaultVal, StringUtilities.trimEmptyToDefault(null, defaultVal));
        assertEquals(defaultVal, StringUtilities.trimEmptyToDefault("", defaultVal));
        assertEquals(defaultVal, StringUtilities.trimEmptyToDefault("   ", defaultVal));

        // non‑empty values should be trimmed and returned
        assertEquals("abc", StringUtilities.trimEmptyToDefault("  abc  ", defaultVal));
        assertEquals("a b c", StringUtilities.trimEmptyToDefault("\ta b c\t", defaultVal));

        // when the default value itself is null, the method should return null for empty inputs
        assertNull(StringUtilities.trimEmptyToDefault("", null));
        assertNull(StringUtilities.trimEmptyToDefault("   ", null));

        // and still return the trimmed value when the input is non‑empty
        assertEquals("xyz", StringUtilities.trimEmptyToDefault(" xyz ", null));
    }
}
