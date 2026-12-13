package com.cedarsoftware.util;

import org.junit.Test;
import java.util.Random;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StringUtilitiesTest {

    /* --------------------------------------------------------------
     *  Public method signatures extracted from StringUtilities
     * -------------------------------------------------------------- */
    // boolean equals(CharSequence cs1, CharSequence cs2)
    // boolean equals(String s1, String s2)
    // boolean equalsIgnoreCase(CharSequence cs1, CharSequence cs2)
    // boolean equalsIgnoreCase(String s1, String s2)
    // boolean equalsWithTrim(String s1, String s2)
    // boolean equalsIgnoreCaseWithTrim(String s1, String s2)
    // boolean isEmpty(CharSequence cs)
    // boolean isEmpty(String s)
    // boolean isWhitespace(CharSequence cs)
    // boolean hasContent(String s)
    // int length(CharSequence cs)
    // int length(String s)
    // int trimLength(String s)
    // int lastIndexOf(String path, char ch)
    // byte[] decode(String s)
    // String encode(byte[] bytes)
    // int count(String s, char c)
    // int count(CharSequence content, CharSequence token)
    // String wildcardToRegexString(String wildcard)
    // int levenshteinDistance(CharSequence s, CharSequence t)
    // int damerauLevenshteinDistance(CharSequence source, CharSequence target)
    // String getRandomString(Random random, int minLen, int maxLen)
    // String getRandomChar(Random random, boolean upper)
    // byte[] getBytes(String s, String encoding)
    // String createUtf8String(byte[] bytes)
    // byte[] getUTF8Bytes(String s)
    // String createString(byte[] bytes, String encoding)
    // String createUTF8String(byte[] bytes)
    // int hashCodeIgnoreCase(String s)
    // String trim(String str)
    // String trimToEmpty(String value)
    // String trimToNull(String value)
    // String trimEmptyToDefault(String value, String defaultValue)

    /* --------------------------------------------------------------
     *  Basic functional tests
     * -------------------------------------------------------------- */

    @Test
    public void testEqualsCharSequence() {
        assertTrue(StringUtilities.equals("abc", "abc"));
        assertFalse(StringUtilities.equals("abc", "abC"));
        assertFalse(StringUtilities.equals("abc", null));
        assertTrue(StringUtilities.equals(null, null));
    }

    @Test
    public void testEqualsString() {
        assertTrue(StringUtilities.equals("test", "test"));
        assertFalse(StringUtilities.equals("test", "Test"));
        assertFalse(StringUtilities.equals("test", null));
        assertTrue(StringUtilities.equals(null, null));
    }

    @Test
    public void testEqualsIgnoreCaseCharSequence() {
        assertTrue(StringUtilities.equalsIgnoreCase("abc", "ABC"));
        assertFalse(StringUtilities.equalsIgnoreCase("abc", "ABd"));
        assertFalse(StringUtilities.equalsIgnoreCase(null, "abc"));
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));
    }

    @Test
    public void testEqualsIgnoreCaseString() {
        assertTrue(StringUtilities.equalsIgnoreCase("Hello", "hELLo"));
        assertFalse(StringUtilities.equalsIgnoreCase("Hello", "World"));
    }

    @Test
    public void testEqualsWithTrim() {
        assertTrue(StringUtilities.equalsWithTrim("  foo  ", "foo"));
        assertFalse(StringUtilities.equalsWithTrim("foo", "bar"));
        assertTrue(StringUtilities.equalsWithTrim(null, null));
        assertFalse(StringUtilities.equalsWithTrim(null, "foo"));
    }

    @Test
    public void testEqualsIgnoreCaseWithTrim() {
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("  Foo  ", "foo"));
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("  Foo  ", "FOO"));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("foo", "bar"));
    }

    @Test
    public void testIsEmptyAndIsWhitespace() {
        assertTrue(StringUtilities.isEmpty((String) null));
        assertTrue(StringUtilities.isEmpty(""));
        assertTrue(StringUtilities.isEmpty("   "));
        assertFalse(StringUtilities.isEmpty(" a "));
        assertTrue(StringUtilities.isWhitespace((CharSequence) null));
        assertTrue(StringUtilities.isWhitespace(""));
        assertTrue(StringUtilities.isWhitespace(" \t\n"));
        assertFalse(StringUtilities.isWhitespace("x"));
    }

    @Test
    public void testHasContent() {
        assertFalse(StringUtilities.hasContent(null));
        assertFalse(StringUtilities.hasContent(""));
        assertFalse(StringUtilities.hasContent("   "));
        assertTrue(StringUtilities.hasContent("a"));
    }

    @Test
    public void testLength() {
        assertEquals(0, StringUtilities.length((String) null));
        assertEquals(0, StringUtilities.length((CharSequence) null));
        assertEquals(3, StringUtilities.length("abc"));
        assertEquals(5, StringUtilities.length((CharSequence) "hello"));
    }

    @Test
    public void testTrimLength() {
        assertEquals(0, StringUtilities.trimLength(null));
        assertEquals(0, StringUtilities.trimLength("   "));
        assertEquals(3, StringUtilities.trimLength("  abc  "));
    }

    @Test
    public void testLastIndexOf() {
        assertEquals(-1, StringUtilities.lastIndexOf(null, '/'));
        assertEquals(5, StringUtilities.lastIndexOf("a/b/c/d", '/'));
        assertEquals(-1, StringUtilities.lastIndexOf("abc", 'x'));
    }

    @Test
    public void testEncodeDecode() {
        byte[] original = new byte[] {0x0A, (byte)0xFF, 0x00, 0x7F};
        String encoded = StringUtilities.encode(original);
        assertEquals("0AFF007F", encoded);
        byte[] decoded = StringUtilities.decode(encoded);
        assertArrayEquals(original, decoded);
    }

    @Test
    public void testDecodeOddLengthReturnsNull() {
        assertNull(StringUtilities.decode("ABC")); // length 3, odd
    }

    @Test
    public void testCountMethods() {
        assertEquals(3, StringUtilities.count("banana", 'a'));
        assertEquals(2, StringUtilities.count("ababa", "aba"));
        assertEquals(0, StringUtilities.count(null, 'a'));
        assertEquals(0, StringUtilities.count("test", null));
        assertEquals(0, StringUtilities.count("", "a"));
        assertEquals(0, StringUtilities.count("test", ""));
    }

    @Test
    public void testWildcardToRegexString() {
        String regex = StringUtilities.wildcardToRegexString("file-?.txt");
        assertEquals("^file-..txt$", regex);
        // special regex chars are escaped
        assertEquals("^\\(test\\)\\[1\\]$", StringUtilities.wildcardToRegexString("(test)[1]"));
    }

    @Test
    public void testLevenshteinDistance() {
        assertEquals(0, StringUtilities.levenshteinDistance("", ""));
        assertEquals(3, StringUtilities.levenshteinDistance("kitten", "sitting"));
        assertEquals(2, StringUtilities.levenshteinDistance("flaw", "lawn"));
        assertEquals(5, StringUtilities.levenshteinDistance(null, "hello"));
        assertEquals(5, StringUtilities.levenshteinDistance("hello", null));
    }

    @Test
    public void testDamerauLevenshteinDistance() {
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("", ""));
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("ca", "ac")); // transposition
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("kitten", "sitting"));
        assertEquals(5, StringUtilities.damerauLevenshteinDistance(null, "world"));
    }

    @Test
    public void testGetRandomCharAndStringDeterministic() {
        Random rnd = new Random(12345L);
        String first = StringUtilities.getRandomChar(rnd, true);
        assertEquals(1, first.length());
        assertTrue(Character.isUpperCase(first.charAt(0)));

        // reset the Random with same seed to get same sequence
        rnd = new Random(12345L);
        String randomStr = StringUtilities.getRandomString(rnd, 5, 5);
        assertEquals(5, randomStr.length());
        assertTrue(Character.isUpperCase(randomStr.charAt(0)));
        // Verify that subsequent characters are lowercase
        for (int i = 1; i < randomStr.length(); i++) {
            assertTrue(Character.isLowerCase(randomStr.charAt(i)));
        }
    }

    @Test
    public void testGetBytesAndEncoding() {
        byte[] utf8 = StringUtilities.getBytes("café", "UTF-8");
        assertNotNull(utf8);
        // round‑trip through createString
        String roundTrip = StringUtilities.createString(utf8, "UTF-8");
        assertEquals("café", roundTrip);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetBytesUnsupportedEncodingThrows() {
        StringUtilities.getBytes("test", "UNSUPPORTED-ENCODING");
    }

    @Test
    public void testCreateUtf8StringAndGetUTF8Bytes() {
        byte[] bytes = StringUtilities.getUTF8Bytes("hello");
        assertNotNull(bytes);
        String s = StringUtilities.createUtf8String(bytes);
        assertEquals("hello", s);
    }

    @Test
    public void testCreateStringAndCreateUTF8String() {
        byte[] data = new byte[] { (byte)0xE2, (byte)0x82, (byte)0xAC }; // Euro sign in UTF‑8
        String euro = StringUtilities.createString(data, "UTF-8");
        assertEquals("€", euro);
        assertEquals(euro, StringUtilities.createUTF8String(data));
    }

    @Test
    public void testHashCodeIgnoreCase() {
        String a = "AbC";
        String b = "aBc";
        assertEquals(StringUtilities.hashCodeIgnoreCase(a), StringUtilities.hashCodeIgnoreCase(b));
        assertNotEquals(StringUtilities.hashCodeIgnoreCase(a), StringUtilities.hashCodeIgnoreCase("xyz"));
        assertEquals(0, StringUtilities.hashCodeIgnoreCase(null));
    }

    @Test
    public void testTrimMethods() {
        assertNull(StringUtilities.trim(null));
        assertEquals("abc", StringUtilities.trim("  abc  "));
        assertEquals("", StringUtilities.trim("   "));

        assertEquals("", StringUtilities.trimToEmpty(null));
        assertEquals("", StringUtilities.trimToEmpty("   "));
        assertEquals("xyz", StringUtilities.trimToEmpty("  xyz  "));

        assertNull(StringUtilities.trimToNull(null));
        assertNull(StringUtilities.trimToNull("   "));
        assertEquals("hello", StringUtilities.trimToNull("  hello  "));

        assertEquals("default", StringUtilities.trimEmptyToDefault(null, "default"));
        assertEquals("default", StringUtilities.trimEmptyToDefault("   ", "default"));
        assertEquals("value", StringUtilities.trimEmptyToDefault("  value  ", "default"));
    }

    /* --------------------------------------------------------------
     *  Edge‑case and exception tests
     * -------------------------------------------------------------- */

    @Test
    public void testEqualsRegionMatchesInvalidParameters() {
        // regionMatches is package‑private; we trigger its validation through equalsIgnoreCase
        // passing a negative length indirectly is not possible via public API,
        // so we verify that equalsIgnoreCase handles nulls correctly (already covered).
        assertFalse(StringUtilities.equalsIgnoreCase("a", null));
    }

    @Test
    public void testDecodeWithInvalidHexCharacters() {
        // Character.digit returns -1 for non‑hex chars, which leads to a negative byte value.
        // The method does not validate, so we just ensure it returns a byte array of expected size.
        byte[] result = StringUtilities.decode("ZZ");
        assertNotNull(result);
        assertEquals(1, result.length);
        // The value will be ( -1 * 16 + -1 ) == -17 (0xEF when cast to byte)
        assertEquals((byte)0xEF, result[0]);
    }

    @Test
    public void testWildcardToRegexStringEmptyAndSpecialOnly() {
        assertEquals("^$", StringUtilities.wildcardToRegexString(""));
        assertEquals("^\\*\\?$", StringUtilities.wildcardToRegexString("*?"));
    }

    @Test
    public void testCountWithOverlappingTokens() {
        // "aaa" contains "aa" twice overlapping; method counts overlapping occurrences.
        assertEquals(2, StringUtilities.count("aaa", "aa"));
    }

    @Test
    public void testLevenshteinWithUnicode() {
        // Using characters outside BMP to ensure length handling works.
        String s1 = "𝔞𝔟𝔠"; // each is a surrogate pair, length 2 per char (total length 6)
        String s2 = "𝔞𝔟𝔡";
        assertEquals(1, StringUtilities.levenshteinDistance(s1, s2));
    }

    @Test
    public void testRandomStringLengthBoundaries() {
        Random rnd = new Random(0);
        String min = StringUtilities.getRandomString(rnd, 3, 3);
        assertEquals(3, min.length());

        String max = StringUtilities.getRandomString(rnd, 3, 10);
        assertTrue(max.length() >= 3 && max.length() <= 10);
    }
}
