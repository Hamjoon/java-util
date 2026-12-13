package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimToEmpty_32_SDTest {

    @Test
    public void testTrimToEmpty() {
        // null input should return an empty string
        assertEquals("null input should yield empty string", "", StringUtilities.trimToEmpty(null));

        // string consisting only of whitespace should be trimmed to empty
        assertEquals("whitespace-only input should yield empty string", "", StringUtilities.trimToEmpty("   \t\n"));

        // string with leading and trailing whitespace should be trimmed
        assertEquals("leading/trailing whitespace should be removed", "abc", StringUtilities.trimToEmpty("  abc  "));

        // string without any surrounding whitespace should be returned unchanged
        assertEquals("string without surrounding whitespace should be unchanged", "def", StringUtilities.trimToEmpty("def"));
    }
}
