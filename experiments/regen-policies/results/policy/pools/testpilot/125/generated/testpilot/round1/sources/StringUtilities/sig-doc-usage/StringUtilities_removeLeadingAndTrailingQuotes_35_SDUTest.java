package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_removeLeadingAndTrailingQuotes_35_SDUTest {

    @Test
    public void testRemoveLeadingAndTrailingQuotes() {
        // null input should return null
        assertNull(StringUtilities.removeLeadingAndTrailingQuotes(null));

        // empty string stays empty
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes(""));

        // string without any quotes stays unchanged
        assertEquals("plain", StringUtilities.removeLeadingAndTrailingQuotes("plain"));

        // single leading and trailing quote
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"text\""));

        // multiple leading quotes
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"text"));

        // multiple trailing quotes
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("text\"\""));

        // equal number of leading and trailing quotes (3 each)
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"\"text\"\"\""));

        // quotes inside the string are preserved
        assertEquals("text with \"quotes\" inside",
                StringUtilities.removeLeadingAndTrailingQuotes("\"text with \"quotes\" inside\""));

        // only leading quotes, no trailing – all leading quotes removed
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"\"text"));

        // only trailing quotes, no leading – all trailing quotes removed
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("text\"\"\""));

        // string consisting solely of quotes – result should be empty
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes("\"\"\""));

        // single quote only – also results in empty string
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes("\""));
    }
}
