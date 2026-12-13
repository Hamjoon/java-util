package com.cedarsoftware.util;

import org.junit.Test;
import java.util.Random;
import java.util.Set;
import java.util.HashSet;
import java.util.Collections;

import static org.junit.Assert.*;

public class StringUtilitiesTest {

    /* ----------------------------------------------------------------------
     *  List of public methods (extracted from StringUtilities)
     * ----------------------------------------------------------------------
     *
     * public static boolean equals(CharSequence cs1, CharSequence cs2)
     * public static boolean equals(String s1, String s2)
     * public static boolean equalsIgnoreCase(CharSequence cs1, CharSequence cs2)
     * public static boolean equalsIgnoreCase(String s1, String s2)
     * public static boolean equalsWithTrim(String s1, String s2)
     * public static boolean equalsIgnoreCaseWithTrim(String s1, String s2)
     * public static boolean isEmpty(CharSequence cs)
     * public static boolean isEmpty(String s)
     * public static boolean isWhitespace(CharSequence cs)
     * public static boolean hasContent(String s)
     * public static int length(CharSequence cs)
     * public static int length(String s)
     * public static int trimLength(String s)
     * public static int lastIndexOf(String path, char ch)
     * public static byte[] decode(String s)
     * public static String encode(byte[] bytes)
     * public static int count(String s, char c)
     * public static int count(CharSequence content, CharSequence token)
     * public static String wildcardToRegexString(String wildcard)
     * public static int levenshteinDistance(CharSequence s, CharSequence t)
     * public static int damerauLevenshteinDistance(CharSequence source, CharSequence target)
     * public static String getRandomString(Random random, int minLen, int maxLen)
     * public static String getRandomChar(Random random, boolean upper)
     * public static byte[] getBytes(String s, String encoding)
     * @Deprecated public static String createUtf8String(byte[] bytes)
     * public static String createUTF8String(byte[] bytes)
     * public static byte[] getUTF8Bytes(String s)
     * public static String createString(byte[] bytes, String encoding)
     * public static int hashCodeIgnoreCase(String s)
     * public static String trim(String str)
     * public static String trimToEmpty(String value)
     * public static String trimToNull(String value)
     * public static String trimEmptyToDefault(String value, String defaultValue)
     * public static String removeLeadingAndTrailingQuotes(String input)
     * public static Set<String> commaSeparatedStringToSet(String commaSeparatedString)
     */

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testEqualsCharSequence() {
        assertTrue(StringUtilities.equals("abc", "abc"));
        assertFalse(StringUtilities.equals("abc", "abC"));
        assertTrue(StringUtilities.equals(new StringBuilder("xyz"), new StringBuilder("xyz")));
        assertFalse(StringUtilities.equals(new StringBuilder("xyz"), new StringBuilder("xyZ")));
        assertTrue(StringUtilities.equals(null, null));
        assertFalse(StringUtilities.equals(null, "notnull"));
        assertFalse(StringUtilities.equals("notnull", null));
    }

    @Test
    public void testEqualsString() {
        assertTrue(StringUtilities.equals("hello", "hello"));
        assertFalse(StringUtilities.equals("hello", "Hello"));
        assertTrue(StringUtilities.equals((String) null, (String) null));
        assertFalse(StringUtilities.equals((String) null, "x"));
    }

