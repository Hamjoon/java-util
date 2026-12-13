package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_wildcardToRegexString_20_SBUTest {

    @Test
    public void testWildcardToRegexString() {
        // Empty wildcard
        assertEquals("^$", StringUtilities.wildcardToRegexString(""));

        // Simple star and question mark
        assertEquals("^.*$", StringUtilities.wildcardToRegexString("*"));
        assertEquals("^.$", StringUtilities.wildcardToRegexString("?"));

        // Combination of literals, star and question mark
        assertEquals("^file.\\.txt$", StringUtilities.wildcardToRegexString("file?.txt"));
        assertEquals("^a.*b.c$", StringUtilities.wildcardToRegexString("a*b?c"));

        // Characters that need escaping in regex
        assertEquals("^data\\[1\\]\\.txt$", StringUtilities.wildcardToRegexString("data[1].txt"));
        assertEquals("^\\(test\\)\\{2\\}\\|end$", StringUtilities.wildcardToRegexString("(test){2}|end"));
        assertEquals("^path\\\\to\\\\file$", StringUtilities.wildcardToRegexString("path\\to\\file"));

        // Mixed wildcards with escaped characters
        assertEquals("^.*\\$\\^\\.$", StringUtilities.wildcardToRegexString("*$^."));
    }
}
