package com.cedarsoftware.util;

import org.junit.Test;

import java.io.UnsupportedEncodingException;
import java.util.Random;

import static org.junit.Assert.*;

public class StringUtilitiesTest {

    /* -------------------------------------------------
     *  Public method signatures extracted from StringUtilities
     * ------------------------------------------------- */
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

    /* -------------------------------------------------
     *  Basic functionality tests
     * ------------------------------------------------- */

    @Test
    public void testEqualsCharSequence() {
        assertTrue(StringUtilities.equals("abc", "abc"));
        assertFalse(StringUtilities.equals("abc", "abC"));
        assertTrue(StringUtilities.equals(null, null));
        assertFalse(StringUtilities.equals(null, "a"));
        assertFalse(StringUtilities.equals("a", null));
    }

    @Test
    public void testEqualsString() {
        assertTrue(StringUtilities.equals("test", "test"));
        assertFalse(StringUtilities.equals("test", "Test"));
    }

    @Test
    public void testEqualsIgnoreCaseCharSequence() {
        assertTrue(StringUtilities.equalsIgnoreCase("AbC", "aBc"));
        assertFalse(StringUtilities.equalsIgnoreCase("AbC", "ab"));
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));
        assertFalse(StringUtilities.equalsIgnoreCase(null, "a"));
    }

    @Test
    public void testEqualsIgnoreCaseString() {
        assertTrue(StringUtilities.equalsIgnoreCase("Hello", "heLLo"));
        assertFalse(StringUtilities.equalsIgnoreCase("Hello", "World"));
    }

    @Test
    public void testEqualsWithTrim() {
        assertTrue(StringUtilities.equalsWithTrim("  foo ", "foo"));
        assertFalse(StringUtilities.equalsWithTrim("  foo ", "bar"));
        assertTrue(StringUtilities.equalsWithTrim(null, null));
        assertFalse(StringUtilities.equalsWithTrim(null, " "));
    }

    @Test
    public void testEqualsIgnoreCaseWithTrim() {
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("  Foo ", "foo"));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("  Foo ", "bar"));
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim(null, null));
    }

    @Test
    public void testIsEmptyAndIsWhitespace() {
        assertTrue(StringUtilities.isEmpty((CharSequence) null));
        assertTrue(StringUtilities.isEmpty(""));
        assertTrue(StringUtilities.isEmpty("   "));
        assertFalse(StringUtilities.isEmpty("a"));
        assertTrue(StringUtilities.isWhitespace(null));
        assertTrue(StringUtilities.isWhitespace(""));
        assertTrue(StringUtilities.isWhitespace("\t\n"));
        assertFalse(StringUtilities.isWhitespace("x"));
    }

    @Test
    public void testHasContent() {
        assertFalse(StringUtilities.hasContent(null));
        assertFalse(StringUtilities.hasContent(""));
        assertFalse(StringUtilities.hasContent("   "));
        assertTrue(StringUtilities.hasContent("x"));
    }

    @Test
    public void testLength() {
        assertEquals(0, StringUtilities.length((CharSequence) null));
        assertEquals(5, StringUtilities.length("hello"));
        assertEquals(0, StringUtilities.length((String) null));
        assertEquals(3, StringUtilities.length("abc"));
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
        assertEquals(4, StringUtilities.lastIndexOf("a/b/c/d", '/'));
        assertEquals(-1, StringUtilities.lastIndexOf("abc", '/'));
    }

    @Test
    public void testEncodeDecodeRoundTrip() {
        byte[] original = {0x00, 0x0F, (byte) 0xA5, (byte) 0xFF};
        String encoded = StringUtilities.encode(original);
        byte[] decoded = StringUtilities.decode(encoded);
        assertArrayEquals(original, decoded);
    }

    @Test
    public void testDecodeOddLengthReturnsNull() {
        assertNull(StringUtilities.decode("ABC")); // length 3 (odd)
    }

    @Test
    public void testCountMethods() {
        assertEquals(3, StringUtilities.count("ababa", 'a'));
        assertEquals(2, StringUtilities.count("ababab", "ab"));
        assertEquals(0, StringUtilities.count(null, "a"));
        assertEquals(0, StringUtilities.count("abc", null));
        assertEquals(0, StringUtilities.count("", "a"));
        assertEquals(0, StringUtilities.count("abc", ""));
    }

    @Test
    public void testWildcardToRegexString() {
        String pattern = StringUtilities.wildcardToRegexString("file-?.*");
        assertTrue("file-a.txt".matches(pattern));
        assertTrue("file-9.log".matches(pattern));
        assertFalse("file-.txt".matches(pattern));
        assertFalse("file-abc.txt".matches(pattern));
    }

    @Test
    public void testLevenshteinDistance() {
        assertEquals(0, StringUtilities.levenshteinDistance("", ""));
        assertEquals(3, StringUtilities.levenshteinDistance("kitten", "sitting"));
        assertEquals(0, StringUtilities.levenshteinDistance(null, null));
        assertEquals(4, StringUtilities.levenshteinDistance(null, "test"));
        assertEquals(4, StringUtilities.levenshteinDistance("test", null));
    }

    @Test
    public void testDamerauLevenshteinDistance() {
        // Simple cases
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("", ""));
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("ca", "abc")); // transposition counted as 1
        // Null handling
        assertEquals(0, StringUtilities.damerauLevenshteinDistance(null, null));
        assertEquals(5, StringUtilities.damerauLevenshteinDistance(null, "hello"));
        assertEquals(5, StringUtilities.damerauLevenshteinDistance("hello", null));
    }

    @Test
    public void testGetRandomChar() {
        Random rnd = new Random(0);
        String lower = StringUtilities.getRandomChar(rnd, false);
        String upper = StringUtilities.getRandomChar(rnd, true);
        assertEquals(1, lower.length());
        assertEquals(1, upper.length());
        assertTrue(Character.isLowerCase(lower.charAt(0)));
        assertTrue(Character.isUpperCase(upper.charAt(0)));
    }

    @Test
    public void testGetRandomStringLengthAndCase() {
        Random rnd = new Random(1);
        String s = StringUtilities.getRandomString(rnd, 5, 5);
        assertEquals(5, s.length());
        assertTrue(Character.isUpperCase(s.charAt(0)));
        for (int i = 1; i < s.length(); i++) {
            assertTrue(Character.isLowerCase(s.charAt(i)));
        }
    }

    @Test
    public void testGetBytesAndCreateStringValidEncoding() {
        String original = "hello";
        byte[] bytes = StringUtilities.getBytes(original, "UTF-8");
        assertNotNull(bytes);
        String reconstructed = StringUtilities.createString(bytes, "UTF-8");
        assertEquals(original, reconstructed);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetBytesUnsupportedEncoding() {
        StringUtilities.getBytes("test", "UNSUPPORTED-ENCODING");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateStringUnsupportedEncoding() {
        StringUtilities.createString(new byte[]{0x41}, "UNSUPPORTED-ENCODING");
    }

    @Test
    public void testCreateUtf8StringAndGetUTF8Bytes() {
        String s = "π";
        byte[] utf8 = StringUtilities.getUTF8Bytes(s);
        String fromUtf8 = StringUtilities.createUtf8String(utf8);
        assertEquals(s, fromUtf8);
    }

    @Test
    public void testHashCodeIgnoreCase() {
        String a = "AbC";
        String b = "abc";
        assertEquals(StringUtilities.hashCodeIgnoreCase(a), StringUtilities.hashCodeIgnoreCase(b));
        assertEquals(a.toLowerCase().hashCode(), StringUtilities.hashCodeIgnoreCase(a));
    }

    @Test
    public void testTrimFunctions() {
        assertNull(StringUtilities.trim(null));
        assertEquals("abc", StringUtilities.trim("  abc  "));
        assertEquals("", StringUtilities.trimToEmpty(null));
        assertEquals("", StringUtilities.trimToEmpty("  "));
        assertEquals("xyz", StringUtilities.trimToEmpty("  xyz  "));
        assertNull(StringUtilities.trimToNull(null));
        assertNull(StringUtilities.trimToNull("   "));
        assertEquals("a", StringUtilities.trimToNull("  a "));
        assertEquals("default", StringUtilities.trimEmptyToDefault(null, "default"));
        assertEquals("default", StringUtilities.trimEmptyToDefault("   ", "default"));
        assertEquals("value", StringUtilities.trimEmptyToDefault("  value  ", "default"));
    }
}
