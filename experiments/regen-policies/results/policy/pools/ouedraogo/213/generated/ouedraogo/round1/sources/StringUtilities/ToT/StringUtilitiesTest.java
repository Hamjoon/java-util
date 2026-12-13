package com.cedarsoftware.util;

import org.junit.Before;
import org.junit.Test;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StringUtilitiesTest {

    @Before
    public void setUp() {
        // Ensure a known locale for hashCodeIgnoreCase tests
        Locale.setDefault(Locale.US);
    }

    /* ==================== equals ==================== */
    @Test
    public void testEqualsBasic() {
        assertTrue(StringUtilities.equals("abc", "abc"));
        assertFalse(StringUtilities.equals("abc", "ABC"));
        assertTrue(StringUtilities.equals(null, null));
        assertFalse(StringUtilities.equals(null, "abc"));
        assertFalse(StringUtilities.equals("abc", null));
    }

    @Test
    public void testEqualsCharSequence() {
        CharSequence cs1 = new StringBuilder("hello");
        CharSequence cs2 = new StringBuilder("hello");
        assertTrue(StringUtilities.equals(cs1, cs2));
        CharSequence cs3 = new StringBuilder("Hello");
        assertFalse(StringUtilities.equals(cs1, cs3));
    }

    /* ==================== equalsIgnoreCase ==================== */
    @Test
    public void testEqualsIgnoreCaseBasic() {
        assertTrue(StringUtilities.equalsIgnoreCase("abc", "ABC"));
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));
        assertFalse(StringUtilities.equalsIgnoreCase(null, "abc"));
        assertFalse(StringUtilities.equalsIgnoreCase("abc", null));
    }

    @Test
    public void testEqualsIgnoreCaseCharSequence() {
        CharSequence cs1 = new StringBuilder("TeSt");
        CharSequence cs2 = new StringBuilder("tEsT");
        assertTrue(StringUtilities.equalsIgnoreCase(cs1, cs2));
    }

    /* ==================== regionMatches ==================== */
    @Test
    public void testRegionMatchesExact() {
        assertTrue(StringUtilities.regionMatches("abcdef", false, 0, "abc", 0, 3));
        assertFalse(StringUtilities.regionMatches("abcdef", false, 0, "abC", 0, 3));
        assertTrue(StringUtilities.regionMatches("abcdef", true, 0, "abC", 0, 3));
    }

    @Test
    public void testRegionMatchesBounds() {
        assertFalse(StringUtilities.regionMatches("ab", false, 1, "cde", 0, 2)); // src too short
        assertFalse(StringUtilities.regionMatches("ab", false, -1, "ab", 0, 2)); // negative start
    }

    /* ==================== equalsWithTrim / equalsIgnoreCaseWithTrim ==================== */
    @Test
    public void testEqualsWithTrim() {
        assertTrue(StringUtilities.equalsWithTrim("  hello ", "hello"));
        assertFalse(StringUtilities.equalsWithTrim("hello", "world"));
        assertTrue(StringUtilities.equalsWithTrim(null, null));
        assertFalse(StringUtilities.equalsWithTrim(null, " "));
    }

    @Test
    public void testEqualsIgnoreCaseWithTrim() {
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("  HeLLo ", "hello"));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("hello", "world"));
    }

    /* ==================== isEmpty / isWhitespace ==================== */
    @Test
    public void testIsEmptyAndWhitespace() {
        assertTrue(StringUtilities.isEmpty(""));
        assertTrue(StringUtilities.isEmpty("   "));
        assertTrue(StringUtilities.isEmpty((String) null));
        assertFalse(StringUtilities.isEmpty("a"));
        assertTrue(StringUtilities.isWhitespace(" \t\n"));
        assertFalse(StringUtilities.isWhitespace("a "));
    }

    /* ==================== hasContent ==================== */
    @Test
    public void testHasContent() {
        assertTrue(StringUtilities.hasContent("x"));
        assertFalse(StringUtilities.hasContent("   "));
        assertFalse(StringUtilities.hasContent(null));
    }

    /* ==================== length / trimLength ==================== */
    @Test
    public void testLength() {
        assertEquals(0, StringUtilities.length((String) null));
        assertEquals(5, StringUtilities.length("hello"));
    }

    @Test
    public void testTrimLength() {
        assertEquals(5, StringUtilities.trimLength("  hello  "));
        assertEquals(0, StringUtilities.trimLength("   "));
        assertEquals(0, StringUtilities.trimLength(null));
    }

    /* ==================== lastIndexOf ==================== */
    @Test
    public void testLastIndexOf() {
        assertEquals(4, StringUtilities.lastIndexOf("abcde", 'e'));
        assertEquals(-1, StringUtilities.lastIndexOf(null, 'a'));
    }

    /* ==================== decode / encode ==================== */
    @Test
    public void testEncodeDecodeRoundTrip() {
        byte[] original = new byte[]{0x0A, (byte)0xFF, 0x00, 0x7F};
        String encoded = StringUtilities.encode(original);
        byte[] decoded = StringUtilities.decode(encoded);
        assertArrayEquals(original, decoded);
    }

    @Test
    public void testDecodeOddLengthReturnsNull() {
        assertNull(StringUtilities.decode("ABC"));
    }

    @Test
    public void testEncodeKnownValues() {
        byte[] bytes = new byte[]{0x0A, 0x1B, 0x2C};
        assertEquals("0A1B2C", StringUtilities.encode(bytes));
    }

    /* ==================== count ==================== */
    @Test
    public void testCountSimple() {
        assertEquals(3, StringUtilities.count("banana", 'a'));
        assertEquals(2, StringUtilities.count("aaaa", "aa")); // overlapping
        assertEquals(0, StringUtilities.count(null, "a"));
        assertEquals(0, StringUtilities.count("abc", null));
        assertEquals(0, StringUtilities.count("", "a"));
        assertEquals(0, StringUtilities.count("abc", ""));
    }

    /* ==================== wildcardToRegexString ==================== */
    @Test
    public void testWildcardToRegexString() {
        String wildcard = "*?.txt";
        String regex = StringUtilities.wildcardToRegexString(wildcard);
        assertEquals("^.*..txt$", regex);
        assertTrue("ab1.txt".matches(regex));
        assertFalse("ab.txt".matches(regex));
    }

    /* ==================== levenshteinDistance ==================== */
    @Test
    public void testLevenshteinDistance() {
        assertEquals(3, StringUtilities.levenshteinDistance("kitten", "sitting"));
        assertEquals(0, StringUtilities.levenshteinDistance("", ""));
        assertEquals(5, StringUtilities.levenshteinDistance(null, "hello"));
        assertEquals(5, StringUtilities.levenshteinDistance("hello", null));
    }

    /* ==================== damerauLevenshteinDistance ==================== */
    @Test
    public void testDamerauLevenshteinDistance() {
        assertEquals(2, StringUtilities.damerauLevenshteinDistance("book", "back"));
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("", ""));
        assertEquals(4, StringUtilities.damerauLevenshteinDistance(null, "test"));
        assertEquals(4, StringUtilities.damerauLevenshteinDistance("test", null));
    }

    /* ==================== getRandomString & getRandomChar ==================== */
    @Test
    public void testGetRandomStringDeterministic() {
        Random rnd = new Random(12345L);
        String random = StringUtilities.getRandomString(rnd, 5, 5);
        assertEquals(5, random.length());
        assertTrue(Character.isUpperCase(random.charAt(0)));
        for (int i = 1; i < random.length(); i++) {
            assertTrue(Character.isLowerCase(random.charAt(i)));
        }
    }

    @Test
    public void testGetRandomCharUpperAndLower() {
        Random rnd = new Random(0);
        String upper = StringUtilities.getRandomChar(rnd, true);
        String lower = StringUtilities.getRandomChar(rnd, false);
        assertEquals(1, upper.length());
        assertEquals(1, lower.length());
        assertTrue(Character.isUpperCase(upper.charAt(0)));
        assertTrue(Character.isLowerCase(lower.charAt(0)));
    }

    /* ==================== getBytes / createString ==================== */
    @Test
    public void testGetBytesSupportedEncoding() {
        byte[] bytes = StringUtilities.getBytes("test", "UTF-8");
        assertArrayEquals("test".getBytes(StandardCharsets.UTF_8), bytes);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetBytesUnsupportedEncoding() {
        StringUtilities.getBytes("test", "UNSUPPORTED_ENCODING");
    }

    @Test
    public void testCreateStringSupportedEncoding() {
        byte[] bytes = "hello".getBytes(StandardCharsets.UTF_8);
        String s = StringUtilities.createString(bytes, "UTF-8");
        assertEquals("hello", s);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateStringUnsupportedEncoding() {
        StringUtilities.createString("abc".getBytes(), "BAD-ENC");
    }

    /* ==================== UTF-8 helpers ==================== */
    @Test
    public void testCreateUtf8StringDeprecated() {
        byte[] bytes = "data".getBytes(StandardCharsets.UTF_8);
        String s = StringUtilities.createUtf8String(bytes);
        assertEquals("data", s);
    }

    @Test
    public void testCreateUTF8String() {
        byte[] bytes = "data".getBytes(StandardCharsets.UTF_8);
        String s = StringUtilities.createUTF8String(bytes);
        assertEquals("data", s);
    }

    @Test
    public void testGetUTF8Bytes() {
        byte[] bytes = StringUtilities.getUTF8Bytes("sample");
        assertArrayEquals("sample".getBytes(StandardCharsets.UTF_8), bytes);
    }

    /* ==================== hashCodeIgnoreCase ==================== */
    @Test
    public void testHashCodeIgnoreCaseConsistency() {
        String lower = "testString";
        String upper = "TESTSTRING";
        assertEquals(StringUtilities.hashCodeIgnoreCase(lower), StringUtilities.hashCodeIgnoreCase(upper));
    }

    @Test
    public void testHashCodeIgnoreCaseDifferent() {
        assertNotEquals(StringUtilities.hashCodeIgnoreCase("abc"), StringUtilities.hashCodeIgnoreCase("abd"));
    }

    @Test
    public void testHashCodeIgnoreCaseNull() {
        assertEquals(0, StringUtilities.hashCodeIgnoreCase(null));
    }

    /* ==================== trim / trimToEmpty / trimToNull / trimEmptyToDefault ==================== */
    @Test
    public void testTrim() {
        assertEquals("abc", StringUtilities.trim("  abc  "));
        assertNull(StringUtilities.trim(null));
    }

    @Test
    public void testTrimToEmpty() {
        assertEquals("abc", StringUtilities.trimToEmpty(" abc "));
        assertEquals("", StringUtilities.trimToEmpty(null));
    }

    @Test
    public void testTrimToNull() {
        assertEquals("abc", StringUtilities.trimToNull(" abc "));
        assertNull(StringUtilities.trimToNull("   "));
        assertNull(StringUtilities.trimToNull(null));
    }

    @Test
    public void testTrimEmptyToDefault() {
        assertEquals("def", StringUtilities.trimEmptyToDefault(null, "def"));
        assertEquals("def", StringUtilities.trimEmptyToDefault("   ", "def"));
        assertEquals("value", StringUtilities.trimEmptyToDefault("  value  ", "def"));
    }

    /* ==================== removeLeadingAndTrailingQuotes ==================== */
    @Test
    public void testRemoveLeadingAndTrailingQuotes() {
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"text\""));
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"text\"\""));
        assertEquals("text with \"quotes\" inside", StringUtilities.removeLeadingAndTrailingQuotes("\"text with \"quotes\" inside\""));
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes("\"\""));
        assertNull(StringUtilities.removeLeadingAndTrailingQuotes(null));
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes(""));
    }

    /* ==================== commaSeparatedStringToSet ==================== */
    @Test
    public void testCommaSeparatedStringToSet() {
        Set<String> expected = new HashSet<>(Arrays.asList("apple", "banana", "cherry"));
        Set<String> actual = StringUtilities.commaSeparatedStringToSet("apple, banana, cherry, apple,  ");
        assertEquals(expected, actual);
    }

    @Test
    public void testCommaSeparatedStringToSetEmptyOrNull() {
        assertTrue(StringUtilities.commaSeparatedStringToSet(null).isEmpty());
        assertTrue(StringUtilities.commaSeparatedStringToSet("   ").isEmpty());
    }
}
