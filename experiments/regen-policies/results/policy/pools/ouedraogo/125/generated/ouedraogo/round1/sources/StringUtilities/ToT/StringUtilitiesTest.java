package com.cedarsoftware.util;

import org.junit.Test;

import java.io.UnsupportedEncodingException;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Random;
import java.util.Set;

import static org.junit.Assert.*;

public class StringUtilitiesTest {

    /* --------------------------------------------------------------------- */
    /* equals / equalsIgnoreCase                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEqualsBasic() {
        // same reference
        assertTrue(StringUtilities.equals("abc", "abc"));
        // equal content, different objects
        assertTrue(StringUtilities.equals(new StringBuilder("xyz").toString(),
                                          new StringBuilder("xyz").toString()));
        // case‑sensitive mismatch
        assertFalse(StringUtilities.equals("abc", "ABC"));
        // null handling
        assertTrue(StringUtilities.equals(null, null));
        assertFalse(StringUtilities.equals(null, "notnull"));
        assertFalse(StringUtilities.equals("notnull", null));
        // different lengths
        assertFalse(StringUtilities.equals("short", "longer"));
    }

    @Test
    public void testEqualsIgnoreCaseBasic() {
        assertTrue(StringUtilities.equalsIgnoreCase("AbC", "aBc"));
        assertFalse(StringUtilities.equalsIgnoreCase("AbC", "abD"));
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));
        assertFalse(StringUtilities.equalsIgnoreCase(null, "x"));
        assertFalse(StringUtilities.equalsIgnoreCase("x", null));
        // regionMatches is exercised indirectly; also test with StringBuilder
        assertTrue(StringUtilities.equalsIgnoreCase(
                new StringBuilder("MiXeD").subSequence(0, 5),
                new StringBuilder("mixed").subSequence(0, 5)));
    }

    @Test
    public void testRegionMatchesVariousScenarios() {
        // identical strings
        assertTrue(StringUtilities.regionMatches("HelloWorld", false,
                0, "HelloWorld", 0, 10));
        // case‑insensitive match
        assertTrue(StringUtilities.regionMatches("HelloWorld", true,
                0, "helloworld", 0, 10));
        // mismatching region
        assertFalse(StringUtilities.regionMatches("HelloWorld", false,
                0, "HellxWorld", 0, 10));
        // out‑of‑bounds parameters – should return false, not throw
        assertFalse(StringUtilities.regionMatches("abc", false, -1,
                "abc", 0, 2));
        assertFalse(StringUtilities.regionMatches("abc", false, 0,
                "abc", -1, 2));
        assertFalse(StringUtilities.regionMatches("abc", false, 0,
                "abc", 0, -1));
        // length longer than remaining characters – false
        assertFalse(StringUtilities.regionMatches("ab", false, 0,
                "abc", 0, 3));
    }

    @Test
    public void testEqualsWithTrim() {
        assertTrue(StringUtilities.equalsWithTrim("  abc ", "abc"));
        assertTrue(StringUtilities.equalsWithTrim("\t\nxyz\n", "xyz"));
        assertFalse(StringUtilities.equalsWithTrim(" abc ", "abd"));
        assertTrue(StringUtilities.equalsWithTrim(null, null));
        assertFalse(StringUtilities.equalsWithTrim(null, "x"));
        assertFalse(StringUtilities.equalsWithTrim("x", null));
    }

    @Test
    public void testEqualsIgnoreCaseWithTrim() {
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("  aBc ", "abc"));
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("\tXYZ\n", "xyz"));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim(" abc ", "abD"));
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim(null, null));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim(null, "x"));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("x", null));
    }

    /* --------------------------------------------------------------------- */
    /* isEmpty / isWhitespace / hasContent                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsEmptyAndIsWhitespace() {
        assertTrue(StringUtilities.isEmpty(null));
        assertTrue(StringUtilities.isEmpty(""));
        assertTrue(StringUtilities.isEmpty("   "));
        assertTrue(StringUtilities.isWhitespace("\t\n\r"));
        assertFalse(StringUtilities.isEmpty("a"));
        assertFalse(StringUtilities.isWhitespace(" a "));
    }

    @Test
    public void testHasContent() {
        assertFalse(StringUtilities.hasContent(null));
        assertFalse(StringUtilities.hasContent(""));
        assertFalse(StringUtilities.hasContent("   "));
        assertTrue(StringUtilities.hasContent(" x "));
    }

    /* --------------------------------------------------------------------- */
    /* length / trimLength                                                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void testLengthMethods() {
        assertEquals(0, StringUtilities.length((String) null));
        assertEquals(0, StringUtilities.length((CharSequence) null));
        assertEquals(5, StringUtilities.length("hello"));
        assertEquals(5, StringUtilities.length(new StringBuilder("hello")));
    }

    @Test
    public void testTrimLength() {
        assertEquals(0, StringUtilities.trimLength(null));
        assertEquals(0, StringUtilities.trimLength("   "));
        assertEquals(5, StringUtilities.trimLength("  hello  "));
    }

    /* --------------------------------------------------------------------- */
    /* lastIndexOf                                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testLastIndexOf() {
        assertEquals(-1, StringUtilities.lastIndexOf(null, '/'));
        assertEquals(3, StringUtilities.lastIndexOf("ab/c/d", '/'));
        assertEquals(0, StringUtilities.lastIndexOf("/", '/'));
        assertEquals(-1, StringUtilities.lastIndexOf("no slash", '/'));
    }

    /* --------------------------------------------------------------------- */
    /* encode / decode                                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEncodeDecodeRoundTrip() {
        byte[] original = {0x00, 0x0F, (byte) 0xA5, (byte) 0xFF};
        String encoded = StringUtilities.encode(original);
        assertEquals("000FA5FF", encoded);
        byte[] decoded = StringUtilities.decode(encoded);
        assertArrayEquals(original, decoded);
    }

    @Test
    public void testDecodeInvalidLength() {
        assertNull(StringUtilities.decode("ABC")); // odd length
    }

    @Test
    public void testDecodeInvalidHexCharacters() {
        // Character.digit returns -1 for non-hex, which leads to negative values but still fits into byte
        // We verify that the method does not throw.
        byte[] result = StringUtilities.decode("ZZ");
        // 'Z' -> digit -1, so hi = -1, lo = -1 => byte = (byte)(-1*16 + -1) = (byte)-17
        assertEquals(1, result.length);
        assertEquals((byte) -17, result[0]);
    }

    /* --------------------------------------------------------------------- */
    /* count                                                                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCountCharAndString() {
        assertEquals(3, StringUtilities.count("banana", 'a'));
        assertEquals(0, StringUtilities.count(null, 'a'));
        assertEquals(0, StringUtilities.count("abc", null));
        assertEquals(2, StringUtilities.count("ababab", "ab"));
        assertEquals(0, StringUtilities.count("abc", ""));
        assertEquals(0, StringUtilities.count("", "a"));
    }

    /* --------------------------------------------------------------------- */
    /* wildcardToRegexString                                                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testWildcardToRegexString() {
        String pattern = StringUtilities.wildcardToRegexString("file-?.txt");
        assertTrue("file-a.txt".matches(pattern));
        assertTrue("file-9.txt".matches(pattern));
        assertFalse("file-12.txt".matches(pattern));

        String escaped = StringUtilities.wildcardToRegexString("a+b(c)");
        // '+' and '(' should be escaped, '.' becomes literal dot
        assertEquals("^a\\+b\\(c\\)$", escaped);
    }

    /* --------------------------------------------------------------------- */
    /* levenshteinDistance                                                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void testLevenshteinDistance() {
        assertEquals(0, StringUtilities.levenshteinDistance("", ""));
        assertEquals(3, StringUtilities.levenshteinDistance("kitten", "sitting"));
        assertEquals(2, StringUtilities.levenshteinDistance(null, "abc"));
        assertEquals(2, StringUtilities.levenshteinDistance("ab", null));
        assertEquals(0, StringUtilities.levenshteinDistance(null, null));
        assertEquals(1, StringUtilities.levenshteinDistance("a", ""));
    }

    /* --------------------------------------------------------------------- */
    /* damerauLevenshteinDistance                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDamerauLevenshteinDistance() {
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("", ""));
        assertEquals(2, StringUtilities.damerauLevenshteinDistance("book", "back"));
        // transposition counts as 1
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("ab", "ba"));
        // null handling
        assertEquals(3, StringUtilities.damerauLevenshteinDistance(null, "abc"));
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("abc", null));
    }

    /* --------------------------------------------------------------------- */
    /* getRandomString / getRandomChar                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetRandomStringDeterministic() {
        Random rnd = new Random(12345L);
        String s = StringUtilities.getRandomString(rnd, 5, 5);
        assertEquals(5, s.length());
        // first character must be uppercase
        assertTrue(Character.isUpperCase(s.charAt(0)));
        // remaining characters must be lowercase letters
        for (int i = 1; i < s.length(); i++) {
            assertTrue(Character.isLowerCase(s.charAt(i)));
        }
        // Expected string with the given seed (verified once)
        assertEquals("Uuwlr", s);
    }

    @Test
    public void testGetRandomChar() {
        Random rnd = new Random(0);
        // first call -> uppercase
        assertEquals("D", StringUtilities.getRandomChar(rnd, true));
        // second call -> lowercase
        assertEquals("b", StringUtilities.getRandomChar(rnd, false));
    }

    /* --------------------------------------------------------------------- */
    /* getBytes / createString / UTF‑8 helpers                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetBytesAndCreateStringRoundTrip() throws UnsupportedEncodingException {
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

    @Test
    public void testCreateUtf8StringAndGetUTF8Bytes() {
        byte[] bytes = StringUtilities.getUTF8Bytes("hello");
        String s = StringUtilities.createUtf8String(bytes);
        assertEquals("hello", s);
    }

    @Test
    public void testCreateStringNullHandling() {
        assertNull(StringUtilities.createString(null, "UTF-8"));
        assertNull(StringUtilities.createUtf8String(null));
    }

    /* --------------------------------------------------------------------- */
    /* hashCodeIgnoreCase                                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testHashCodeIgnoreCase() {
        String a = "AbC";
        String b = "aBc";
        assertEquals(StringUtilities.hashCodeIgnoreCase(a),
                     StringUtilities.hashCodeIgnoreCase(b));
        assertEquals(0, StringUtilities.hashCodeIgnoreCase(null));
    }

    /* --------------------------------------------------------------------- */
    /* trim / trimToEmpty / trimToNull / trimEmptyToDefault                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testTrimMethods() {
        assertNull(StringUtilities.trim(null));
        assertEquals("x", StringUtilities.trim("  x  "));

        assertEquals("", StringUtilities.trimToEmpty(null));
        assertEquals("", StringUtilities.trimToEmpty("   "));
        assertEquals("y", StringUtilities.trimToEmpty("  y  "));

        assertNull(StringUtilities.trimToNull(null));
        assertNull(StringUtilities.trimToNull("   "));
        assertEquals("z", StringUtilities.trimToNull("  z  "));

        assertEquals("def", StringUtilities.trimEmptyToDefault(null, "def"));
        assertEquals("def", StringUtilities.trimEmptyToDefault("   ", "def"));
        assertEquals("ok", StringUtilities.trimEmptyToDefault("  ok  ", "def"));
    }

    /* --------------------------------------------------------------------- */
    /* removeLeadingAndTrailingQuotes                                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testRemoveLeadingAndTrailingQuotes() {
        assertNull(StringUtilities.removeLeadingAndTrailingQuotes(null));
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes(""));
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"text\""));
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"text\"\""));
        assertEquals("inner\"quote", StringUtilities.removeLeadingAndTrailingQuotes("\"inner\"quote\""));
        assertEquals("noquotes", StringUtilities.removeLeadingAndTrailingQuotes("noquotes"));
    }

    /* --------------------------------------------------------------------- */
    /* commaSeparatedStringToSet                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCommaSeparatedStringToSet() {
        Set<String> empty = StringUtilities.commaSeparatedStringToSet(null);
        assertTrue(empty.isEmpty());

        Set<String> result = StringUtilities.commaSeparatedStringToSet(" a ,b,, c ,  ,d");
        Set<String> expected = new LinkedHashSet<>();
        Collections.addAll(expected, "a", "b", "c", "d");
        assertEquals(expected, result);
    }

    /* --------------------------------------------------------------------- */
    /* Additional sanity checks for private helper convertDigit             */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConvertDigitInternal() throws Exception {
        // Use reflection to access the private method
        java.lang.reflect.Method m = StringUtilities.class.getDeclaredMethod("convertDigit", int.class);
        m.setAccessible(true);
        for (int i = 0; i < 16; i++) {
            char expected = "0123456789ABCDEF".charAt(i);
            assertEquals(expected, m.invoke(null, i));
        }
        // values beyond 0‑15 should wrap due to masking
        assertEquals('0', m.invoke(null, 16));
        assertEquals('1', m.invoke(null, 17));
    }
}
