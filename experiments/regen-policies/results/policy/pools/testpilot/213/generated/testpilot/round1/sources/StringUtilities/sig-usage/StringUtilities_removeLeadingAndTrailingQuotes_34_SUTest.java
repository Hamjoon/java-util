package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_removeLeadingAndTrailingQuotes_34_SUTest {

    @Test
    public void testRemoveLeadingAndTrailingQuotes() {
        // null input should be returned as null
        assertNull(StringUtilities.removeLeadingAndTrailingQuotes(null));

        // empty string stays empty
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes(""));

        // string without any quotes stays unchanged
        assertEquals("plain", StringUtilities.removeLeadingAndTrailingQuotes("plain"));

        // single leading and trailing quote are removed
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"text\""));

        // multiple leading and trailing quotes are all removed
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"text\"\""));
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"\"text\"\"\""));
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"\"\"text\"\"\"\""));

        // only leading quote
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"text"));
        // only trailing quote
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("text\""));

        // quotes inside the string are preserved
        assertEquals("te\"xt", StringUtilities.removeLeadingAndTrailingQuotes("\"te\"xt\""));
        assertEquals("te\"xt", StringUtilities.removeLeadingAndTrailingQuotes("te\"xt"));
        assertEquals("\"text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"text"));
        assertEquals("text\"", StringUtilities.removeLeadingAndTrailingQuotes("text\"\""));

        // complex mixed case
        assertEquals("a\"b\"c", StringUtilities.removeLeadingAndTrailingQuotes("\"\"a\"b\"c\"\""));
    }
}
