package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Before;

import java.io.UnsupportedEncodingException;
import java.util.*;

import static org.junit.Assert.*;

public class StringUtilitiesTest {

    /* ---------------------------------------------------------------------- */
    /*  Basic equality tests                                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testEqualsCharSequence() {
        assertTrue(StringUtilities.equals("abc", "abc"));
        assertFalse(StringUtilities.equals("abc", "ABC"));
        assertTrue(StringUtilities.equals(null, null));
        assertFalse(StringUtilities.equals(null, "abc"));
        assertFalse(StringUtilities.equals("abc", null));
        assertTrue(StringUtilities.equals(new StringBuilder("xyz"), new StringBuilder("xyz")));
    }

    @Test
    public void testEqualsString() {
        assertTrue(StringUtilities.equals("test", "test"));
        assertFalse(StringUtilities.equals("test", "Test"));
        assertTrue(StringUtilities.equals(null, null));
    }

    @Test
    public void testEqualsIgnoreCaseCharSequence() {
        assertTrue(StringUtilities.equalsIgnoreCase("abc", "ABC"));
        assertFalse(StringUtilities.equalsIgnoreCase("abc", "ABD"));
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));
        assertFalse(StringUtilities.equalsIgnoreCase(null, "a"));
        assertFalse(StringUtilities.equalsIgnoreCase("a", null));
    }

    @Test
    public void testEqualsIgnoreCaseString() {
        assertTrue(StringUtilities.equalsIgnoreCase("Hello", "hello"));
        assertFalse(StringUtilities.equalsIgnoreCase("Hello", "Hell"));
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));
    }

    @Test
    public void testEqualsWithTrim() {
        assertTrue(StringUtilities.equalsWithTrim("  foo  ", "foo"));
        assertTrue(StringUtilities.equalsWithTrim(null, null));
        assertFalse(StringUtilities.equalsWithTrim(null, "foo"));
        assertFalse(StringUtilities.equalsWithTrim("foo", null));
    }

    @Test
    public void testEqualsIgnoreCaseWithTrim() {
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("  Foo ", "foo"));
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim(null, null));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim(null, "foo"));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("foo", null));
    }

    /* ---------------------------------------------------------------------- */
    /*  Empty / whitespace checks                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIsEmpty() {
        assertTrue(StringUtilities.isEmpty(""));
        assertTrue(StringUtilities.isEmpty("   "));
        assertTrue(StringUtilities.isEmpty((String) null));
        assertFalse(StringUtilities.isEmpty("a"));
        assertTrue(StringUtilities.isEmpty((CharSequence) null));
        assertTrue(StringUtilities.isEmpty((CharSequence) "   "));
        assertFalse(StringUtilities.isEmpty((CharSequence) "x"));
    }

    @Test
    public void testIsWhitespace() {
        assertTrue(StringUtilities.isWhitespace(""));
        assertTrue(StringUtilities.isWhitespace(" \t\n"));
        assertTrue(StringUtilities.isWhitespace(null));
        assertFalse(StringUtilities.isWhitespace(" a "));
    }

    @Test
    public void testHasContent() {
        assertFalse(StringUtilities.hasContent(""));
        assertFalse(StringUtilities.hasContent("   "));
        assertFalse(StringUtilities.hasContent(null));
        assertTrue(StringUtilities.hasContent("x"));
        assertTrue(StringUtilities.hasContent("  x  "));
    }

    /* ---------------------------------------------------------------------- */
    /*  Length utilities                                                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testLength() {
        assertEquals(0, StringUtilities.length((String) null));
        assertEquals(0, StringUtilities.length((CharSequence) null));
        assertEquals(3, StringUtilities.length("abc"));
        assertEquals(5, StringUtilities.length(new StringBuilder("hello")));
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
        assertEquals(3, StringUtilities.lastIndexOf("a/b/c", '/'));
        assertEquals(-1, StringUtilities.lastIndexOf("abc", '/'));
    }

    /* ---------------------------------------------------------------------- */
    /*  Hex encode / decode                                                  */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testEncodeDecode() {
        byte[] data = {0x00, 0x0F, (byte) 0xA5, (byte) 0xFF};
        String hex = StringUtilities.encode(data);
        assertEquals("000FA5FF", hex);
        assertArrayEquals(data, StringUtilities.decode(hex));

        // odd length -> null
        assertNull(StringUtilities.decode("ABC"));
    }

    /* ---------------------------------------------------------------------- */
    /*  Count methods                                                        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testCountStringChar() {
        assertEquals(3, StringUtilities.count("banana", 'a'));
        assertEquals(0, StringUtilities.count("test", 'z'));
        assertEquals(0, StringUtilities.count(null, 'a'));
    }

    @Test
    public void testCountCharSequence() {
        assertEquals(2, StringUtilities.count("ababa", "aba"));
        assertEquals(0, StringUtilities.count("hello", "z"));
        assertEquals(0, StringUtilities.count(null, "a"));
        assertEquals(0, StringUtilities.count("abc", null));
        assertEquals(0, StringUtilities.count("", "a"));
        assertEquals(0, StringUtilities.count("abc", ""));
    }

    /* ---------------------------------------------------------------------- */
    /*  Wildcard conversion                                                  */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testWildcardToRegexString() {
        String regex = StringUtilities.wildcardToRegexString("file-?.txt");
        assertEquals("^file-..txt$", regex);
        assertTrue("file-a.txt".matches(regex));
        assertFalse("file-12.txt".matches(regex));

        String regexAll = StringUtilities.wildcardToRegexString("*.*");
        assertEquals("^.*\\..*$", regexAll);
    }

