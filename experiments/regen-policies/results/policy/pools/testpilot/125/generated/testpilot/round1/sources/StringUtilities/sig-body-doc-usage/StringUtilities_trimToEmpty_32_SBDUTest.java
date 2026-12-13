package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimToEmpty_32_SBDUTest {

    @Test
    public void testTrimToEmpty() {
        // null input should return the empty string constant
        assertEquals("null input should yield empty string", "", StringUtilities.trimToEmpty(null));

        // normal string with surrounding whitespace should be trimmed
        assertEquals("whitespace should be trimmed", "text", StringUtilities.trimToEmpty("  text  "));

        // string that consists only of whitespace should become empty after trim
        assertEquals("all-whitespace string should become empty", "", StringUtilities.trimToEmpty("   "));
    }
}
