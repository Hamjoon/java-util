package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimEmptyToDefault_33_SBDTest {

    @Test
    public void testTrimEmptyToDefault() {
        // default value to be returned when input is null or empty after trimming
        String defaultVal = "DEFAULT";

        // 1. null input should return the default value
        assertEquals("Null input should yield default", defaultVal,
                StringUtilities.trimEmptyToDefault(null, defaultVal));

        // 2. empty string input should return the default value
        assertEquals("Empty string should yield default", defaultVal,
                StringUtilities.trimEmptyToDefault("", defaultVal));

        // 3. whitespace‑only string should be trimmed to empty and thus return default
        assertEquals("Whitespace only should yield default", defaultVal,
                StringUtilities.trimEmptyToDefault("   \t\n  ", defaultVal));

        // 4. non‑empty string with surrounding whitespace should be trimmed and returned
        String input = "   hello world   ";
        String expected = "hello world";
        assertEquals("Trimmed non‑empty string should be returned", expected,
                StringUtilities.trimEmptyToDefault(input, defaultVal));

        // 5. non‑empty string without surrounding whitespace should be returned unchanged
        String plain = "foobar";
        assertEquals("Plain non‑empty string should be returned unchanged", plain,
                StringUtilities.trimEmptyToDefault(plain, defaultVal));

        // 6. default value itself can be null – when input is null or empty, null should be returned
        assertNull("When default is null and input is null, result should be null",
                StringUtilities.trimEmptyToDefault(null, null));
        assertNull("When default is null and input is empty, result should be null",
                StringUtilities.trimEmptyToDefault("", null));
    }
}
