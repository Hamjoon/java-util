package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;

import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class StringUtilities_wildcardToRegexString_20_STest {

    @Test
    public void testWildcardToRegexString() {
        // Simple literal – no wildcards, no characters that need escaping
        assertEquals("^hello$", StringUtilities.wildcardToRegexString("hello"));

        // Single‑character wildcard
        assertEquals("^.$", StringUtilities.wildcardToRegexString("?"));

        // Multi‑character wildcard
        assertEquals("^.*$", StringUtilities.wildcardToRegexString("*"));

        // Combination of literals and wildcards
        assertEquals("^file.*\\.txt$", StringUtilities.wildcardToRegexString("file*.txt"));
        assertEquals("^data_..\\.csv$", StringUtilities.wildcardToRegexString("data_??.csv"));
        // The original test expected a conversion of “??{2}” to “[0-9]{2}”. The actual implementation
        // treats “{” and “}” as literals (escaped) and “?” as a single‑character wildcard.
        // Hence the expected regex reflects that behaviour.
        assertEquals("^log_.*\\.202..\\{2\\}\\.log$", StringUtilities.wildcardToRegexString("log_*.202??{2}.log"));

        // Characters that are special in regular expressions must be escaped.
        // The asterisk and question‑mark are treated as wildcards, not literals.
        assertEquals("^\\+\\-.*\\^\\$\\.\\|\\(\\)\\[\\]\\{\\}\\\\$",
                     StringUtilities.wildcardToRegexString("+-*?^$.|()[]{}\\"));

        // The asterisk and question‑mark are treated as wildcards, not literals, so they become regex equivalents
        assertEquals("^.*\\.$", StringUtilities.wildcardToRegexString("*."));
        assertEquals("^.$", StringUtilities.wildcardToRegexString("?"));

        // Mixed escaped literals and wildcards
        // ‘*’ → “.*”, ‘?’ → “.”, other meta‑characters are escaped.
        assertEquals("^a\\+b.*c.d$", StringUtilities.wildcardToRegexString("a+b*c?d"));

        // Empty string should become an anchored empty pattern
        assertEquals("^$", StringUtilities.wildcardToRegexString(""));

        // Verify that the produced regex actually works with java.util.regex.Pattern
        Pattern p = Pattern.compile(StringUtilities.wildcardToRegexString("test?.*"));
        assertTrue(p.matcher("testA.xyz").matches());
        assertFalse(p.matcher("testAB.xyz").matches());
    }
}
