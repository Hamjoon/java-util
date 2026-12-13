package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_removeLeadingAndTrailingQuotes_35_SBDUTest {

    @Test
    public void testRemoveLeadingAndTrailingQuotes() {
        // null input should return null
        assertNull(StringUtilities.removeLeadingAndTrailingQuotes(null));

        // empty string should be unchanged
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes(""));

        // string without any quotes should be unchanged
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("text"));

        // single leading and trailing quote
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"text\""));

        // multiple consecutive quotes at both ends
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"text\"\""));
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"\"text\"\"\""));

        // quotes inside the string must be preserved
        assertEquals("text with \"quotes\" inside",
                StringUtilities.removeLeadingAndTrailingQuotes("\"text with \"quotes\" inside\""));

        // string consisting only of quotes should become empty
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes("\"\"\"\""));

        // only leading quotes
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"text"));

        // only trailing quotes
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("text\"\""));

        // leading/trailing quotes with surrounding whitespace should preserve the whitespace
        assertEquals("  text  ", StringUtilities.removeLeadingAndTrailingQuotes("\"  text  \""));
    }
}
