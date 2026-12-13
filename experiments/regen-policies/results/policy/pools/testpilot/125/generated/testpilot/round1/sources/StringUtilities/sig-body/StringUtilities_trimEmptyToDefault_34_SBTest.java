package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_trimEmptyToDefault_34_SBTest {

    @Test
    public void testTrimEmptyToDefault() {
        // When the input value is null, the default value should be returned.
        assertEquals("def", StringUtilities.trimEmptyToDefault(null, "def"));

        // Empty string should be treated as null after trimming, thus default is returned.
        assertEquals("def", StringUtilities.trimEmptyToDefault("", "def"));

        // Whitespace-only string should be trimmed to null, default is returned.
        assertEquals("def", StringUtilities.trimEmptyToDefault("   ", "def"));

        // Non‑empty string with surrounding whitespace should be trimmed and returned.
        assertEquals("abc", StringUtilities.trimEmptyToDefault("  abc  ", "def"));

        // When defaultValue is null and the input is a valid non‑empty string, the trimmed value is returned.
        assertEquals("xyz", StringUtilities.trimEmptyToDefault("xyz", null));

        // When defaultValue is null and the input trims to null, the result should be null.
        assertNull(StringUtilities.trimEmptyToDefault("   ", null));
    }
}