    @Test
    public void testEqualsIgnoreCase() {
        assertTrue(StringUtilities.equalsIgnoreCase("AbC", "aBc"));
        assertTrue(StringUtilities.equalsIgnoreCase(new StringBuilder("Test"), new StringBuilder("tEST")));
        assertFalse(StringUtilities.equalsIgnoreCase("abc", "ab"));
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));
        assertFalse(StringUtilities.equalsIgnoreCase(null, "x"));
    }

    @Test
    public void testEqualsWithTrim() {
        assertTrue(StringUtilities.equalsWithTrim("  abc  ", "abc"));
        assertFalse(StringUtilities.equalsWithTrim(" abc ", "ab"));
        assertTrue(StringUtilities.equalsWithTrim(null, null));
        assertFalse(StringUtilities.equalsWithTrim(null, "x"));
    }

    @Test
    public void testEqualsIgnoreCaseWithTrim() {
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("  AbC  ", "abc"));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("  abc  ", "ab"));
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim(null, null));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim(null, "x"));
    }

    @Test
    public void testIsEmptyAndIsWhitespace() {
        assertTrue(StringUtilities.isEmpty((String) null));
        assertTrue(StringUtilities.isEmpty(""));
        assertTrue(StringUtilities.isEmpty("   "));
        assertFalse(StringUtilities.isEmpty(" a "));
        assertTrue(StringUtilities.isWhitespace(null));
        assertTrue(StringUtilities.isWhitespace("\t\n"));
        assertFalse(StringUtilities.isWhitespace("x"));
    }

    @Test
    public void testHasContent() {
        assertFalse(StringUtilities.hasContent(null));
        assertFalse(StringUtilities.hasContent("   "));
        assertTrue(StringUtilities.hasContent("  x "));
    }

    @Test
    public void testLength() {
        assertEquals(0, StringUtilities.length((String) null));
        assertEquals(0, StringUtilities.length((CharSequence) null));
        assertEquals(5, StringUtilities.length("Hello"));
        assertEquals(5, StringUtilities.length(new StringBuilder("Hello")));
    }

    @Test
    public void testTrimLength() {
        assertEquals(0, StringUtilities.trimLength(null));
        assertEquals(0, StringUtilities.trimLength("   "));
        assertEquals(4, StringUtilities.trimLength("  test  "));
    }

    @Test
    public void testLastIndexOf() {
        assertEquals(-1, StringUtilities.lastIndexOf(null, '/'));
        assertEquals(-1, StringUtilities.lastIndexOf("abc", 'z'));
        assertEquals(2, StringUtilities.lastIndexOf("abca", 'a'));
    }

    @Test
    public void testEncodeDecode() {
        byte[] original = new byte[] { (byte)0xAB, (byte)0x01, (byte)0xFF };
        String encoded = StringUtilities.encode(original);
        assertEquals("AB01FF", encoded);
        byte[] decoded = StringUtilities.decode(encoded);
        assertArrayEquals(original, decoded);
    }

    @Test
    public void testDecodeOddLengthReturnsNull() {
        assertNull(StringUtilities.decode("ABC")); // odd length
    }

    @Test
    public void testCountMethods() {
        assertEquals(3, StringUtilities.count("banana", 'a'));
        assertEquals(0, StringUtilities.count(null, 'a'));
        assertEquals(0, StringUtilities.count("abc", null));

        assertEquals(2, StringUtilities.count("aaa", "aa")); // overlapping
        assertEquals(0, StringUtilities.count("", "a"));
        assertEquals(0, StringUtilities.count("abc", ""));
        assertEquals(0, StringUtilities.count(null, "a"));
        assertEquals(0, StringUtilities.count("abc", null));
    }

    @Test
    public void testWildcardToRegexString() {
        String regex = StringUtilities.wildcardToRegexString("file-?.*");
        assertEquals("^file-..*$", regex);
        // Verify that special regex chars are escaped
        assertEquals("^\\(test\\)\\[\\]$", StringUtilities.wildcardToRegexString("(test)[]"));
    }

    @Test
    public void testLevenshteinDistance() {
        assertEquals(0, StringUtilities.levenshteinDistance("", ""));
        assertEquals(3, StringUtilities.levenshteinDistance("kitten", "sitting"));
        assertEquals(2, StringUtilities.levenshteinDistance(null, "ab"));
        assertEquals(2, StringUtilities.levenshteinDistance("ab", null));
        assertEquals(0, StringUtilities.levenshteinDistance("same", "same"));
    }

    @Test
    public void testDamerauLevenshteinDistance() {
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("", ""));
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("ca", "ac")); // transposition
        assertEquals(2, StringUtilities.damerauLevenshteinDistance("book", "back"));
        assertEquals(2, StringUtilities.damerauLevenshteinDistance(null, "ab"));
        assertEquals(2, StringUtilities.damerauLevenshteinDistance("ab", null));
    }

    @Test
    public void testGetRandomStringAndChar() {
        Random random = new Random(12345L);
        String s = StringUtilities.getRandomString(random, 5, 5);
        assertEquals(5, s.length());
        assertTrue(Character.isUpperCase(s.charAt(0)));
        for (int i = 1; i < s.length(); i++) {
            assertTrue(Character.isLowerCase(s.charAt(i)));
        }

        // reset random to same seed to get deterministic char
        random = new Random(12345L);
        String upper = StringUtilities.getRandomChar(random, true);
        assertEquals(1, upper.length());
        assertTrue(Character.isUpperCase(upper.charAt(0)));

        random = new Random(12345L);
        String lower = StringUtilities.getRandomChar(random, false);
        assertEquals(1, lower.length());
        assertTrue(Character.isLowerCase(lower.charAt(0)));
    }

    @Test
    public void testGetBytesSupportedEncoding() throws Exception {
        byte[] bytes = StringUtilities.getBytes("test", "UTF-8");
        assertArrayEquals("test".getBytes("UTF-8"), bytes);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetBytesUnsupportedEncoding() {
        StringUtilities.getBytes("test", "UNSUPPORTED-ENCODING");
    }

    @Test
    public void testCreateUtf8StringDeprecatedAndNew() {
        byte[] data = "hello".getBytes(StandardCharsets.UTF_8);
        assertEquals("hello", StringUtilities.createUtf8String(data));
        assertEquals("hello", StringUtilities.createUTF8String(data));
        assertNull(StringUtilities.createUtf8String(null));
        assertNull(StringUtilities.createUTF8String(null));
    }

    @Test
    public void testGetUTF8Bytes() {
        byte[] bytes = StringUtilities.getUTF8Bytes("abc");
        assertArrayEquals("abc".getBytes(StandardCharsets.UTF_8), bytes);
        assertNull(StringUtilities.getUTF8Bytes(null));
    }

    @Test
    public void testCreateStringSupportedEncoding() {
        byte[] data = "xyz".getBytes(StandardCharsets.UTF_8);
        String s = StringUtilities.createString(data, "UTF-8");
        assertEquals("xyz", s);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateStringUnsupportedEncoding() {
        StringUtilities.createString("abc".getBytes(StandardCharsets.UTF_8), "NO-SUCH-ENC");
    }

    @Test
    public void testHashCodeIgnoreCase() {
        assertEquals(0, StringUtilities.hashCodeIgnoreCase(null));

        String a = "AbCdeF";
        String b = "aBcDeF";
        assertEquals(StringUtilities.hashCodeIgnoreCase(a), StringUtilities.hashCodeIgnoreCase(b));

        // Different strings should (almost certainly) have different hash codes
        assertNotEquals(StringUtilities.hashCodeIgnoreCase("abc"), StringUtilities.hashCodeIgnoreCase("abd"));
    }

    @Test
    public void testTrimMethods() {
        assertNull(StringUtilities.trim(null));
        assertEquals("abc", StringUtilities.trim("  abc  "));

        assertEquals("", StringUtilities.trimToEmpty(null));
        assertEquals("", StringUtilities.trimToEmpty("   "));

        assertNull(StringUtilities.trimToNull(null));
        assertNull(StringUtilities.trimToNull("   "));
        assertEquals("x", StringUtilities.trimToNull("  x  "));

        assertEquals("default", StringUtilities.trimEmptyToDefault(null, "default"));
        assertEquals("default", StringUtilities.trimEmptyToDefault("   ", "default"));
        assertEquals("value", StringUtilities.trimEmptyToDefault("  value  ", "default"));
    }

    @Test
    public void testRemoveLeadingAndTrailingQuotes() {
        assertNull(StringUtilities.removeLeadingAndTrailingQuotes(null));
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes(""));
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"text\""));
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"\"text\"\"\""));
        assertEquals("text \"inner\" quotes", StringUtilities.removeLeadingAndTrailingQuotes("\"text \"inner\" quotes\""));
        assertEquals("noquotes", StringUtilities.removeLeadingAndTrailingQuotes("noquotes"));
    }

    @Test
    public void testCommaSeparatedStringToSet() {
        Set<String> empty = StringUtilities.commaSeparatedStringToSet(null);
        assertTrue(empty.isEmpty());

        empty = StringUtilities.commaSeparatedStringToSet("   ");
        assertTrue(empty.isEmpty());

        Set<String> result = StringUtilities.commaSeparatedStringToSet("a, b ,c, a, , ");
        Set<String> expected = new HashSet<>();
        Collections.addAll(expected, "a", "b", "c");
        assertEquals(expected, result);
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case and exception tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testEqualsRegionMatchesNegativeParameters() {
        // regionMatches is private static, exercised indirectly via equalsIgnoreCase
        // Provide CharSequences with length 0 and request comparison – should return true
        assertTrue(StringUtilities.equalsIgnoreCase("", ""));
        // Different lengths – should be false without throwing
        assertFalse(StringUtilities.equalsIgnoreCase("a", ""));
    }

    @Test
    public void testDecodeInvalidHexCharacters() {
        // Non‑hex characters become -1 via Character.digit, resulting in unexpected bytes;
        // the method does not validate, so we just ensure it does not throw
        byte[] result = StringUtilities.decode("ZZ");
        // Character.digit('Z',16) == -1, so hi = -1, lo = -1 => byte = (byte) ((-1)*16 + (-1)) = (byte) -17
        assertEquals(1, result.length);
        assertEquals((byte)-17, result[0]);
    }

    @Test
    public void testWildcardEscapingAllSpecialChars() {
        String specials = "()*[]$.^{}|\\";
        String regex = StringUtilities.wildcardToRegexString(specials);
        // Each special char should be escaped with a backslash
        StringBuilder expected = new StringBuilder("^");
        for (char c : specials.toCharArray()) {
            expected.append('\\').append(c);
        }
        expected.append('$');
        assertEquals(expected.toString(), regex);
    }

    @Test
    public void testLevenshteinDistanceWithUnicode() {
        // Ensure method works with characters outside BMP (e.g., emojis)
        String s1 = "😀a";
        String s2 = "😀b";
        assertEquals(1, StringUtilities.levenshteinDistance(s1, s2));
    }

    @Test
    public void testDamerauLevenshteinDistanceWithRepeatedChars() {
        // Example where transposition is not applicable
        assertEquals(2, StringUtilities.damerauLevenshteinDistance("ab", "ba")); // transposition =1
        // Actually transposition should be 1
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("ab", "ba"));
    }

    @Test
    public void testGetRandomStringLengthBoundaries() {
        Random r = new Random(0);
        String s = StringUtilities.getRandomString(r, 0, 0);
        assertEquals(0, s.length());

        s = StringUtilities.getRandomString(r, 1, 1);
        assertEquals(1, s.length());
        assertTrue(Character.isUpperCase(s.charAt(0)));
    }

    @Test
    public void testCreateStringNullBytes() {
        assertNull(StringUtilities.createString(null, "UTF-8"));
    }

    @Test
    public void testTrimEmptyToDefaultWhenValueIsNonEmpty() {
        String result = StringUtilities.trimEmptyToDefault("  hello  ", "default");
        assertEquals("hello", result);
    }

    @Test
    public void testRemoveLeadingAndTrailingQuotesWithOnlyQuotes() {
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes("\"\"\""));
    }
}
