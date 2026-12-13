package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimToEmpty_32_SBDTest {

    @Test
    public void testTrimToEmpty() {
        // null input should return an empty string
        assertEquals("null input should yield empty string", "", StringUtilities.trimToEmpty(null));

        // already empty string stays empty
        assertEquals("empty string should stay empty", "", StringUtilities.trimToEmpty(""));

        // string with only whitespace becomes empty after trim
        assertEquals("whitespace-only string should become empty", "", StringUtilities.trimToEmpty("   \t\n"));

        // leading and trailing whitespace should be removed
        assertEquals("leading/trailing whitespace should be trimmed",
                "abc", StringUtilities.trimToEmpty("   abc   "));

        // internal whitespace should be preserved
        assertEquals("internal whitespace should be preserved",
                "a b c", StringUtilities.trimToEmpty("  a b c  "));
    }
}
