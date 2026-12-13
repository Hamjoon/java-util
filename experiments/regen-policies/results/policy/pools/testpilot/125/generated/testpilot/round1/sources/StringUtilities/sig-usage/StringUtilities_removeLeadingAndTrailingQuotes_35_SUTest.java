package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_removeLeadingAndTrailingQuotes_35_SUTest {

    @Test
    public void testRemoveLeadingAndTrailingQuotes() {
        // null input should stay null
        assertNull(StringUtilities.removeLeadingAndTrailingQuotes(null));

        // empty string stays empty
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes(""));

        // string without any quotes is unchanged
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("text"));

        // single leading and trailing quotes are stripped
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"text\""));

        // multiple leading/trailing quotes are all stripped
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"text\"\""));

        // only a leading quote is stripped
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"text"));

        // only a trailing quote is stripped
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("text\""));

        // internal quotes are preserved
        assertEquals("te\"xt", StringUtilities.removeLeadingAndTrailingQuotes("\"te\"xt\""));

        // a string consisting solely of quotes becomes empty
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes("\"\""));

        // quotes surrounding whitespace are removed, inner whitespace is kept
        assertEquals("  spaced  ", StringUtilities.removeLeadingAndTrailingQuotes("\"  spaced  \""));
    }
}
