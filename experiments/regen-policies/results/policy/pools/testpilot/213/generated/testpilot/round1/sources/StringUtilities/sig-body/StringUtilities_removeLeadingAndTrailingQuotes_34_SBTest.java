package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_removeLeadingAndTrailingQuotes_34_SBTest {

    @Test
    public void testRemoveLeadingAndTrailingQuotes() {
        // null input should be returned as null
        assertNull(StringUtilities.removeLeadingAndTrailingQuotes(null));

        // empty string should be returned unchanged
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes(""));

        // string without any quotes should be unchanged
        assertEquals("abc", StringUtilities.removeLeadingAndTrailingQuotes("abc"));

        // leading quotes only
        assertEquals("abc", StringUtilities.removeLeadingAndTrailingQuotes("\"\"abc"));

        // trailing quotes only
        assertEquals("abc", StringUtilities.removeLeadingAndTrailingQuotes("abc\"\""));

        // both leading and trailing single quotes
        assertEquals("abc", StringUtilities.removeLeadingAndTrailingQuotes("\"abc\""));

        // multiple leading and trailing quotes
        assertEquals("abc", StringUtilities.removeLeadingAndTrailingQuotes("\"\"\"abc\"\"\""));

        // internal quotes must be preserved
        assertEquals("a\"b\"c", StringUtilities.removeLeadingAndTrailingQuotes("a\"b\"c"));

        // string consisting only of quotes should become empty
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes("\"\"\""));

        // quotes surrounding whitespace should be stripped, whitespace preserved
        assertEquals("  abc  ", StringUtilities.removeLeadingAndTrailingQuotes("\"  abc  \""));
    }
}
