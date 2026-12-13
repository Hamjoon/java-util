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
        // Null input should return an empty string
        assertEquals("", StringUtilities.trimToEmpty(null));

        // Empty string should remain empty
        assertEquals("", StringUtilities.trimToEmpty(""));

        // String containing only whitespace should become empty
        assertEquals("", StringUtilities.trimToEmpty("   "));
        assertEquals("", StringUtilities.trimToEmpty("\t\n\r"));

        // Strings with surrounding whitespace should be trimmed
        assertEquals("abc", StringUtilities.trimToEmpty(" abc "));
        assertEquals("a b", StringUtilities.trimToEmpty(" a b "));
        assertEquals("test", StringUtilities.trimToEmpty("\n\ttest\r\n"));

        // Verify that a non‑whitespace string is returned unchanged
        assertEquals("noTrimNeeded", StringUtilities.trimToEmpty("noTrimNeeded"));
    }
}
