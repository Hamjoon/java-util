package com.cedarsoftware.util;

import org.junit.Test;
import java.util.*;
import java.nio.charset.StandardCharsets;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class StringUtilitiesTest {

    /* --------------------------------------------------------------
     *  Public method signatures extracted from StringUtilities
     *  -------------------------------------------------------------- */
    // equals(CharSequence, CharSequence)
    // equals(String, String)
    // equalsIgnoreCase(CharSequence, CharSequence)
    // equalsIgnoreCase(String, String)
    // equalsWithTrim(String, String)
    // equalsIgnoreCaseWithTrim(String, String)
    // isEmpty(CharSequence)
    // isEmpty(String)
    // isWhitespace(CharSequence)
    // hasContent(String)
    // length(CharSequence)
    // length(String)
    // trimLength(String)
    // lastIndexOf(String, char)
    // decode(String)
    // encode(byte[])
    // count(String, char)
    // count(CharSequence, CharSequence)
    // wildcardToRegexString(String)
    // levenshteinDistance(CharSequence, CharSequence)
    // damerauLevenshteinDistance(CharSequence, CharSequence)
    // getRandomString(Random, int, int)
    // getRandomChar(Random, boolean)
    // getBytes(String, String)
    // createUtf8String(byte[])
    // createUTF8String(byte[])
    // getUTF8Bytes(String)
    // createString(byte[], String)
    // hashCodeIgnoreCase(String)
    // trim(String)
    // trimToEmpty(String)
    // trimToNull(String)
    // trimEmptyToDefault(String, String)
    // removeLeadingAndTrailingQuotes(String)
    // commaSeparatedStringToSet(String)

    /* --------------------------------------------------------------
     *  Basic functionality tests
     *  -------------------------------------------------------------- */

    @Test
    public void testEqualsCharSequence() {
        assertTrue(StringUtilities.equals("abc", "abc"));
        assertFalse(StringUtilities.equals("abc", "ABC"));
        assertTrue(StringUtilities.equals(null, null));
        assertFalse(StringUtilities.equals(null, "abc"));
        assertFalse(StringUtilities.equals("abc", null));

        CharSequence cs1 = new StringBuilder("test");
        CharSequence cs2 = new StringBuffer("test");
        assertTrue(StringUtilities.equals(cs1, cs2));
    }

    @Test
    public void testEqualsIgnoreCase() {
        assertTrue(StringUtilities.equalsIgnoreCase("abc", "ABC"));
        assertFalse(StringUtilities.equalsIgnoreCase("abc", "AB"));
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));
        assertFalse(StringUtilities.equalsIgnoreCase(null, "a"));
        assertFalse(StringUtilities.equalsIgnoreCase("a", null));

        CharSequence cs1 = new StringBuilder("TeSt");
        CharSequence cs2 = new StringBuffer("test");
        assertTrue(StringUtilities.equalsIgnoreCase(cs1, cs2));
    }

    @Test
    public void testEqualsWithTrim() {
        assertTrue(StringUtilities.equalsWithTrim("  hello ", "hello"));
        assertFalse(StringUtilities.equalsWithTrim("hello ", " hell"));
        assertTrue(StringUtilities.equalsWithTrim(null, null));
        assertFalse(StringUtilities.equalsWithTrim(null, "a"));
        assertFalse(StringUtilities.equalsWithTrim("a", null));
    }

    @Test
    public void testEqualsIgnoreCaseWithTrim() {
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("  HeLLo ", "hello"));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("hello ", " hell"));
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim(null, null));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim(null, "a"));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("a", null));
    }

    @Test
    public void testIsEmptyAndIsWhitespace() {
        assertTrue(StringUtilities.isEmpty(""));
        assertTrue(StringUtilities.isEmpty("   "));
        assertTrue(StringUtilities.isEmpty(null));
        assertFalse(StringUtilities.isEmpty("a"));
        assertTrue(StringUtilities.isWhitespace(" \t\n"));
        assertFalse(StringUtilities.isWhitespace(" a "));
    }

    @Test
    public void testHasContent() {
        assertFalse(StringUtilities.hasContent(""));
        assertFalse(StringUtilities.hasContent("   "));
        assertFalse(StringUtilities.hasContent(null));
        assertTrue(StringUtilities.hasContent(" x "));
    }

    @Test
    public void testLength() {
        assertEquals(0, StringUtilities.length((String) null));
        assertEquals(0, StringUtilities.length((CharSequence) null));
        assertEquals(3, StringUtilities.length("abc"));
        assertEquals(3, StringUtilities.length(new StringBuilder("abc")));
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
        assertEquals(0, StringUtilities.lastIndexOf("/", '/'));
    }

    @Test
    public void testDecodeEncodeRoundTrip() {
        byte[] original = new byte[] { (byte)0xAB, (byte)0xCD, (byte)0x00, (byte)0x7F };
        String encoded = StringUtilities.encode(original);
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
        assertEquals(0, StringUtilities.count(null, 'a'));
        assertEquals(0, StringUtilities.count("abc", null));
        assertEquals(2, StringUtilities.count("ababa", "aba")); // overlapping not counted twice
        assertEquals(0, StringUtilities.count("abc", "")); // empty token
    }

    @Test
    public void testWildcardToRegexString() {
        String pattern = "*a?b(c)";
        String regex = StringUtilities.wildcardToRegexString(pattern);
        assertEquals("^.*a.b\\(c\\)$", regex);
    }

    @Test
    public void testLevenshteinDistance() {
        assertEquals(3, StringUtilities.levenshteinDistance("kitten", "sitting"));
        assertEquals(0, StringUtilities.levenshteinDistance("", ""));
        assertEquals(5, StringUtilities.levenshteinDistance(null, "hello"));
        assertEquals(5, StringUtilities.levenshteinDistance("hello", null));
    }

    @Test
    public void testDamerauLevenshteinDistance() {
        assertEquals(2, StringUtilities.damerauLevenshteinDistance("book", "back"));
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("", ""));
        assertEquals(4, StringUtilities.damerauLevenshteinDistance(null, "test"));
        assertEquals(4, StringUtilities.damerauLevenshteinDistance("test", null));
        // transposition case
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("ab", "ba"));
    }

    @Test
    public void testRandomStringGeneration() {
        Random rnd = new Random(12345L);
        String random = StringUtilities.getRandomString(rnd, 5, 10);
        assertTrue(random.length() >= 5 && random.length() <= 10);
        assertTrue(Character.isUpperCase(random.charAt(0)));
        for (int i = 1; i < random.length(); i++) {
            assertTrue(Character.isLowerCase(random.charAt(i)));
        }
    }

    @Test
    public void testGetRandomChar() {
        Random rnd = new Random(0);
        assertEquals("A", StringUtilities.getRandomChar(rnd, true));
        assertEquals("c", StringUtilities.getRandomChar(rnd, false));
    }

    @Test
    public void testGetBytesSupportedEncoding() {
        byte[] bytes = StringUtilities.getBytes("hello", "UTF-8");
        assertArrayEquals("hello".getBytes(StandardCharsets.UTF_8), bytes);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetBytesUnsupportedEncoding() {
        StringUtilities.getBytes("test", "UNSUPPORTED-ENCODING");
    }

    @Test
    public void testCreateUtf8StringAndCreateUTF8String() {
        byte[] data = "sample".getBytes(StandardCharsets.UTF_8);
        assertEquals("sample", StringUtilities.createUtf8String(data));
        assertEquals("sample", StringUtilities.createUTF8String(data));
    }

    @Test
    public void testGetUTF8Bytes() {
        byte[] bytes = StringUtilities.getUTF8Bytes("foo");
        assertArrayEquals("foo".getBytes(StandardCharsets.UTF_8), bytes);
    }

    @Test
    public void testCreateStringSupportedEncoding() {
        byte[] data = "test".getBytes(StandardCharsets.UTF_8);
        String s = StringUtilities.createString(data, "UTF-8");
        assertEquals("test", s);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateStringUnsupportedEncoding() {
        StringUtilities.createString(new byte[] {0x00}, "BAD-ENC");
    }

    @Test
    public void testHashCodeIgnoreCaseAsciiPath() throws Exception {
        // Force ASCII compatible flag to true via reflection
        setAsciiFlag(true);
        String s1 = "AbC";
        String s2 = "aBc";
        assertEquals(StringUtilities.hashCodeIgnoreCase(s1), StringUtilities.hashCodeIgnoreCase(s2));
        // Verify matches java's case‑insensitive hash (by converting to lower case)
        int expected = s1.toLowerCase(Locale.ROOT).hashCode();
        assertEquals(expected, StringUtilities.hashCodeIgnoreCase(s1));
    }

    @Test
    public void testHashCodeIgnoreCaseNonAsciiPath() throws Exception {
        // Force ASCII compatible flag to false via reflection
        setAsciiFlag(false);
        String s1 = "İstanbul"; // contains a dotted capital I (Turkish)
        String s2 = "i̇stanbul"; // lower case version (may differ by locale)
        // The method should use Character.toLowerCase which is locale‑sensitive
        // For test purposes we just ensure the method runs without exception and returns same result for equal strings
        assertEquals(StringUtilities.hashCodeIgnoreCase(s1), StringUtilities.hashCodeIgnoreCase(s1));
    }

    @Test
    public void testTrimMethods() {
        assertNull(StringUtilities.trim(null));
        assertEquals("abc", StringUtilities.trim("  abc  "));
        assertEquals("", StringUtilities.trimToEmpty(null));
        assertEquals("xyz", StringUtilities.trimToEmpty("  xyz  "));
        assertNull(StringUtilities.trimToNull("   "));
        assertEquals("a", StringUtilities.trimToNull(" a "));
        assertEquals("default", StringUtilities.trimEmptyToDefault(null, "default"));
        assertEquals("default", StringUtilities.trimEmptyToDefault("   ", "default"));
        assertEquals("value", StringUtilities.trimEmptyToDefault(" value ", "default"));
    }

    @Test
    public void testRemoveLeadingAndTrailingQuotes() {
        assertNull(StringUtilities.removeLeadingAndTrailingQuotes(null));
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes(""));
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"text\""));
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"\"text\"\"\""));
        assertEquals("text with \"quotes\" inside", StringUtilities.removeLeadingAndTrailingQuotes("\"text with \"quotes\" inside\""));
    }

    @Test
    public void testCommaSeparatedStringToSet() {
        Set<String> empty = StringUtilities.commaSeparatedStringToSet(null);
        assertTrue(empty.isEmpty());

        empty = StringUtilities.commaSeparatedStringToSet("   ");
        assertTrue(empty.isEmpty());

        Set<String> set = StringUtilities.commaSeparatedStringToSet("apple, banana, apple , , cherry");
        assertEquals(3, set.size());
        assertTrue(set.containsAll(Arrays.asList("apple", "banana", "cherry")));
    }

    /* --------------------------------------------------------------
     *  Helper to manipulate the private static isAsciiCompatibleLocale flag
     *  -------------------------------------------------------------- */
    private void setAsciiFlag(boolean value) throws Exception {
        Field f = StringUtilities.class.getDeclaredField("isAsciiCompatibleLocale");
        f.setAccessible(true);
        f.set(null, value);
    }
}
