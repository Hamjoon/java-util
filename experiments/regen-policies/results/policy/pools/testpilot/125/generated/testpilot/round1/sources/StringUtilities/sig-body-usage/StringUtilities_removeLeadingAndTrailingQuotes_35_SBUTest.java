package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_removeLeadingAndTrailingQuotes_35_SBUTest {

    @Test
    public void testRemoveLeadingAndTrailingQuotes() {
        // null input should be returned unchanged (null)
        assertNull(StringUtilities.removeLeadingAndTrailingQuotes(null));

        // empty string should be returned unchanged
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes(""));

        // string without any quotes should be unchanged
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("text"));

        // leading quote only
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"text"));

        // trailing quote only
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("text\""));

        // both leading and trailing quotes
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"text\""));

        // multiple leading and trailing quotes
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"\"text\"\"\""));

        // internal quotes should be preserved
        assertEquals("te\"xt", StringUtilities.removeLeadingAndTrailingQuotes("\"te\"xt\""));

        // string consisting only of quotes should become empty
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes("\"\""));
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes("\"\"\"\""));
    }
}
