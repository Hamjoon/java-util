package com.cedarsoftware.util;

import org.junit.Test;
import java.util.Random;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StringUtilitiesTest {

    /* **************************** equals **************************** */
    @Test
    public void testEqualsBasic() {
        assertTrue(StringUtilities.equals((CharSequence) null, null));
        assertFalse(StringUtilities.equals((CharSequence) null, "a"));
        assertFalse(StringUtilities.equals("a", (CharSequence) null));
        assertTrue(StringUtilities.equals("test", "test"));
        assertFalse(StringUtilities.equals("test", "Test"));
        assertTrue(StringUtilities.equals(new StringBuilder("abc"), new StringBuilder("abc")));
        assertFalse(StringUtilities.equals(new StringBuilder("abc"), new StringBuilder("abC")));
    }

    @Test
    public void testEqualsStringOverload() {
        assertTrue(StringUtilities.equals((String) null, null));
        assertFalse(StringUtilities.equals((String) null, "x"));
        assertTrue(StringUtilities.equals("same", "same"));
        assertFalse(StringUtilities.equals("same", "diff"));
    }

    /* **************************** equalsIgnoreCase **************************** */
    @Test
    public void testEqualsIgnoreCaseBasic() {
        assertTrue(StringUtilities.equalsIgnoreCase((CharSequence) null, null));
        assertFalse(StringUtilities.equalsIgnoreCase((CharSequence) null, "a"));
        assertTrue(StringUtilities.equalsIgnoreCase("TeSt", "test"));
        assertFalse(StringUtilities.equalsIgnoreCase("TeSt", "tes"));
    }

    @Test
    public void testEqualsIgnoreCaseStringOverload() {
        assertTrue(StringUtilities.equalsIgnoreCase((String) null, null));
        assertTrue(StringUtilities.equalsIgnoreCase("ABC", "abc"));
        assertFalse(StringUtilities.equalsIgnoreCase("ABC", "ab"));
    }

    /* **************************** regionMatches (package‑private) **************************** */
    @Test
    public void testRegionMatchesExact() {
        CharSequence cs = "HelloWorld";
        CharSequence sub = "Hello";
        assertTrue(StringUtilities.regionMatches(cs, false, 0, sub, 0, 5));
    }

    @Test
    public void testRegionMatchesIgnoreCase() {
        assertTrue(StringUtilities.regionMatches("AbCde", true, 0, "aBcDe", 0, 5));
    }

    @Test
    public void testRegionMatchesFailureCases() {
        // start index out of range
        assertFalse(StringUtilities.regionMatches("abc", false, -1, "a", 0, 1));
        // length longer than source
        assertFalse(StringUtilities.regionMatches("ab", false, 0, "abc", 0, 3));
        // characters differ and ignoreCase = false
        assertFalse(StringUtilities.regionMatches("abc", false, 0, "aBc", 0, 3));
    }

    /* **************************** equalsWithTrim / equalsIgnoreCaseWithTrim **************************** */
    @Test
    public void testEqualsWithTrim() {
        assertTrue(StringUtilities.equalsWithTrim("  foo  ", "foo"));
        assertFalse(StringUtilities.equalsWithTrim("foo", " bar "));
        assertTrue(StringUtilities.equalsWithTrim(null, null));
        assertFalse(StringUtilities.equalsWithTrim(null, "a"));
    }

    @Test
    public void testEqualsIgnoreCaseWithTrim() {
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("  Foo ", "foo"));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("Foo", "  Bar"));
    }

    /* **************************** isEmpty / isWhitespace / hasContent **************************** */
    @Test
    public void testIsEmptyAndWhitespace() {
        assertTrue(StringUtilities.isEmpty((CharSequence) null));
        assertTrue(StringUtilities.isEmpty(""));
        assertTrue(StringUtilities.isEmpty("   "));
        assertFalse(StringUtilities.isEmpty(" a "));
    }

    @Test
    public void testHasContent() {
        assertFalse(StringUtilities.hasContent(null));
        assertFalse(StringUtilities.hasContent("   "));
        assertTrue(StringUtilities.hasContent("x"));
    }

    /* **************************** length / trimLength **************************** */
    @Test
    public void testLength() {
        assertEquals(0, StringUtilities.length((CharSequence) null));
        assertEquals(3, StringUtilities.length("abc"));
        assertEquals(5, StringUtilities.length(new StringBuilder("12345")));
    }

    @Test
    public void testTrimLength() {
        assertEquals(3, StringUtilities.trimLength("  abc  "));
        assertEquals(0, StringUtilities.trimLength("   "));
        assertEquals(0, StringUtilities.trimLength(null));
    }

    /* **************************** lastIndexOf **************************** */
    @Test
    public void testLastIndexOf() {
        assertEquals(5, StringUtilities.lastIndexOf("abc/def/ghi", '/'));
        assertEquals(-1, StringUtilities.lastIndexOf(null, '/'));
        assertEquals(-1, StringUtilities.lastIndexOf("nope", 'z'));
    }

    /* **************************** decode / encode **************************** */
    @Test
    public void testDecodeEvenLength() {
        byte[] expected = new byte[] {(byte)0x0F, (byte)0xA0, (byte)0x1B};
        assertArrayEquals(expected, StringUtilities.decode("0FA01B"));
    }

    @Test
    public void testDecodeOddLengthReturnsNull() {
        assertNull(StringUtilities.decode("ABC"));
    }

    @Test
    public void testEncode() {
        byte[] bytes = new byte[] {0x0F, (byte)0xA0, 0x1B};
        assertEquals("0FA01B", StringUtilities.encode(bytes));
    }

    /* **************************** count **************************** */
    @Test
    public void testCountBasic() {
        assertEquals(3, StringUtilities.count("ababa", 'a'));
        assertEquals(2, StringUtilities.count("ababa", 'b'));
        assertEquals(0, StringUtilities.count("abc", 'd'));
    }

    @Test
    public void testCountWithStringToken() {
        assertEquals(2, StringUtilities.count("ababa", "aba"));
        // overlapping tokens are counted separately because index is incremented after each match
        assertEquals(2, StringUtilities.count("aaaa", "aa"));
        assertEquals(0, StringUtilities.count(null, "a"));
        assertEquals(0, StringUtilities.count("a", null));
        assertEquals(0, StringUtilities.count("", "a"));
        assertEquals(0, StringUtilities.count("a", ""));
    }

    /* **************************** wildcardToRegexString **************************** */
    @Test
    public void testWildcardToRegexString() {
        String pattern = StringUtilities.wildcardToRegexString("file-?.*");
        assertEquals("^file-..*\\.$", pattern);
        // Verify that the generated regex matches expected strings
        assertTrue("file-a.txt".matches(pattern));
        assertFalse("file-12.txt".matches(pattern));
    }

    @Test
    public void testWildcardEscaping() {
        String pattern = StringUtilities.wildcardToRegexString("a(b)c[de]$^.");
        assertEquals("^a\\(b\\)c\\[de\\]\\$\\^\\.$", pattern);
    }

    /* **************************** levenshteinDistance **************************** */
    @Test
    public void testLevenshteinDistanceSimple() {
        assertEquals(0, StringUtilities.levenshteinDistance("", ""));
        assertEquals(3, StringUtilities.levenshteinDistance("kitten", "sitting"));
        assertEquals(1, StringUtilities.levenshteinDistance("test", "tent"));
        assertEquals(5, StringUtilities.levenshteinDistance(null, "abcde"));
        assertEquals(5, StringUtilities.levenshteinDistance("abcde", null));
    }

    /* **************************** damerauLevenshteinDistance **************************** */
    @Test
    public void testDamerauLevenshteinDistanceTransposition() {
        // "ca" -> "ac" is a transposition, distance should be 1
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("ca", "ac"));
        // No transposition
        assertEquals(2, StringUtilities.damerauLevenshteinDistance("ab", "cd"));
        // Null / empty handling
        assertEquals(3, StringUtilities.damerauLevenshteinDistance(null, "abc"));
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("", ""));
    }

    /* **************************** getRandomString / getRandomChar **************************** */
    @Test
    public void testGetRandomChar() {
        Random r = new Random(0);
        String lower = StringUtilities.getRandomChar(r, false);
        String upper = StringUtilities.getRandomChar(r, true);
        assertEquals(1, lower.length());
        assertEquals(1, upper.length());
        assertTrue(Character.isLowerCase(lower.charAt(0)));
        assertTrue(Character.isUpperCase(upper.charAt(0)));
    }

    @Test
    public void testGetRandomStringLengthAndCase() {
        Random r = new Random(42);
        String s = StringUtilities.getRandomString(r, 5, 10);
        assertTrue(s.length() >= 5 && s.length() <= 10);
        assertTrue(Character.isUpperCase(s.charAt(0)));
        for (int i = 1; i < s.length(); i++) {
            assertTrue(Character.isLowerCase(s.charAt(i)));
        }
    }

    /* **************************** getBytes / createString (encoding) **************************** */
    @Test
    public void testGetBytesAndCreateStringUtf8() {
        String original = "café";
        byte[] utf8 = StringUtilities.getBytes(original, "UTF-8");
        assertNotNull(utf8);
        String roundTrip = StringUtilities.createString(utf8, "UTF-8");
        assertEquals(original, roundTrip);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetBytesUnsupportedEncoding() {
        StringUtilities.getBytes("test", "UNSUPPORTED-ENCODING");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateStringUnsupportedEncoding() {
        StringUtilities.createString(new byte[]{0x41}, "UNSUPPORTED-ENCODING");
    }

    /* **************************** UTF‑8 convenience methods **************************** */
    @Test
    public void testUtf8ConvenienceMethods() {
        String txt = "hello";
        byte[] bytes = StringUtilities.getUTF8Bytes(txt);
        assertArrayEquals(txt.getBytes(java.nio.charset.StandardCharsets.UTF_8), bytes);
        assertEquals(txt, StringUtilities.createUtf8String(bytes));
        assertEquals(txt, StringUtilities.createUTF8String(bytes));
    }

    /* **************************** hashCodeIgnoreCase **************************** */
    @Test
    public void testHashCodeIgnoreCase() {
        String mixed = "AbCdeF";
        int expected = 0;
        for (char c : mixed.toCharArray()) {
            expected = 31 * expected + Character.toLowerCase(c);
        }
        assertEquals(expected, StringUtilities.hashCodeIgnoreCase(mixed));
        assertEquals(0, StringUtilities.hashCodeIgnoreCase(null));
    }

    /* **************************** trim / trimToEmpty / trimToNull / trimEmptyToDefault **************************** */
    @Test
    public void testTrimMethods() {
        assertEquals("abc", StringUtilities.trim("  abc  "));
        assertNull(StringUtilities.trim(null));

        assertEquals("xyz", StringUtilities.trimToEmpty("  xyz  "));
        assertEquals("", StringUtilities.trimToEmpty(null));

        assertEquals("data", StringUtilities.trimToNull("  data  "));
        assertNull(StringUtilities.trimToNull("   "));
        assertNull(StringUtilities.trimToNull(null));

        assertEquals("default", StringUtilities.trimEmptyToDefault(null, "default"));
        assertEquals("default", StringUtilities.trimEmptyToDefault("   ", "default"));
        assertEquals("value", StringUtilities.trimEmptyToDefault("  value ", "default"));
    }

    /* **************************** Additional edge cases for regionMatches **************************** */
    @Test
    public void testRegionMatchesEdgeParameters() {
        // length zero should be true (empty region)
        assertTrue(StringUtilities.regionMatches("abc", false, 1, "xyz", 2, 0));
        // negative length returns false
        assertFalse(StringUtilities.regionMatches("abc", false, 0, "abc", 0, -1));
        // start index beyond string length returns false
        assertFalse(StringUtilities.regionMatches("abc", false, 4, "abc", 0, 1));
    }
}
