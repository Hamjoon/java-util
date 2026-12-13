package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimEmptyToDefault_33_SDUTest {

    @Test
    public void testTrimEmptyToDefault() {
        // 1. Null input should return the default value unchanged
        assertEquals("default", StringUtilities.trimEmptyToDefault(null, "default"));
        assertNull(StringUtilities.trimEmptyToDefault(null, null));

        // 2. Input that trims to empty should also return the default value
        assertEquals("fallback", StringUtilities.trimEmptyToDefault("   \t\n", "fallback"));
        assertEquals("", StringUtilities.trimEmptyToDefault("   ", "")); // default is empty string

        // 3. Non‑empty input should be trimmed and returned, default ignored
        assertEquals("text", StringUtilities.trimEmptyToDefault("  text  ", "ignored"));
        assertEquals("a", StringUtilities.trimEmptyToDefault("\na\n", "ignored"));
        assertEquals("inner", StringUtilities.trimEmptyToDefault("\tinner\t", null));

        // 4. When default value itself is whitespace it should be returned as‑is
        assertEquals("   ", StringUtilities.trimEmptyToDefault(null, "   "));
        assertEquals("   ", StringUtilities.trimEmptyToDefault("   ", "   "));

        // 5. Verify that the method never returns a string that is only whitespace
        String result = StringUtilities.trimEmptyToDefault("  \t  ", "nonEmpty");
        assertEquals("nonEmpty", result);
        assertFalse("Result should not be blank after trimming", result.trim().isEmpty());
    }
}
