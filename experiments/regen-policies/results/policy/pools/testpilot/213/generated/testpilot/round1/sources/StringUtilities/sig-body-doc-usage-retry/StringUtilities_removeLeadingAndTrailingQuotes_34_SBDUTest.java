package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_removeLeadingAndTrailingQuotes_34_SBDUTest {

    @Test
    public void testRemoveLeadingAndTrailingQuotes() {
        // null input should return null
        assertNull(StringUtilities.removeLeadingAndTrailingQuotes(null));

        // empty string should be returned unchanged
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes(""));

        // string without any quotes should be unchanged
        assertEquals("plain", StringUtilities.removeLeadingAndTrailingQuotes("plain"));

        // single leading and trailing quote
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"text\""));

        // multiple leading and trailing quotes
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"text\"\""));
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"\"text\"\"\""));

        // quotes only at one side
        // after removing all leading and trailing quotes, only the inner text remains
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"text\"\""));
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"text\""));

        // internal quotes should be preserved
        assertEquals("text with \"quotes\" inside",
                StringUtilities.removeLeadingAndTrailingQuotes("\"text with \"quotes\" inside\""));

        // string consisting solely of quotes should become empty
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes("\"\""));
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes("\"\"\"\""));

        // leading quotes only
        assertEquals("abc", StringUtilities.removeLeadingAndTrailingQuotes("\"\"\"abc"));
        // trailing quotes only
        assertEquals("abc", StringUtilities.removeLeadingAndTrailingQuotes("abc\"\"\""));
    }
}
