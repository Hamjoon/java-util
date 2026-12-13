package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import java.io.UnsupportedEncodingException;
import java.util.Random;
import java.util.Set;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StringUtilitiesTest {

    /*------------------- equals / equalsIgnoreCase -------------------*/

    @Test
    public void testEqualsBothNull() {
        assertTrue(StringUtilities.equals((String) null, (String) null));
        assertTrue(StringUtilities.equalsIgnoreCase((String) null, (String) null));
    }

    @Test
    public void testEqualsSimpleCases() {
        assertTrue(StringUtilities.equals("abc", "abc"));
        assertFalse(StringUtilities.equals("abc", "abC"));
        assertTrue(StringUtilities.equalsIgnoreCase("abc", "aBc"));
        assertFalse(StringUtilities.equalsIgnoreCase("abc", "ab"));
    }

    @Test
    public void testEqualsCharSequenceImplementation() {
        CharSequence cs1 = new StringBuilder("test");
        CharSequence cs2 = new StringBuffer("test");
        CharSequence cs3 = "test";
        assertTrue(StringUtilities.equals(cs1, cs2));
        assertTrue(StringUtilities.equals(cs1, cs3));
        assertFalse(StringUtilities.equals(cs1, "tes"));
    }

    @Test
    public void testEqualsWithTrim() {
        assertTrue(StringUtilities.equalsWithTrim("  hello ", "hello"));
        assertFalse(StringUtilities.equalsWithTrim("hello", "helloo"));
        assertTrue(StringUtilities.equalsWithTrim(null, null));
        assertFalse(StringUtilities.equalsWithTrim(null, " "));
    }

    @Test
    public void testEqualsIgnoreCaseWithTrim() {
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("  HeLLo ", "hello"));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("hi", "ho"));
    }

    /*------------------- regionMatches (indirect) -------------------*/

    @Test
    public void testRegionMatchesCaseSensitive() {
        CharSequence cs = "OpenAI";
        assertTrue(StringUtilities.regionMatches(cs, false, 0, "Open", 0, 4));
        assertFalse(StringUtilities.regionMatches(cs, false, 0, "open", 0, 4));
    }

    @Test
    public void testRegionMatchesIgnoreCase() {
        CharSequence cs = "OpenAI";
        assertTrue(StringUtilities.regionMatches(cs, true, 0, "open", 0, 4));
        assertTrue(StringUtilities.regionMatches(cs, true, 2, "En", 0, 2));
    }

    @Test
    public void testRegionMatchesInvalidParameters() {
        CharSequence cs = "abc";
        // negative start
        assertFalse(StringUtilities.regionMatches(cs, true, -1, "abc", 0, 3));
        // length beyond source
        assertFalse(StringUtilities.regionMatches(cs, true, 0, "abc", 0, 5));
    }

    /*------------------- isEmpty / isWhitespace / hasContent -------------------*/

    @Test
    public void testIsEmptyAndWhitespace() {
        assertTrue(StringUtilities.isEmpty(""));
        assertTrue(StringUtilities.isEmpty("   "));
        assertTrue(StringUtilities.isEmpty((String) null));
        assertFalse(StringUtilities.isEmpty(" x "));
    }

    @Test
    public void testHasContent() {
        assertFalse(StringUtilities.hasContent(""));
        assertFalse(StringUtilities.hasContent("   "));
        assertTrue(StringUtilities.hasContent("foo"));
        assertTrue(StringUtilities.hasContent("  bar "));
    }

    /*------------------- length / trimLength -------------------*/

    @Test
    public void testLength() {
        assertEquals(0, StringUtilities.length((String) null));
        assertEquals(0, StringUtilities.length(""));
        assertEquals(5, StringUtilities.length("hello"));
    }

    @Test
    public void testTrimLength() {
        assertEquals(0, StringUtilities.trimLength("   "));
        assertEquals(5, StringUtilities.trimLength("  hello  "));
        assertEquals(0, StringUtilities.trimLength(null));
    }

    /*------------------- lastIndexOf -------------------*/

    @Test
    public void testLastIndexOf() {
        assertEquals(-1, StringUtilities.lastIndexOf(null, '/'));
        assertEquals(3, StringUtilities.lastIndexOf("a/b/c", '/'));
        assertEquals(0, StringUtilities.lastIndexOf("/", '/'));
    }

    /*------------------- decode / encode -------------------*/

    @Test
    public void testEncodeDecodeRoundTrip() {
        byte[] original = new byte[] { (byte)0x0F, (byte)0xA5, (byte)0xFF };
        String encoded = StringUtilities.encode(original);
        byte[] decoded = StringUtilities.decode(encoded);
        assertArrayEquals(original, decoded);
    }

    @Test
    public void testDecodeInvalidLength() {
        assertNull(StringUtilities.decode("ABC")); // odd length
    }

    @Test
    public void testDecodeValidHex() {
        byte[] result = StringUtilities.decode("0A1B");
        assertArrayEquals(new byte[] { 0x0A, 0x1B }, result);
    }

    /*------------------- count -------------------*/

    @Test
    public void testCountChar() {
        assertEquals(3, StringUtilities.count("banana", 'a'));
        assertEquals(0, StringUtilities.count("banana", 'z'));
    }

    @Test
    public void testCountSubstring() {
        assertEquals(2, StringUtilities.count("ababab", "ab"));
        assertEquals(0, StringUtilities.count("hello", "world"));
        assertEquals(0, StringUtilities.count(null, "a"));
        assertEquals(0, StringUtilities.count("abc", null));
        assertEquals(0, StringUtilities.count("", "a"));
        assertEquals(0, StringUtilities.count("abc", ""));
    }

    /*------------------- wildcardToRegexString -------------------*/

    @Test
    public void testWildcardToRegexString() {
        String pattern = StringUtilities.wildcardToRegexString("file-?.*.txt");
        assertEquals("^file-..*\\.txt$", pattern);
        // Verify that the generated regex matches expected strings
        assertTrue("file-a.txt".matches(pattern));
        assertTrue("file-9.bak.txt".matches(pattern));
        assertFalse("file-.txt".matches(pattern));
    }

    /*------------------- levenshteinDistance -------------------*/

    @Test
    public void testLevenshteinDistanceBasic() {
        assertEquals(0, StringUtilities.levenshteinDistance("", ""));
        assertEquals(3, StringUtilities.levenshteinDistance("kitten", "sitting"));
        assertEquals(2, StringUtilities.levenshteinDistance("flaw", "lawn"));
        // null handling
        assertEquals(5, StringUtilities.levenshteinDistance(null, "hello"));
        assertEquals(0, StringUtilities.levenshteinDistance(null, null));
    }

    /*------------------- damerauLevenshteinDistance -------------------*/

    @Test
    public void testDamerauLevenshteinDistanceBasic() {
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("", ""));
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("kitten", "sitting"));
        // transposition case: "ca" -> "ac" should be 1
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("ca", "ac"));
        // null handling
        assertEquals(4, StringUtilities.damerauLevenshteinDistance(null, "test"));
        assertEquals(0, StringUtilities.damerauLevenshteinDistance(null, null));
    }

    /*------------------- getRandomString / getRandomChar -------------------*/

    @Test
    public void testGetRandomStringDeterministic() {
        Random rand = new Random(12345L);
        String random = StringUtilities.getRandomString(rand, 5, 5);
        assertEquals(5, random.length());
        // First character must be uppercase, others lowercase
        assertTrue(Character.isUpperCase(random.charAt(0)));
        for (int i = 1; i < random.length(); i++) {
            assertTrue(Character.isLowerCase(random.charAt(i)));
        }
    }

    @Test
    public void testGetRandomChar() {
        Random rand = new Random(0L);
        String upper = StringUtilities.getRandomChar(rand, true);
        String lower = StringUtilities.getRandomChar(rand, false);
        assertEquals(1, upper.length());
        assertEquals(1, lower.length());
        assertTrue(Character.isUpperCase(upper.charAt(0)));
        assertTrue(Character.isLowerCase(lower.charAt(0)));
    }

    /*------------------- getBytes / createString (encoding) -------------------*/

    @Test
    public void testGetBytesAndCreateStringUtf8() {
        String original = "Café";
        byte[] utf8 = StringUtilities.getBytes(original, "UTF-8");
        assertNotNull(utf8);
        String roundTrip = StringUtilities.createString(utf8, "UTF-8");
        assertEquals(original, roundTrip);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetBytesUnsupportedEncoding() {
        StringUtilities.getBytes("test", "UNSUPPORTED-ENCODING");
    }

    @Test
    public void testCreateUtf8String() {
        byte[] bytes = { (byte)0x41, (byte)0x42, (byte)0x43 };
        String s = StringUtilities.createUtf8String(bytes);
        assertEquals("ABC", s);
    }

    @Test
    public void testGetUTF8Bytes() {
        byte[] bytes = StringUtilities.getUTF8Bytes("xyz");
        assertArrayEquals(new byte[] { 'x', 'y', 'z' }, bytes);
    }

    @Test
    public void testCreateStringInvalidEncoding() {
        try {
            StringUtilities.createString(new byte[]{'a'}, "UNSUPPORTED");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Encoding (UNSUPPORTED) is not supported"));
        }
    }

    /*------------------- hashCodeIgnoreCase -------------------*/

    @Test
    public void testHashCodeIgnoreCase() {
        String s1 = "AbC";
        String s2 = "aBc";
        assertEquals(StringUtilities.hashCodeIgnoreCase(s1), StringUtilities.hashCodeIgnoreCase(s2));
        assertEquals(0, StringUtilities.hashCodeIgnoreCase(null));
    }

    /*------------------- trim / trimToEmpty / trimToNull / trimEmptyToDefault -------------------*/

    @Test
    public void testTrimMethods() {
        assertNull(StringUtilities.trim(null));
        assertEquals("test", StringUtilities.trim("  test  "));
        assertEquals(StringUtilities.EMPTY, StringUtilities.trimToEmpty(null));
        assertEquals("data", StringUtilities.trimToEmpty("  data "));
        assertNull(StringUtilities.trimToNull("   "));
        assertEquals("x", StringUtilities.trimToNull(" x "));
        assertEquals("default", StringUtilities.trimEmptyToDefault("   ", "default"));
        assertEquals("value", StringUtilities.trimEmptyToDefault("  value ", "default"));
        assertEquals("fallback", StringUtilities.trimEmptyToDefault(null, "fallback"));
    }

    /*------------------- removeLeadingAndTrailingQuotes -------------------*/

    @Test
    public void testRemoveLeadingAndTrailingQuotes() {
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"text\""));
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"text\"\""));
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("'''text'''".replace('\'', '"')));
        assertEquals("text with \"quotes\" inside", StringUtilities.removeLeadingAndTrailingQuotes("\"text with \"quotes\" inside\""));
        assertNull(StringUtilities.removeLeadingAndTrailingQuotes(null));
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes(""));
    }

    /*------------------- commaSeparatedStringToSet -------------------*/

    @Test
    public void testCommaSeparatedStringToSet() {
        Set<String> set = StringUtilities.commaSeparatedStringToSet("a, b ,c,, ,a");
        assertThat(set, containsInAnyOrder("a", "b", "c"));
        assertTrue(StringUtilities.commaSeparatedStringToSet(null).isEmpty());
        assertTrue(StringUtilities.commaSeparatedStringToSet("   ").isEmpty());
    }

    /*------------------- Additional Edge Cases -------------------*/

    @Test
    public void testEqualsDifferentLengths() {
        assertFalse(StringUtilities.equals("short", "longer"));
        assertFalse(StringUtilities.equalsIgnoreCase("Short", "shorter"));
    }

    @Test
    public void testCountOverlappingOccurrences() {
        // Overlapping: "aaa" contains "aa" twice (positions 0 and 1)
        assertEquals(2, StringUtilities.count("aaa", "aa"));
    }

    @Test
    public void testWildcardEscaping() {
        String regex = StringUtilities.wildcardToRegexString("file(1).txt");
        assertEquals("^file\\(1\\)\\.txt$", regex);
        assertTrue("file(1).txt".matches(regex));
    }
}
