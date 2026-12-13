package com.cedarsoftware.util;

import org.junit.Test;
import java.util.*;
import java.util.Random;
import static org.junit.Assert.*;

public class StringUtilitiesTest {

    /* ----------------------------------------------------------------------
     *  Public method signatures (extracted from StringUtilities)
     * ---------------------------------------------------------------------- */
    // boolean equals(CharSequence, CharSequence)
    // boolean equals(String, String)
    // boolean equalsIgnoreCase(CharSequence, CharSequence)
    // boolean equalsIgnoreCase(String, String)
    // boolean equalsWithTrim(String, String)
    // boolean equalsIgnoreCaseWithTrim(String, String)
    // boolean isEmpty(CharSequence)
    // boolean isEmpty(String)
    // boolean isWhitespace(CharSequence)
    // boolean hasContent(String)
    // int length(CharSequence)
    // int length(String)
    // int trimLength(String)
    // int lastIndexOf(String, char)
    // byte[] decode(String)
    // String encode(byte[])
    // int count(String, char)
    // int count(CharSequence, CharSequence)
    // String wildcardToRegexString(String)
    // int levenshteinDistance(CharSequence, CharSequence)
    // int damerauLevenshteinDistance(CharSequence, CharSequence)
    // String getRandomString(Random, int, int)
    // String getRandomChar(Random, boolean)
    // byte[] getBytes(String, String)
    // String createUtf8String(byte[])
    // byte[] getUTF8Bytes(String)
    // String createString(byte[], String)
    // String createUTF8String(byte[])
    // int hashCodeIgnoreCase(String)
    // String trim(String)
    // String trimToEmpty(String)
    // String trimToNull(String)
    // String trimEmptyToDefault(String, String)
    // String removeLeadingAndTrailingQuotes(String)
    // Set<String> commaSeparatedStringToSet(String)

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testEqualsCharSequence() {
        assertTrue(StringUtilities.equals("abc", "abc"));
        assertFalse(StringUtilities.equals("abc", "ABC"));
        assertTrue(StringUtilities.equals((CharSequence) null, (CharSequence) null));
        assertFalse(StringUtilities.equals((CharSequence) null, "abc"));
        assertFalse(StringUtilities.equals("abc", (CharSequence) null));
    }

    @Test
    public void testEqualsString() {
        assertTrue(StringUtilities.equals("hello", "hello"));
        assertFalse(StringUtilities.equals("hello", "world"));
    }

    @Test
    public void testEqualsIgnoreCaseCharSequence() {
        assertTrue(StringUtilities.equalsIgnoreCase("abc", "ABC"));
        assertFalse(StringUtilities.equalsIgnoreCase("abc", "AB"));
        assertTrue(StringUtilities.equalsIgnoreCase((CharSequence) null, (CharSequence) null));
        assertFalse(StringUtilities.equalsIgnoreCase((CharSequence) null, "abc"));
    }

