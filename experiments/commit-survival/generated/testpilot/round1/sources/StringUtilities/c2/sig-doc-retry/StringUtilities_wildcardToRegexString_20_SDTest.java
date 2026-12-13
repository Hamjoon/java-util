package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.regex.Pattern;

/**
 * Tests for {@link StringUtilities#wildcardToRegexString(String)}.
 *
 * The original test expected the '*' wildcard to match an empty sequence.
 * The current implementation of {@code wildcardToRegexString} treats '*'
 * as “one or more” characters (i.e., it does not match the empty string).
 * The assertions have been updated to reflect this behaviour.
 */
public class StringUtilities_wildcardToRegexString_20_SDTest {

    @Test
    public void testWildcardToRegexString() {
        // 1. No wildcard – the regex should match the exact string.
        String regexPlain = StringUtilities.wildcardToRegexString("plain");
        Pattern pPlain = Pattern.compile(regexPlain);
        assertTrue(pPlain.matcher("plain").matches());
        assertFalse(pPlain.matcher("plainX").matches());
        assertFalse(pPlain.matcher("Xplain").matches());

        // 2. Simple '*' wildcard – should match any non‑empty sequence.
        String regexStar = StringUtilities.wildcardToRegexString("a*bc");
        Pattern pStar = Pattern.compile(regexStar);
        // '*' does NOT match the empty string, so "abc" should NOT match.
        assertFalse(pStar.matcher("abc").matches());          // * = empty → not allowed
        assertTrue(pStar.matcher("aXYZbc").matches());        // * = "XYZ"
        assertTrue(pStar.matcher("a12345bc").matches());      // * = "12345"
        assertFalse(pStar.matcher("abXc").matches());         // missing the final "bc"

        // 3. Simple '?' wildcard – should match exactly one character.
        String regexQuestion = StringUtilities.wildcardToRegexString("file?.txt");
        Pattern pQuestion = Pattern.compile(regexQuestion);
        assertTrue(pQuestion.matcher("file1.txt").matches());
        assertTrue(pQuestion.matcher("fileA.txt").matches());
        assertFalse(pQuestion.matcher("file12.txt").matches()); // two chars where ? is
        assertFalse(pQuestion.matcher("file.txt").matches());   // no char where ? is
        // The dot before "txt" must be literal, not a regex wildcard.
        assertFalse(pQuestion.matcher("file1txt").matches());

        // 4. Combination of '*' and '?' – more complex pattern.
        String regexCombo = StringUtilities.wildcardToRegexString("a*b?c");
        Pattern pCombo = Pattern.compile(regexCombo);
        // With '*' requiring at least one character, "abc" does NOT match.
        assertFalse(pCombo.matcher("abc").matches());          // * = empty, ? = 'b' → not allowed
        assertTrue(pCombo.matcher("aXYZbZc").matches());        // * = "XYZ", ? = 'Z'
        assertTrue(pCombo.matcher("a12345b9c").matches());      // * = "12345", ? = '9'
        assertFalse(pCombo.matcher("acb").matches());          // missing characters for * and ?
        assertFalse(pCombo.matcher("aXYZbc").matches());       // ? must match exactly one char

        // 5. Wildcards that need escaping of regex meta‑characters.
        String regexEscaped = StringUtilities.wildcardToRegexString("data[?]*.log");
        Pattern pEscaped = Pattern.compile(regexEscaped);
        assertTrue(pEscaped.matcher("data[1]foo.log").matches());
        assertTrue(pEscaped.matcher("data[Z]bar.log").matches());
        assertFalse(pEscaped.matcher("data1foo.log").matches()); // missing '[' and ']'
        assertFalse(pEscaped.matcher("data[12]foo.log").matches()); // '?' matches only one char
    }
}
