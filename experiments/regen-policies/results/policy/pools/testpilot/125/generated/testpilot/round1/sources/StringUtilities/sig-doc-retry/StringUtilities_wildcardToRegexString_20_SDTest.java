package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.regex.Pattern;

public class StringUtilities_wildcardToRegexString_20_SDTest {

    @Test
    public void testWildcardToRegexString() {
        // No wildcards – the string should be escaped but otherwise unchanged (with anchors)
        assertEquals("^abc$", StringUtilities.wildcardToRegexString("abc"));

        // Simple wildcards
        assertEquals("^.*$", StringUtilities.wildcardToRegexString("*"));
        assertEquals("^.$", StringUtilities.wildcardToRegexString("?"));

        // Mixed wildcards and characters that need escaping (dot)
        assertEquals("^a.*b\\.c$", StringUtilities.wildcardToRegexString("a*b.c"));
        assertEquals("^file.\\.txt$", StringUtilities.wildcardToRegexString("file?.txt"));

        // Two‑character wildcard, verify the produced regex works as expected
        String regex = StringUtilities.wildcardToRegexString("data_??.csv");
        assertEquals("^data_..\\.csv$", regex);
        assertTrue(Pattern.matches(regex, "data_ab.csv"));
        assertFalse(Pattern.matches(regex, "data_a.csv"));

        // Ensure all regex meta‑characters are escaped while '*' is still converted
        assertEquals("^\\[test\\]\\(.*\\)$", StringUtilities.wildcardToRegexString("[test](*)"));
    }
}
