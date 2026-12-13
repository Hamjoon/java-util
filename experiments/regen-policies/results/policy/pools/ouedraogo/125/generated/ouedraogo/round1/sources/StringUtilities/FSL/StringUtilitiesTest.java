package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Random;
import java.util.Set;

public class StringUtilitiesTest {

    // ----------------------------------------------------------------------
    // equals / equalsIgnoreCase and regionMatches
    // ----------------------------------------------------------------------
    @Test
    public void testEqualsAndEqualsIgnoreCase() {
        // identical strings
        assertTrue(StringUtilities.equals("abc", "abc"));
        assertTrue(StringUtilities.equals(new StringBuilder("xyz"), new StringBuilder("xyz")));

        // different strings
        assertFalse(StringUtilities.equals("abc", "ABC"));
        assertFalse(StringUtilities.equals(new StringBuilder("a"), new StringBuilder("b")));

        // null handling
        assertTrue(StringUtilities.equals(null, null));
        assertFalse(StringUtilities.equals(null, "x"));
        assertFalse(StringUtilities.equals("x", null));

        // case‑insensitive
        assertTrue(StringUtilities.equalsIgnoreCase("abc", "ABC"));
        assertTrue(StringUtilities.equalsIgnoreCase(new StringBuilder("AbC"), new StringBuilder("aBc")));
        assertFalse(StringUtilities.equalsIgnoreCase("abc", "ab"));
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));
        assertFalse(StringUtilities.equalsIgnoreCase(null, "a"));
    }

    @Test
    public void testRegionMatchesVariousScenarios() {
        // Simple match, case‑sensitive
        assertTrue(StringUtilities.regionMatches("HelloWorld", false, 0, "Hello", 0, 5));
        // case‑insensitive
        assertTrue(StringUtilities.regionMatches("HelloWorld", true, 0, "hello", 0, 5));
        // mismatch due to case when ignoreCase = false
        assertFalse(StringUtilities.regionMatches("HelloWorld", false, 0, "hello", 0, 5));
        // out of bounds parameters
        assertFalse(StringUtilities.regionMatches("abc", false, -1, "a", 0, 1));
        assertFalse(StringUtilities.regionMatches("abc", false, 0, "a", -1, 1));
        assertFalse(StringUtilities.regionMatches("abc", false, 0, "a", 0, -1));
        // length longer than source
        assertFalse(StringUtilities.regionMatches("ab", false, 0, "abc", 0, 3));
        // full string match
        assertTrue(StringUtilities.regionMatches("test", true, 0, "TEST", 0, 4));
    }

    // ----------------------------------------------------------------------
    // equalsWithTrim / equalsIgnoreCaseWithTrim
    // ----------------------------------------------------------------------
    @Test
    public void testEqualsWithTrim() {
        assertTrue(StringUtilities.equalsWithTrim("  foo ", "foo"));
        assertTrue(StringUtilities.equalsWithTrim("\tBar\n", "Bar"));
        assertFalse(StringUtilities.equalsWithTrim("foo", " fo o "));
        // null handling
        assertTrue(StringUtilities.equalsWithTrim(null, null));
        assertFalse(StringUtilities.equalsWithTrim(null, "x"));
        assertFalse(StringUtilities.equalsWithTrim("x", null));
    }

    @Test
    public void testEqualsIgnoreCaseWithTrim() {
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("  Foo ", "foo"));
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("\tBar\n", "bAr"));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("foo", " fo O "));
        // null handling
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim(null, null));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim(null, "x"));
    }

    // ----------------------------------------------------------------------
    // isEmpty / isWhitespace / hasContent
    // ----------------------------------------------------------------------
    @Test
    public void testEmptyAndWhitespaceChecks() {
        assertTrue(StringUtilities.isEmpty(""));
        assertTrue(StringUtilities.isEmpty("   "));
        assertTrue(StringUtilities.isEmpty("\n\t"));
        assertTrue(StringUtilities.isEmpty((String) null));
        assertFalse(StringUtilities.isEmpty("a"));
        assertFalse(StringUtilities.isEmpty(" a "));
        // CharSequence overload
        assertTrue(StringUtilities.isEmpty(new StringBuilder("  ")));
        assertFalse(StringUtilities.isEmpty(new StringBuilder("b")));

        // hasContent opposite of isWhitespace
        assertFalse(StringUtilities.hasContent(""));
        assertFalse(StringUtilities.hasContent("   "));
        assertTrue(StringUtilities.hasContent("x"));
        assertTrue(StringUtilities.hasContent(" x "));
    }

    // ----------------------------------------------------------------------
    // length / trimLength
    // ----------------------------------------------------------------------
    @Test
    public void testLengthMethods() {
        assertEquals(0, StringUtilities.length((String) null));
        assertEquals(0, StringUtilities.length((CharSequence) null));
        assertEquals(5, StringUtilities.length("hello"));
        assertEquals(3, StringUtilities.length(new StringBuilder("abc")));

        assertEquals(0, StringUtilities.trimLength(null));
        assertEquals(0, StringUtilities.trimLength("   "));
        assertEquals(5, StringUtilities.trimLength("  hello  "));
    }

    // ----------------------------------------------------------------------
    // lastIndexOf
    // ----------------------------------------------------------------------
    @Test
    public void testLastIndexOf() {
        assertEquals(-1, StringUtilities.lastIndexOf(null, '/'));
        assertEquals(5, StringUtilities.lastIndexOf("a/b/c/d", '/'));
        assertEquals(0, StringUtilities.lastIndexOf("/", '/'));
        assertEquals(-1, StringUtilities.lastIndexOf("abc", 'z'));
    }

    // ----------------------------------------------------------------------
    // encode / decode
    // ----------------------------------------------------------------------
    @Test
    public void testEncodeDecodeRoundTrip() {
        byte[] original = new byte[] { (byte)0x00, (byte)0x7F, (byte)0x80, (byte)0xFF };
        String encoded = StringUtilities.encode(original);
        assertEquals("007F80FF", encoded);
        byte[] decoded = StringUtilities.decode(encoded);
        assertArrayEquals(original, decoded);

        // odd‑length string should return null
        assertNull(StringUtilities.decode("ABC"));
    }

    // ----------------------------------------------------------------------
    // count overloads
    // ----------------------------------------------------------------------
    @Test
    public void testCountMethods() {
        assertEquals(3, StringUtilities.count("banana", 'a'));
        assertEquals(2, StringUtilities.count("aaaa", "aa"));
        // overlapping occurrences: "aaa" contains "aa" twice (positions 0 and 1)
        assertEquals(2, StringUtilities.count("aaa", "aa"));
        // token not present
        assertEquals(0, StringUtilities.count("abc", "d"));
        // null handling
        assertEquals(0, StringUtilities.count(null, "a"));
        assertEquals(0, StringUtilities.count("abc", null));
        // empty token or source
        assertEquals(0, StringUtilities.count("", "a"));
        assertEquals(0, StringUtilities.count("abc", ""));
    }

    // ----------------------------------------------------------------------
    // wildcardToRegexString
    // ----------------------------------------------------------------------
    @Test
    public void testWildcardToRegexString() {
        String pattern = StringUtilities.wildcardToRegexString("file-?.txt");
        assertEquals("^file-..txt$", pattern);
        assertTrue("file-a.txt".matches(pattern));
        assertFalse("file-12.txt".matches(pattern));

        String escaped = StringUtilities.wildcardToRegexString("data[1]*.csv");
        assertEquals("^data\\[1\\].*\\.csv$", escaped);
        assertTrue("data[1]XYZ.csv".matches(escaped));
    }

    // ----------------------------------------------------------------------
    // Levenshtein distance
    // ----------------------------------------------------------------------
    @Test
    public void testLevenshteinDistance() {
        assertEquals(0, StringUtilities.levenshteinDistance("", ""));
        assertEquals(3, StringUtilities.levenshteinDistance("kitten", "sitting"));
        assertEquals(2, StringUtilities.levenshteinDistance("flaw", "lawn"));
        // null handling
        assertEquals(5, StringUtilities.levenshteinDistance(null, "hello"));
        assertEquals(5, StringUtilities.levenshteinDistance("hello", null));
        assertEquals(0, StringUtilities.levenshteinDistance(null, null));
    }

    // ----------------------------------------------------------------------
    // Damerau‑Levenshtein distance
    // ----------------------------------------------------------------------
    @Test
    public void testDamerauLevenshteinDistance() {
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("", ""));
        assertEquals(2, StringUtilities.damerauLevenshteinDistance("book", "back")); // transposition + substitution
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("ab", "ba")); // simple transposition
        // null handling
        assertEquals(4, StringUtilities.damerauLevenshteinDistance(null, "test"));
        assertEquals(4, StringUtilities.damerauLevenshteinDistance("test", null));
    }

    // ----------------------------------------------------------------------
    // Random string generation
    // ----------------------------------------------------------------------
    @Test
    public void testRandomStringGenerationDeterministic() {
        Random rand = new Random(12345L);
        String s = StringUtilities.getRandomString(rand, 5, 5);
        assertEquals(5, s.length());
        // first character must be uppercase, rest lowercase
        assertTrue(Character.isUpperCase(s.charAt(0)));
        for (int i = 1; i < s.length(); i++) {
            assertTrue(Character.isLowerCase(s.charAt(i)));
        }

        // deterministic second call
        String s2 = StringUtilities.getRandomString(new Random(12345L), 5, 5);
        assertEquals(s, s2);
    }

    @Test
    public void testGetRandomChar() {
        Random rand = new Random(0);
        assertEquals("A", StringUtilities.getRandomChar(rand, true));
        assertEquals("a", StringUtilities.getRandomChar(rand, false));
    }

    // ----------------------------------------------------------------------
    // Encoding / decoding of Strings and UTF‑8 helpers
    // ----------------------------------------------------------------------
    @Test
    public void testGetBytesAndCreateString() {
        String original = "café";
        byte[] utf8 = StringUtilities.getUTF8Bytes(original);
        assertNotNull(utf8);
        String roundTrip = StringUtilities.createUtf8String(utf8);
        assertEquals(original, roundTrip);

        // custom encoding (UTF-8 again, but via generic methods)
        byte[] bytes = StringUtilities.getBytes(original, "UTF-8");
        assertArrayEquals(utf8, bytes);
        String created = StringUtilities.createString(bytes, "UTF-8");
        assertEquals(original, created);
    }

    // ----------------------------------------------------------------------
    // hashCodeIgnoreCase
    // ----------------------------------------------------------------------
    @Test
    public void testHashCodeIgnoreCase() {
        String a = "TestString";
        String b = "teststring";
        assertEquals(StringUtilities.hashCodeIgnoreCase(a), StringUtilities.hashCodeIgnoreCase(b));
        assertEquals(0, StringUtilities.hashCodeIgnoreCase(null));
    }

    // ----------------------------------------------------------------------
    // trim family
    // ----------------------------------------------------------------------
    @Test
    public void testTrimMethods() {
        assertEquals("abc", StringUtilities.trim("  abc  "));
        assertNull(StringUtilities.trim(null));

        assertEquals("abc", StringUtilities.trimToEmpty("  abc  "));
        assertEquals(StringUtilities.EMPTY, StringUtilities.trimToEmpty(null));

        assertEquals("abc", StringUtilities.trimToNull("  abc  "));
        assertNull(StringUtilities.trimToNull("   "));
        assertNull(StringUtilities.trimToNull(null));

        assertEquals("default", StringUtilities.trimEmptyToDefault("   ", "default"));
        assertEquals("value", StringUtilities.trimEmptyToDefault("value", "default"));
        assertEquals("default", StringUtilities.trimEmptyToDefault(null, "default"));
    }

    // ----------------------------------------------------------------------
    // removeLeadingAndTrailingQuotes
    // ----------------------------------------------------------------------
    @Test
    public void testRemoveLeadingAndTrailingQuotes() {
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"text\""));
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"text\"\""));
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"\"text\"\"\""));
        assertEquals("text with \"quotes\" inside", StringUtilities.removeLeadingAndTrailingQuotes("\"text with \"quotes\" inside\""));
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes("\"\""));
        assertNull(StringUtilities.removeLeadingAndTrailingQuotes(null));
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes(""));
    }

    // ----------------------------------------------------------------------
    // commaSeparatedStringToSet
    // ----------------------------------------------------------------------
    @Test
    public void testCommaSeparatedStringToSet() {
        Set<String> set = StringUtilities.commaSeparatedStringToSet("apple, banana, apple, ,  ,cherry");
        assertThat(set, containsInAnyOrder("apple", "banana", "cherry"));
        assertTrue(StringUtilities.commaSeparatedStringToSet(null).isEmpty());
        assertTrue(StringUtilities.commaSeparatedStringToSet("   ").isEmpty());
    }

    // ----------------------------------------------------------------------
    // Additional edge cases for regionMatches (null checks)
    // ----------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testRegionMatchesNullCsThrows() {
        // The implementation explicitly throws via Convention.throwIfNull
        // We simulate that by passing null for cs; it should result in NPE.
        StringUtilities.regionMatches(null, true, 0, "abc", 0, 1);
    }

    @Test(expected = NullPointerException.class)
    public void testRegionMatchesNullSubstringThrows() {
        StringUtilities.regionMatches("abc", true, 0, null, 0, 1);
    }
}
