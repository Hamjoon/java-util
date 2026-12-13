package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_removeLeadingAndTrailingQuotes_35_STest {

    @Test
    public void testRemoveLeadingAndTrailingQuotes() {
        // null input should be returned as null
        assertNull(StringUtilities.removeLeadingAndTrailingQuotes(null));

        // empty string stays empty
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes(""));

        // string without surrounding quotes is unchanged
        assertEquals("plain", StringUtilities.removeLeadingAndTrailingQuotes("plain"));

        // both double quotes are stripped
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"text\""));

        // both single quotes are stripped
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("'text'"));

        // only a leading double quote is stripped
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"text"));

        // only a trailing double quote is stripped
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("text\""));

        // only a leading single quote is stripped
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("'text"));

        // only a trailing single quote is stripped
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("text'"));

        // internal quotes are preserved
        assertEquals("a\"b", StringUtilities.removeLeadingAndTrailingQuotes("\"a\\\"b\""));

        // surrounding quotes with surrounding whitespace are removed, inner whitespace is kept
        assertEquals("  spaced  ", StringUtilities.removeLeadingAndTrailingQuotes("\"  spaced  \""));
    }
}
