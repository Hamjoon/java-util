package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_trimToEmpty_32_STest {

    @Test
    public void testTrimToEmpty() {
        // Null input should be converted to an empty string
        assertEquals("null input should return empty string", "", StringUtilities.trimToEmpty(null));

        // Already empty string stays empty
        assertEquals("empty string should stay empty", "", StringUtilities.trimToEmpty(""));

        // String with only whitespace should become empty after trim
        assertEquals("whitespace-only string should become empty", "", StringUtilities.trimToEmpty("   \t\n  "));

        // String with leading and trailing whitespace should be trimmed
        assertEquals("string with surrounding whitespace should be trimmed",
                "abc", StringUtilities.trimToEmpty("   abc   "));

        // String without any whitespace should be returned unchanged
        assertEquals("string without whitespace should be unchanged",
                "xyz", StringUtilities.trimToEmpty("xyz"));
    }
}
