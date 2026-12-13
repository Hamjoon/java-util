package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;

import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class StringUtilities_wildcardToRegexString_20_STest {

    @Test
    public void testWildcardStarMatchesAnything() {
        String regex = StringUtilities.wildcardToRegexString("*");
        assertNotNull("Regex for \"*\" should not be null", regex);
        // The generated regex should match any string (including the empty string)
        assertTrue(Pattern.matches(regex, ""));
        assertTrue(Pattern.matches(regex, "abc"));
        assertTrue(Pattern.matches(regex, "12345"));
        assertTrue(Pattern.matches(regex, "a b c"));
    }

    @Test
    public void testWildcardQuestionMatchesExactlyOneChar() {
        String regex = StringUtilities.wildcardToRegexString("?");
        assertNotNull(regex);
        assertTrue(Pattern.matches(regex, "a"));
        assertTrue(Pattern.matches(regex, "Z"));
        assertFalse(Pattern.matches(regex, ""));
        assertFalse(Pattern.matches(regex, "ab"));
    }

    @Test
    public void testCombinationOfLiteralsAndWildcards() {
        String regex = StringUtilities.wildcardToRegexString("a*b?c");
        assertNotNull(regex);
        // Should match strings like "abXc", "aXYZbZc", "a123b5c"
        assertTrue(Pattern.matches(regex, "abXc"));
        assertTrue(Pattern.matches(regex, "aXYZbZc"));
        assertTrue(Pattern.matches(regex, "a123b5c"));
        // Should NOT match strings that violate the pattern
        assertFalse(Pattern.matches(regex, "ac"));
        assertFalse(Pattern.matches(regex, "aXXbYYc"));
        assertFalse(Pattern.matches(regex, "aXXbc"));
    }

    @Test
    public void testNoWildcardsEscapesRegexMetaCharacters() {
        String regex = StringUtilities.wildcardToRegexString("file.txt");
        assertNotNull(regex);
        // The regex should match the literal string "file.txt" only
        assertTrue(Pattern.matches(regex, "file.txt"));
        assertFalse(Pattern.matches(regex, "filext"));
        assertFalse(Pattern.matches(regex, "file.txtt"));

        String regex2 = StringUtilities.wildcardToRegexString("data[].log");
        assertNotNull(regex2);
        assertTrue(Pattern.matches(regex2, "data[].log"));
        assertFalse(Pattern.matches(regex2, "dataX.log"));
        assertFalse(Pattern.matches(regex2, "data[].logx"));
    }

    @Test
    public void testMixedWildcardsAndEscapedCharacters() {
        String regex = StringUtilities.wildcardToRegexString("path/to/*.java");
        assertNotNull(regex);
        assertTrue(Pattern.matches(regex, "path/to/Test.java"));
        assertTrue(Pattern.matches(regex, "path/to/.java"));
        // The '*' should not consume the '/' character, so a deeper path should not match
        assertFalse(Pattern.matches(regex, "path/to/sub/Test.java"));
        // Ensure the extension is enforced
        assertFalse(Pattern.matches(regex, "path/to/Test.jav"));
        assertFalse(Pattern.matches(regex, "path/to/Test.javax"));

        String regex2 = StringUtilities.wildcardToRegexString("user_?.profile");
        assertNotNull(regex2);
        assertTrue(Pattern.matches(regex2, "user_A.profile"));
        assertTrue(Pattern.matches(regex2, "user_1.profile"));
        assertFalse(Pattern.matches(regex2, "user_AB.profile"));
        assertFalse(Pattern.matches(regex2, "user_.profile"));
    }

    @Test
    public void testEmptyAndNullHandling() {
        // Empty string should produce an empty regex (which matches only the empty string)
        String emptyRegex = StringUtilities.wildcardToRegexString("");
        assertEquals("Empty input should yield an empty regex", "", emptyRegex);
        assertTrue(Pattern.matches(emptyRegex, ""));

        // Null input should return null
        assertNull("Null input must return null", StringUtilities.wildcardToRegexString(null));
    }
}
