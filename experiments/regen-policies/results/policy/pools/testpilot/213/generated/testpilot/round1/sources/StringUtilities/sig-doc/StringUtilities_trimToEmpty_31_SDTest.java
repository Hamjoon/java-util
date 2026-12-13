package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link StringUtilities#trimToEmpty(String)}.
 */
public class StringUtilities_trimToEmpty_31_SDTest {

    @Test
    public void testTrimToEmpty() {
        // Null input should return an empty string
        assertEquals("null input", "", StringUtilities.trimToEmpty(null));

        // Empty string stays empty
        assertEquals("empty string", "", StringUtilities.trimToEmpty(""));

        // String with only whitespace becomes empty after trim
        assertEquals("whitespace only", "", StringUtilities.trimToEmpty("   \t\n  "));

        // Leading and trailing whitespace should be removed
        assertEquals("leading/trailing spaces", "abc", StringUtilities.trimToEmpty("  abc  "));

        // No whitespace should be unchanged
        assertEquals("no whitespace", "xyz", StringUtilities.trimToEmpty("xyz"));
    }
}
