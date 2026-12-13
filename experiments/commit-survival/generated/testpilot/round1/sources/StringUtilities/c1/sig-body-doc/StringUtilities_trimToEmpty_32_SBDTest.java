package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimToEmpty_32_SBDTest {

    @Test
    public void testTrimToEmpty() {
        // null input should return an empty string
        assertEquals("null input should yield empty string", "", StringUtilities.trimToEmpty(null));

        // empty string input should stay empty
        assertEquals("empty input should stay empty", "", StringUtilities.trimToEmpty(""));

        // string with only whitespace should become empty after trimming
        assertEquals("whitespace-only input should become empty", "", StringUtilities.trimToEmpty("   \t\n  "));

        // string with leading and trailing whitespace should be trimmed
        assertEquals("leading/trailing whitespace should be removed", "abc", StringUtilities.trimToEmpty("  abc  "));

        // string without any surrounding whitespace should be unchanged
        assertEquals("string without surrounding whitespace should be unchanged", "xyz", StringUtilities.trimToEmpty("xyz"));
    }
}
