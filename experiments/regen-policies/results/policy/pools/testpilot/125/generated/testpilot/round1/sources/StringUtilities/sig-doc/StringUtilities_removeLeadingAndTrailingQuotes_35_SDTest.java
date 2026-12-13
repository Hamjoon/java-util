package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_removeLeadingAndTrailingQuotes_35_SDTest {

    @Test
    public void testRemoveLeadingAndTrailingQuotes() {
        // Null input should return null
        assertNull(StringUtilities.removeLeadingAndTrailingQuotes(null));

        // No quotes at all – string should be unchanged
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("text"));

        // Single leading and trailing quote
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"text\""));

        // Multiple consecutive quotes at both ends
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"text\"\""));
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"\"text\"\"\""));

        // Quotes inside the string must be preserved
        assertEquals("text with \"quotes\" inside",
                StringUtilities.removeLeadingAndTrailingQuotes("\"text with \"quotes\" inside\""));

        // Empty string stays empty
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes(""));

        // String consisting only of quotes becomes empty
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes("\"\"\"\""));

        // Leading quotes only
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"text"));
        // Trailing quotes only
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("text\""));

        // Mixed counts of leading/trailing quotes
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"\"text\""));
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"text\"\"\""));
    }
}
