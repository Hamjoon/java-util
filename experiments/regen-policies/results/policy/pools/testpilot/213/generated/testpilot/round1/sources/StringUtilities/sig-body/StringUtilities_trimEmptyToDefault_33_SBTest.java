package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimEmptyToDefault_33_SBTest {

    @Test
    public void testTrimEmptyToDefault() {
        // default value to be used when input is null, empty or whitespace
        String defaultVal = "default";

        // 1. null input should return the default value
        assertEquals(defaultVal, StringUtilities.trimEmptyToDefault(null, defaultVal));

        // 2. empty string should be treated as empty and return the default value
        assertEquals(defaultVal, StringUtilities.trimEmptyToDefault("", defaultVal));

        // 3. whitespace‑only string should be trimmed to null and return the default value
        assertEquals(defaultVal, StringUtilities.trimEmptyToDefault("   \t\n", defaultVal));

        // 4. non‑empty string with surrounding whitespace should be trimmed and returned
        assertEquals("value", StringUtilities.trimEmptyToDefault("  value  ", defaultVal));

        // 5. already trimmed non‑empty string should be returned unchanged
        assertEquals("value", StringUtilities.trimEmptyToDefault("value", defaultVal));

        // 6. when default value itself is null, a null input should propagate null
        assertNull(StringUtilities.trimEmptyToDefault(null, null));

        // 7. when default value is null and input is empty, result should also be null
        assertNull(StringUtilities.trimEmptyToDefault("   ", null));
    }
}
