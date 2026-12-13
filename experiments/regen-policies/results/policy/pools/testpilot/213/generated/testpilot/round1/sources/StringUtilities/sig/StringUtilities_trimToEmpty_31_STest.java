package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimToEmpty_31_STest {

    @Test
    public void testTrimToEmpty() {
        // null input should return an empty string, not null
        assertEquals("null input should become empty string", "", StringUtilities.trimToEmpty(null));

        // already empty string stays empty
        assertEquals("empty string stays empty", "", StringUtilities.trimToEmpty(""));

        // string with only whitespace characters becomes empty after trim
        assertEquals("whitespace only becomes empty", "", StringUtilities.trimToEmpty(" \t\r\n "));

        // leading and trailing whitespace should be removed
        assertEquals("leading/trailing whitespace trimmed", "abc", StringUtilities.trimToEmpty("  abc  "));

        // internal whitespace must be preserved
        assertEquals("internal whitespace preserved", "a b c", StringUtilities.trimToEmpty("  a b c  "));

        // string with no whitespace remains unchanged
        assertEquals("no whitespace unchanged", "xyz", StringUtilities.trimToEmpty("xyz"));
    }
}