    /* ---------------------------------------------------------------------- */
    /*  Levenshtein distance                                                 */
    /* ---------------------------------------------------------------------- */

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
    }

    /* ---------------------------------------------------------------------- */
    /*  Random string generation                                            */
    /* ---------------------------------------------------------------------- */

    private Random deterministicRandom;

    @Before
    public void setUp() {
        deterministicRandom = new Random(12345L);
    }

    @Test
    public void testGetRandomChar() {
        String lower = StringUtilities.getRandomChar(deterministicRandom, false);
        String upper = StringUtilities.getRandomChar(deterministicRandom, true);
        assertEquals(1, lower.length());
        assertEquals(1, upper.length());
        assertTrue(Character.isLowerCase(lower.charAt(0)));
        assertTrue(Character.isUpperCase(upper.charAt(0)));
    }

    @Test
    public void testGetRandomString() {
        String s = StringUtilities.getRandomString(deterministicRandom, 5, 5);
        assertEquals(5, s.length());
        assertTrue(Character.isUpperCase(s.charAt(0)));
        for (int i = 1; i < s.length(); i++) {
            assertTrue(Character.isLowerCase(s.charAt(i)));
        }

        // minLen == maxLen test
        String s2 = StringUtilities.getRandomString(deterministicRandom, 1, 1);
        assertEquals(1, s2.length());
    }

    /* ---------------------------------------------------------------------- */
    /*  Bytes / String conversion (encoding)                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetBytesAndCreateString() {
        byte[] utf8 = StringUtilities.getUTF8Bytes("café");
        assertNotNull(utf8);
        String roundTrip = StringUtilities.createUtf8String(utf8);
        assertEquals("café", roundTrip);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetBytesUnsupportedEncoding() {
        StringUtilities.getBytes("test", "UNSUPPORTED_ENCODING");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateStringUnsupportedEncoding() {
        StringUtilities.createString(new byte[]{0x41}, "UNSUPPORTED_ENCODING");
    }

    /* ---------------------------------------------------------------------- */
    /*  Hash code ignore case                                                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testHashCodeIgnoreCase() {
        String s1 = "AbC";
        String s2 = "aBc";
        assertEquals(StringUtilities.hashCodeIgnoreCase(s1), StringUtilities.hashCodeIgnoreCase(s2));
        assertEquals(0, StringUtilities.hashCodeIgnoreCase(null));
    }

    /* ---------------------------------------------------------------------- */
    /*  Trim utilities                                                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testTrim() {
        assertNull(StringUtilities.trim(null));
        assertEquals("abc", StringUtilities.trim("  abc  "));
    }

    @Test
    public void testTrimToEmpty() {
        assertEquals("", StringUtilities.trimToEmpty(null));
        assertEquals("", StringUtilities.trimToEmpty("   "));
        assertEquals("xyz", StringUtilities.trimToEmpty("  xyz "));
    }

    @Test
    public void testTrimToNull() {
        assertNull(StringUtilities.trimToNull(null));
        assertNull(StringUtilities.trimToNull("   "));
        assertEquals("hey", StringUtilities.trimToNull("  hey  "));
    }

    @Test
    public void testTrimEmptyToDefault() {
        assertEquals("def", StringUtilities.trimEmptyToDefault(null, "def"));
        assertEquals("def", StringUtilities.trimEmptyToDefault("   ", "def"));
        assertEquals("val", StringUtilities.trimEmptyToDefault("  val ", "def"));
    }

    /* ---------------------------------------------------------------------- */
    /*  Quote removal                                                        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testRemoveLeadingAndTrailingQuotes() {
        assertNull(StringUtilities.removeLeadingAndTrailingQuotes(null));
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes(""));
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"text\""));
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"\"text\"\"\""));
        assertEquals("text \"inner\" quote", StringUtilities.removeLeadingAndTrailingQuotes("\"text \"inner\" quote\""));
    }

    /* ---------------------------------------------------------------------- */
    /*  CSV to Set conversion                                                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testCommaSeparatedStringToSet() {
        Set<String> empty = StringUtilities.commaSeparatedStringToSet(null);
        assertTrue(empty.isEmpty());

        Set<String> onlySpaces = StringUtilities.commaSeparatedStringToSet("   ,  ,  ");
        assertTrue(onlySpaces.isEmpty());

        Set<String> result = StringUtilities.commaSeparatedStringToSet("apple, banana, apple , , cherry");
        assertEquals(3, result.size());
        assertTrue(result.containsAll(Arrays.asList("apple", "banana", "cherry")));
    }

    /* ---------------------------------------------------------------------- */
    /*  Additional sanity checks (static fields)                             */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testStaticFields() {
        assertEquals("/", StringUtilities.FOLDER_SEPARATOR);
        assertEquals("", StringUtilities.EMPTY);
    }
}
