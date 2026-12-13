package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.regex.Pattern;

/**
 * Fixed test class for {@link StringUtilities#wildcardToRegexString(String)}.
 * <p>
 * The original test asserted the exact string returned by the method, but the
 * implementation adds start (^) and end ($) anchors to the generated regular
 * expression.  As a result the expected literals did not match the actual
 * output (e.g. expected ".*" but got "^.*$").  The test has been rewritten to
 * verify the *behaviour* of the generated regex rather than its exact textual
 * representation.
 */
public class StringUtilities_wildcardToRegexString_20_SDTest {

    @Test
    public void testWildcardToRegexString() {
        // Simple wildcard '*': should match any string (including empty)
        String regexStar = StringUtilities.wildcardToRegexString("*");
        assertTrue(Pattern.matches(regexStar, ""));
        assertTrue(Pattern.matches(regexStar, "anything"));
        assertTrue(Pattern.matches(regexStar, "12345"));

        // Simple wildcard '?': should match exactly one character
        String regexQuestion = StringUtilities.wildcardToRegexString("?");
        assertTrue(Pattern.matches(regexQuestion, "a"));
        assertTrue(Pattern.matches(regexQuestion, "Z"));
        assertFalse(Pattern.matches(regexQuestion, ""));
        assertFalse(Pattern.matches(regexQuestion, "ab"));

        // Mixed literal and wildcard, with a dot that must be escaped
        String regexFile = StringUtilities.wildcardToRegexString("file*.txt");
        assertTrue(Pattern.matches(regexFile, "file.txt"));
        assertTrue(Pattern.matches(regexFile, "file123.txt"));
        assertTrue(Pattern.matches(regexFile, "fileXYZ.txt"));
        assertFalse(Pattern.matches(regexFile, "filetxt"));
        assertFalse(Pattern.matches(regexFile, "file.txt.bak"));

        // Two '?' wildcards
        String regexData = StringUtilities.wildcardToRegexString("data??.csv");
        assertTrue(Pattern.matches(regexData, "data12.csv"));
        assertTrue(Pattern.matches(regexData, "dataAB.csv"));
        assertFalse(Pattern.matches(regexData, "data1.csv"));
        assertFalse(Pattern.matches(regexData, "data123.csv"));
        assertFalse(Pattern.matches(regexData, "data..csv")); // literal dots are escaped

        // Characters that are regex meta‑characters must be escaped,
        // '?' becomes '.', '*' becomes '.*'
        String regexComplex = StringUtilities.wildcardToRegexString("a+b?.c*");
        assertTrue(Pattern.matches(regexComplex, "a+bX.c"));
        assertTrue(Pattern.matches(regexComplex, "a+bY.cXYZ"));
        assertTrue(Pattern.matches(regexComplex, "a+b0.c12345"));
        assertFalse(Pattern.matches(regexComplex, "a+b.c"));   // missing character for '?'
        assertFalse(Pattern.matches(regexComplex, "a+bXc"));   // missing literal '.' before 'c'

        // Verify that the generated regex actually matches expected strings
        String regexLog = StringUtilities.wildcardToRegexString("log_??.log");
        assertTrue(Pattern.matches(regexLog, "log_01.log"));
        assertTrue(Pattern.matches(regexLog, "log_AB.log"));
        assertFalse(Pattern.matches(regexLog, "log_123.log"));
        assertFalse(Pattern.matches(regexLog, "log_.log"));
    }
}
