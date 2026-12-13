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
        // Null input should return an empty string, never null
        assertEquals("", StringUtilities.trimToEmpty(null));
        assertNotNull(StringUtilities.trimToEmpty(null));

        // Empty string stays empty
        assertEquals("", StringUtilities.trimToEmpty(""));

        // Strings containing only whitespace become empty
        assertEquals("", StringUtilities.trimToEmpty("   "));
        assertEquals("", StringUtilities.trimToEmpty("\t\n\r"));

        // Strings with leading/trailing whitespace are trimmed
        assertEquals("abc", StringUtilities.trimToEmpty("abc"));
        assertEquals("abc", StringUtilities.trimToEmpty("  abc"));
        assertEquals("abc", StringUtilities.trimToEmpty("abc   "));
        assertEquals("abc", StringUtilities.trimToEmpty("  abc   "));

        // Internal whitespace is preserved
        assertEquals("a b c", StringUtilities.trimToEmpty("  a b c  "));
        assertEquals("a\tb", StringUtilities.trimToEmpty("\ta\tb\n"));
    }
}