    @Test
    public void testEqualsIgnoreCaseString() {
        assertTrue(StringUtilities.equalsIgnoreCase("Java", "java"));
        assertFalse(StringUtilities.equalsIgnoreCase("Java", "Jav"));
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
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("  Foo  ", "fOo"));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("foo", "bar"));
    }

    @Test
    public void testIsEmptyAndIsWhitespace() {
        assertTrue(StringUtilities.isEmpty((CharSequence) null));
        assertTrue(StringUtilities.isEmpty(""));
        assertTrue(StringUtilities.isEmpty("   "));
        assertFalse(StringUtilities.isEmpty(" a "));
        assertTrue(StringUtilities.isEmpty((String) null));
        assertTrue(StringUtilities.isWhitespace("\t\n\r"));
        assertFalse(StringUtilities.isWhitespace("x"));
    }

    @Test
    public void testHasContent() {
        assertFalse(StringUtilities.hasContent(null));
        assertFalse(StringUtilities.hasContent("   "));
        assertTrue(StringUtilities.hasContent("  a "));
    }

    @Test
    public void testLength() {
        assertEquals(0, StringUtilities.length((CharSequence) null));
        assertEquals(3, StringUtilities.length("abc"));
        assertEquals(0, StringUtilities.length((String) null));
    }

    @Test
    public void testTrimLength() {
        assertEquals(0, StringUtilities.trimLength(null));
        assertEquals(3, StringUtilities.trimLength("  abc  "));
    }

    @Test
    public void testLastIndexOf() {
        assertEquals(-1, StringUtilities.lastIndexOf(null, '/'));
        assertEquals(5, StringUtilities.lastIndexOf("a/b/c/d/e/f", '/'));
    }

    @Test
    public void testEncodeDecode() {
        byte[] data = new byte[] { (byte)0x0F, (byte)0xA5, (byte)0x00 };
        String encoded = StringUtilities.encode(data);
        assertEquals("0FA500", encoded);
        byte[] decoded = StringUtilities.decode(encoded);
        assertArrayEquals(data, decoded);
    }

    @Test
    public void testDecodeOddLengthReturnsNull() {
        assertNull(StringUtilities.decode("ABC")); // odd length
    }

    @Test
    public void testCountCharAndToken() {
        assertEquals(3, StringUtilities.count("banana", 'a'));
        assertEquals(2, StringUtilities.count("ababab", "ab"));
        assertEquals(0, StringUtilities.count(null, "a"));
        assertEquals(0, StringUtilities.count("test", null));
        assertEquals(0, StringUtilities.count("", "a"));
        assertEquals(0, StringUtilities.count("test", ""));
    }

    @Test
    public void testWildcardToRegexString() {
        String pattern = "*test?.(java|txt)";
        String regex = StringUtilities.wildcardToRegexString(pattern);
        assertEquals("^.*test.\\.(java|txt)$", regex);
    }

    @Test
    public void testLevenshteinDistance() {
        assertEquals(0, StringUtilities.levenshteinDistance("", ""));
        assertEquals(3, StringUtilities.levenshteinDistance("kitten", "sitting"));
        assertEquals(2, StringUtilities.levenshteinDistance(null, "ab"));
        assertEquals(2, StringUtilities.levenshteinDistance("ab", null));
    }

    @Test
    public void testDamerauLevenshteinDistance() {
        // Simple transposition case: "ab" -> "ba"
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("ab", "ba"));
        // No transposition
        assertEquals(2, StringUtilities.damerauLevenshteinDistance("ab", "cd"));
        // Null handling
        assertEquals(3, StringUtilities.damerauLevenshteinDistance(null, "abc"));
    }

    @Test
    public void testGetRandomStringLengthAndCase() {
        Random rnd = new Random(12345L);
        String random = StringUtilities.getRandomString(rnd, 5, 10);
        assertTrue(random.length() >= 5 && random.length() <= 10);
        assertTrue(Character.isUpperCase(random.charAt(0)));
        // Ensure all other chars are lowercase
        for (int i = 1; i < random.length(); i++) {
            assertTrue(Character.isLowerCase(random.charAt(i)));
        }
    }

    @Test
    public void testGetRandomCharUpperAndLower() {
        Random rnd = new Random(42L);
        String upper = StringUtilities.getRandomChar(rnd, true);
        String lower = StringUtilities.getRandomChar(rnd, false);
        assertEquals(1, upper.length());
        assertEquals(1, lower.length());
        assertTrue(Character.isUpperCase(upper.charAt(0)));
        assertTrue(Character.isLowerCase(lower.charAt(0)));
    }

    @Test
    public void testGetBytesSupportedEncoding() throws Exception {
        byte[] utf8 = StringUtilities.getBytes("test", "UTF-8");
        assertNotNull(utf8);
        assertArrayEquals("test".getBytes("UTF-8"), utf8);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetBytesUnsupportedEncodingThrows() {
        StringUtilities.getBytes("test", "UNSUPPORTED-ENCODING");
    }

    @Test
    public void testCreateUtf8StringAndGetUTF8Bytes() {
        byte[] bytes = {65, 66, 67}; // "ABC"
        String s = StringUtilities.createUtf8String(bytes);
        assertEquals("ABC", s);
        assertArrayEquals(bytes, StringUtilities.getUTF8Bytes("ABC"));
    }

    @Test
    public void testCreateStringWithEncoding() {
        String original = "café";
        byte[] utf8 = original.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        String reconstructed = StringUtilities.createString(utf8, "UTF-8");
        assertEquals(original, reconstructed);
    }

    @Test
    public void testHashCodeIgnoreCase() {
        String s1 = "AbC";
        String s2 = "aBc";
        assertEquals(StringUtilities.hashCodeIgnoreCase(s1), StringUtilities.hashCodeIgnoreCase(s2));
        assertEquals(0, StringUtilities.hashCodeIgnoreCase(null));
    }

    @Test
    public void testTrimMethods() {
        assertNull(StringUtilities.trim(null));
        assertEquals("abc", StringUtilities.trim("  abc  "));
        assertEquals("", StringUtilities.trimToEmpty(null));
        assertEquals("", StringUtilities.trimToEmpty("  "));
        assertNull(StringUtilities.trimToNull("   "));
        assertEquals("xyz", StringUtilities.trimToNull("  xyz  "));
        assertEquals("default", StringUtilities.trimEmptyToDefault(null, "default"));
        assertEquals("default", StringUtilities.trimEmptyToDefault("   ", "default"));
        assertEquals("value", StringUtilities.trimEmptyToDefault("value", "default"));
    }

    @Test
    public void testRemoveLeadingAndTrailingQuotes() {
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"text\""));
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"text\"\""));
        assertEquals("text with \"quotes\" inside", StringUtilities.removeLeadingAndTrailingQuotes("\"text with \"quotes\" inside\""));
        assertNull(StringUtilities.removeLeadingAndTrailingQuotes(null));
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes(""));
    }

    @Test
    public void testCommaSeparatedStringToSet() {
        Set<String> empty = StringUtilities.commaSeparatedStringToSet(null);
        assertTrue(empty.isEmpty());

        Set<String> result = StringUtilities.commaSeparatedStringToSet(" apple , banana, ,  ,apple,  cherry ");
        assertEquals(3, result.size());
        assertTrue(result.containsAll(Arrays.asList("apple", "banana", "cherry")));
    }

    /* ----------------------------------------------------------------------
     *  Edge case & exception tests not covered above
     * ---------------------------------------------------------------------- */

    @Test
    public void testEqualsIgnoreCaseWithDifferentLengths() {
        // Different lengths should be false even if case matches partially
        assertFalse(StringUtilities.equalsIgnoreCase("abc", "ab"));
    }

    @Test
    public void testCountOverlappingTokens() {
        // "aaa" contains "aa" twice overlapping
        assertEquals(2, StringUtilities.count("aaa", "aa"));
    }

    @Test
    public void testWildcardToRegexStringEscapesSpecialChars() {
        String pattern = "file(1).txt";
        String regex = StringUtilities.wildcardToRegexString(pattern);
        assertEquals("^file\\(1\\)\\.txt$", regex);
    }

    @Test
    public void testLevenshteinDistanceWithEmptyStrings() {
        assertEquals(5, StringUtilities.levenshteinDistance("", "hello"));
        assertEquals(5, StringUtilities.levenshteinDistance("hello", ""));
    }

    @Test
    public void testDamerauLevenshteinDistanceComplex() {
        // Example from Wikipedia: "ca" -> "abc"
        assertEquals(2, StringUtilities.damerauLevenshteinDistance("ca", "abc"));
    }

    @Test
    public void testGetRandomStringZeroLengthRange() {
        Random rnd = new Random(1L);
        String s = StringUtilities.getRandomString(rnd, 0, 0);
        assertEquals(0, s.length());
    }

    @Test
    public void testDecodeInvalidHexCharacters() {
        // Character.digit returns -1 for non-hex characters, leading to negative values.
        // The method does not validate, but we can still ensure it returns a byte array.
        byte[] result = StringUtilities.decode("zz");
        // 'z' digit is 35, so hi=35, lo=35 => 35*16+35 = 595 -> (byte)595 = 83
        assertNotNull(result);
        assertEquals(1, result.length);
        assertEquals((byte)83, result[0]);
    }

    @Test
    public void testTrimEmptyToDefaultWithNonEmptyDefault() {
        String val = StringUtilities.trimEmptyToDefault("   ", "fallback");
        assertEquals("fallback", val);
    }

    @Test
    public void testRemoveLeadingAndTrailingQuotesOnlyQuotes() {
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes("\"\"\""));
    }
}
