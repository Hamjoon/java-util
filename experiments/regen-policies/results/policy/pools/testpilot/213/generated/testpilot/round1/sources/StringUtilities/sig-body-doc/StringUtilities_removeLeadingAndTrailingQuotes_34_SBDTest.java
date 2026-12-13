package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_removeLeadingAndTrailingQuotes_34_SBDTest {

    @Test
    public void testRemoveLeadingAndTrailingQuotes() {
        // null input should return null
        assertNull(StringUtilities.removeLeadingAndTrailingQuotes(null));

        // empty string should be unchanged
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes(""));

        // string without any quotes should be unchanged
        assertEquals("plain", StringUtilities.removeLeadingAndTrailingQuotes("plain"));

        // single leading and trailing quote
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"text\""));

        // multiple leading and trailing quotes
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"\"text\"\"\""));

        // quotes inside the string should be preserved
        assertEquals("text with \"quotes\" inside",
                StringUtilities.removeLeadingAndTrailingQuotes("\"text with \"quotes\" inside\""));

        // string consisting only of quotes should become empty
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes("\"\"\"\""));

        // only leading quotes
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"text"));

        // only trailing quotes
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("text\"\""));

        // quotes in the middle but not at the ends should stay
        assertEquals("a\"b\"c", StringUtilities.removeLeadingAndTrailingQuotes("a\"b\"c"));
    }
}
