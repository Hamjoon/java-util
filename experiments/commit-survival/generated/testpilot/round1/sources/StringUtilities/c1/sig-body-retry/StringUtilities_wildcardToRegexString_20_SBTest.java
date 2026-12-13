package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_wildcardToRegexString_20_SBTest {

    @Test
    public void testWildcardToRegexString() {
        // plain text – no wildcards, no special regex chars
        assertEquals("^abc$", StringUtilities.wildcardToRegexString("abc"));

        // single star – matches any sequence (including empty)
        assertEquals("^.*$", StringUtilities.wildcardToRegexString("*"));
        // star embedded in text
        assertEquals("^a.*b$", StringUtilities.wildcardToRegexString("a*b"));

        // single question‑mark – matches any single character
        assertEquals("^a.b$", StringUtilities.wildcardToRegexString("a?b"));

        // combination of both wildcards
        assertEquals("^.*a.b.*$", StringUtilities.wildcardToRegexString("*a?b*"));

        // characters that have special meaning in regular expressions must be escaped
        // input contains: ( ) [ ] $ ^ . { } | \
        // expected regex escapes each of them with a back‑slash; note the space inside the braces is literal
        assertEquals("^\\(\\)\\[\\]\\$\\^\\.\\{ \\}\\|\\\\$",
                     StringUtilities.wildcardToRegexString("()[]$^.{ }|\\"));

        // a dot alone should be escaped, not treated as a wildcard
        assertEquals("^\\.$", StringUtilities.wildcardToRegexString("."));

        // mixed case: escaped chars together with a wildcard
        // pattern "(*)[a]" → '(' escaped, '*' becomes ".*", ')' escaped, '[' escaped, 'a' literal, ']' escaped
        assertEquals("^\\(.*\\)\\[a\\]$", StringUtilities.wildcardToRegexString("(*)[a]"));
    }
}
