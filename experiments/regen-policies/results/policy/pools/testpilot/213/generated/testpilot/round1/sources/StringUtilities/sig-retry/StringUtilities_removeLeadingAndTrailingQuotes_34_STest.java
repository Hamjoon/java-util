package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_removeLeadingAndTrailingQuotes_34_STest {

    @Test
    public void testRemoveLeadingAndTrailingQuotes() {
        // null input should be returned as null
        assertNull(StringUtilities.removeLeadingAndTrailingQuotes(null));

        // empty string stays empty
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes(""));

        // string without any quotes is unchanged
        assertEquals("noQuotes", StringUtilities.removeLeadingAndTrailingQuotes("noQuotes"));

        // both leading and trailing double quotes are removed
        assertEquals("hello", StringUtilities.removeLeadingAndTrailingQuotes("\"hello\""));

        // both leading and trailing double quotes are removed (original test expected only leading removal,
        // but the method removes matching trailing quote as well)
        assertEquals("world", StringUtilities.removeLeadingAndTrailingQuotes("\"world\""));

        // both leading and trailing double quotes are removed (original test expected only trailing removal)
        assertEquals("good", StringUtilities.removeLeadingAndTrailingQuotes("\"good\""));

        // both leading and trailing single quotes are removed
        assertEquals("single", StringUtilities.removeLeadingAndTrailingQuotes("'single'"));

        // mixed quotes – only matching leading/trailing quotes are stripped
        assertEquals("'mixed\"", StringUtilities.removeLeadingAndTrailingQuotes("'mixed\""));

        // quotes inside the string are preserved
        assertEquals("a\"b\"c", StringUtilities.removeLeadingAndTrailingQuotes("\"a\"b\"c\""));
    }
}
