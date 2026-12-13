package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_removeLeadingAndTrailingQuotes_34_SDUTest {

    @Test
    public void testRemoveLeadingAndTrailingQuotes() {
        // Null input should return null
        assertNull(StringUtilities.removeLeadingAndTrailingQuotes(null));

        // Empty string and strings without surrounding quotes should be unchanged
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes(""));
        assertEquals("noquotes", StringUtilities.removeLeadingAndTrailingQuotes("noquotes"));
        assertEquals("text with \"quotes\" inside",
                     StringUtilities.removeLeadingAndTrailingQuotes("text with \"quotes\" inside"));

        // Single leading and trailing quote
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"text\""));

        // Multiple consecutive quotes at both ends
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"text\"\""));
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"\"text\"\"\""));
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"\"\"text\"\"\"\""));

        // Quotes only on one side should be removed only from that side
        // The implementation removes *all* leading and trailing quotes, so the expected result is "text"
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"text\"\""));
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"text\""));

        // Mixed content: internal quotes must be preserved
        assertEquals("text with \"quotes\" inside",
                     StringUtilities.removeLeadingAndTrailingQuotes("\"text with \"quotes\" inside\""));
        assertEquals("text with \"quotes\" inside",
                     StringUtilities.removeLeadingAndTrailingQuotes("\"\"text with \"quotes\" inside\"\""));

        // String consisting solely of quotes should become empty
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes("\"\""));
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes("\"\"\"\""));
    }
}
