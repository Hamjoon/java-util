package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimToEmpty_31_SDUTest {

    @Test
    public void testTrimToEmpty() {
        // null input should return empty string (not null)
        assertEquals("null input should yield empty string", "", StringUtilities.trimToEmpty(null));

        // input consisting only of whitespace should be trimmed to empty
        assertEquals("whitespace only should yield empty string", "", StringUtilities.trimToEmpty("   \t\n  "));

        // input with leading and trailing whitespace should be trimmed
        assertEquals("leading/trailing whitespace should be removed",
                "hello world",
                StringUtilities.trimToEmpty("  \t hello world \n "));

        // input with no surrounding whitespace should be returned unchanged
        String original = "noSpaces";
        String result = StringUtilities.trimToEmpty(original);
        assertEquals("string without surrounding whitespace should be unchanged", original, result);
        // ensure that the returned instance is the same as the original (no new object created)
        assertSame("should return the same instance when no trimming is needed", original, result);
    }
}
