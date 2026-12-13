package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_removeLeadingAndTrailingQuotes_35_SBTest {

    @Test
    public void testRemoveLeadingAndTrailingQuotes() {
        // null input should be returned unchanged
        assertNull(StringUtilities.removeLeadingAndTrailingQuotes(null));

        // empty string should be returned unchanged
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes(""));

        // string without any quotes should be unchanged
        assertEquals("plain", StringUtilities.removeLeadingAndTrailingQuotes("plain"));

        // single leading quote
        assertEquals("abc", StringUtilities.removeLeadingAndTrailingQuotes("\"abc"));

        // single trailing quote
        assertEquals("abc", StringUtilities.removeLeadingAndTrailingQuotes("abc\""));

        // both leading and trailing quotes
        assertEquals("abc", StringUtilities.removeLeadingAndTrailingQuotes("\"abc\""));

        // multiple leading and trailing quotes
        assertEquals("abc", StringUtilities.removeLeadingAndTrailingQuotes("\"\"\"abc\"\"\""));

        // quotes only
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes("\"\"\"\""));

        // internal quotes must be preserved
        assertEquals("a\"b\"c", StringUtilities.removeLeadingAndTrailingQuotes("\"a\"b\"c\""));

        // mixed leading/trailing with internal quotes
        assertEquals("a\"\"\"b", StringUtilities.removeLeadingAndTrailingQuotes("\"\"\"a\"\"\"b\"\"\""));
    }
}
