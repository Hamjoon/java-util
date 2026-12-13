package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_removeLeadingAndTrailingQuotes_34_SDTest {

    @Test
    public void testRemoveLeadingAndTrailingQuotes() {
        // null input should return null
        assertNull(StringUtilities.removeLeadingAndTrailingQuotes(null));

        // empty string should stay empty
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes(""));

        // string without any quotes should be unchanged
        assertEquals("noquotes", StringUtilities.removeLeadingAndTrailingQuotes("noquotes"));

        // single leading quote
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"text"));

        // single trailing quote
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("text\""));

        // both leading and trailing single quote
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"text\""));

        // multiple leading and trailing quotes
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"\"text\"\"\""));
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"text\"\""));
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"\"\"text\"\"\"\""));

        // quotes inside the string should be preserved
        assertEquals("text with \"quotes\" inside",
                StringUtilities.removeLeadingAndTrailingQuotes("\"text with \"quotes\" inside\""));

        // string consisting only of quotes should become empty
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes("\"\""));
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes("\"\"\"\""));
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes("\"\"\"\"\"\"\"\"\"\"")); // 10 quotes

        // complex mixed case
        String complex = "\"\"\"Hello \"World\"!\"\"\"";
        assertEquals("Hello \"World\"!", StringUtilities.removeLeadingAndTrailingQuotes(complex));
    }
}
