package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_removeLeadingAndTrailingQuotes_34_SBUTest {

    @Test
    public void testRemoveLeadingAndTrailingQuotes() {
        // Null input should be returned as null
        assertNull(StringUtilities.removeLeadingAndTrailingQuotes(null));

        // Empty string should be returned unchanged
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes(""));

        // No surrounding quotes – string should be unchanged
        assertEquals("plain", StringUtilities.removeLeadingAndTrailingQuotes("plain"));

        // Single leading and trailing quote
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"text\""));

        // Multiple leading and trailing quotes
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"text\"\""));

        // Mixed number of quotes
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"\"text\"\""));

        // Quotes only – should become empty string
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes("\"\"\"\""));

        // Internal quotes should be preserved
        assertEquals("a\"b\"c", StringUtilities.removeLeadingAndTrailingQuotes("\"a\"b\"c\""));

        // Leading quotes only
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"text"));

        // Trailing quotes only
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("text\"\""));

        // String consisting of a single quote character
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes("\""));

        // String with whitespace and quotes
        assertEquals("  spaced  ", StringUtilities.removeLeadingAndTrailingQuotes("\"  spaced  \""));
    }
}
