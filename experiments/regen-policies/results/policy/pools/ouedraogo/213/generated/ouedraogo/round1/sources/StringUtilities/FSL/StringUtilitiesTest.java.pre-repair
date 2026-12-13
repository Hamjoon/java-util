package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.nio.charset.StandardCharsets;

/**
 * Comprehensive JUnit‑4 test suite for {@link StringUtilities}.
 * The tests exercise every public (and package‑private) method,
 * covering normal, edge and error conditions.
 */
public class StringUtilitiesTest {

    /* ----------------------------------------------------------------------
     * Equality helpers
     * ---------------------------------------------------------------------- */

    @Test
    public void testEqualsCharSequence() {
        // same reference
        String a = "abc";
        assertTrue(StringUtilities.equals(a, a));

        // both null
        assertTrue(StringUtilities.equals((CharSequence) null, null));

        // one null
        assertFalse(StringUtilities.equals((CharSequence) null, "x"));
        assertFalse(StringUtilities.equals("x", (CharSequence) null));

        // different lengths
        assertFalse(StringUtilities.equals("ab", "abc"));

        // String vs StringBuilder (different concrete types)
        StringBuilder sb = new StringBuilder("abc");
        assertTrue(StringUtilities.equals("abc", sb));

        // mismatch character
        assertFalse(StringUtilities.equals("abc", "abC"));
    }

    @Test
    public void testEqualsStringOverload() {
        assertTrue(StringUtilities.equals("same", "same"));
        assertFalse(StringUtilities.equals("same", "different"));
        assertTrue(StringUtilities.equals(null, null));
        assertFalse(StringUtilities.equals(null, "x"));
    }

    @Test
    public void testEqualsIgnoreCaseCharSequence() {
        assertTrue(StringUtilities.equalsIgnoreCase("AbC", "aBc"));
        assertTrue(StringUtilities.equalsIgnoreCase((CharSequence) null, null));
        assertFalse(StringUtilities.equalsIgnoreCase(null, "a"));
        assertFalse(StringUtilities.equalsIgnoreCase("a", null));
        assertFalse(StringUtilities.equalsIgnoreCase("abc", "ab"));
        // regionMatches false when length mismatch
        assertFalse(StringUtilities.equalsIgnoreCase("abc", "abd"));
    }

    @Test
    public void testEqualsIgnoreCaseStringOverload() {
        assertTrue(StringUtilities.equalsIgnoreCase("TeSt", "tEsT"));
        assertFalse(StringUtilities.equalsIgnoreCase("TeSt", "tEs"));
    }

    @Test
    public void testRegionMatches() {
        // simple case‑sensitive match
        assertTrue(StringUtilities.regionMatches("abcdef", false, 2, "cdef", 0, 4));
        // case‑insensitive
        assertTrue(StringUtilities.regionMatches("abCDef", true, 2, "cdef", 0, 4));
        // out‑of‑bounds parameters
        assertFalse(StringUtilities.regionMatches("abc", false, -1, "a", 0, 1));
        assertFalse(StringUtilities.regionMatches("abc", false, 0, "a", -1, 1));
        assertFalse(StringUtilities.regionMatches("abc", false, 0, "a", 0, -1));
        // region longer than source
        assertFalse(StringUtilities.regionMatches("ab", false, 0, "abc", 0, 3));
    }

    @Test
    public void testEqualsWithTrim() {
        assertTrue(StringUtilities.equalsWithTrim("  foo", "foo  "));
        assertTrue(StringUtilities.equalsWithTrim(null, null));
        assertFalse(StringUtilities.equalsWithTrim(null, "x"));
        assertFalse(StringUtilities.equalsWithTrim("x", null));
    }

    @Test
    public void testEqualsIgnoreCaseWithTrim() {
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("  FoO ", "foo"));
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim(null, null));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("a", null));
    }

    /* ----------------------------------------------------------------------
     * Empty / whitespace / content helpers
     * ---------------------------------------------------------------------- */

    @Test
    public void testIsEmptyAndIsWhitespace() {
        assertTrue(StringUtilities.isEmpty((CharSequence) null));
        assertTrue(StringUtilities.isEmpty(""));
        assertTrue(StringUtilities.isEmpty("   "));
        assertFalse(StringUtilities.isEmpty(" a "));

        assertTrue(StringUtilities.isWhitespace(null));
        assertTrue(StringUtilities.isWhitespace(""));
        assertTrue(StringUtilities.isWhitespace("\t\n "));
        assertFalse(StringUtilities.isWhitespace("x"));
    }

    @Test
    public void testHasContent() {
        assertFalse(StringUtilities.hasContent(null));
        assertFalse(StringUtilities.hasContent(""));
        assertFalse(StringUtilities.hasContent("   "));
        assertTrue(StringUtilities.hasContent("  a  "));
    }

    @Test
    public void testLengthMethods() {
        assertEquals(0, StringUtilities.length((CharSequence) null));
        assertEquals(0, StringUtilities.length((String) null));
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
        assertEquals(4, StringUtilities.lastIndexOf("a/b/c/d", '/'));
        assertEquals(0, StringUtilities.lastIndexOf("/", '/'));
    }

    /* ----------------------------------------------------------------------
     * Hex encode / decode
     * ---------------------------------------------------------------------- */

    @Test
    public void testEncodeDecodeRoundTrip() {
        byte[] data = new byte[] { (byte)0x00, (byte)0x7F, (byte)0x80, (byte)0xFF };
        String encoded = StringUtilities.encode(data);
        assertEquals("007F80FF", encoded);
        byte[] decoded = StringUtilities.decode(encoded);
        assertArrayEquals(data, decoded);
    }

    @Test
    public void testDecodeInvalidLength() {
        assertNull(StringUtilities.decode("ABC")); // odd length
    }

    @Test
    public void testDecodeInvalidHexDigits() {
        // Character.digit returns -1 for non‑hex chars; the method does not guard against it.
        // The resulting byte will be ( -1 * 16 + -1 ) == -17, which is fine for this test.
        byte[] result = StringUtilities.decode("GG");
        assertEquals(1, result.length);
        assertEquals((byte)-17, result[0]);
    }

    /* ----------------------------------------------------------------------
     * Counting occurrences
     * ---------------------------------------------------------------------- */

    @Test
    public void testCountChar() {
        assertEquals(3, StringUtilities.count("banana", 'a'));
        assertEquals(0, StringUtilities.count("banana", 'z'));
        assertEquals(0, StringUtilities.count(null, 'a'));
    }

    @Test
    public void testCountToken() {
        // simple token
        assertEquals(2, StringUtilities.count("ababab", "ab"));
        // overlapping – algorithm moves index by 1, so overlapping counts
        assertEquals(3, StringUtilities.count("aaaa", "aa"));
        // token absent
        assertEquals(0, StringUtilities.count("hello", "x"));
        // null handling
        assertEquals(0, StringUtilities.count(null, "a"));
        assertEquals(0, StringUtilities.count("a", null));
        // empty token or source
        assertEquals(0, StringUtilities.count("", "a"));
        assertEquals(0, StringUtilities.count("a", ""));
    }

    /* ----------------------------------------------------------------------
     * Wildcard conversion
     * ---------------------------------------------------------------------- */

    @Test
    public void testWildcardToRegexString() {
        assertEquals("^.*$", StringUtilities.wildcardToRegexString("*"));
        assertEquals("^a.b$", StringUtilities.wildcardToRegexString("a?b"));
        // special regex characters must be escaped
        assertEquals("^\\(foo\\)\\[bar\\]\\{baz\\}\\$", StringUtilities.wildcardToRegexString("(foo)[bar]{baz}$"));
        // mix of literals and wildcards
        assertEquals("^file.*\\.txt$", StringUtilities.wildcardToRegexString("file*.txt"));
    }

    /* ----------------------------------------------------------------------
     * Levenshtein distance
     * ---------------------------------------------------------------------- */

    @Test
    public void testLevenshteinDistance() {
        // both null -> 0
        assertEquals(0, StringUtilities.levenshteinDistance(null, null));
        // one null
        assertEquals(3, StringUtilities.levenshteinDistance(null, "abc"));
        assertEquals(4, StringUtilities.levenshteinDistance("test", null));
        // empty strings
        assertEquals(0, StringUtilities.levenshteinDistance("", ""));
        // classic example
        assertEquals(3, StringUtilities.levenshteinDistance("kitten", "sitting"));
        // identical strings
        assertEquals(0, StringUtilities.levenshteinDistance("same", "same"));
    }

    /* ----------------------------------------------------------------------
     * Damerau–Levenshtein distance
     * ---------------------------------------------------------------------- */

    @Test
    public void testDamerauLevenshteinDistance() {
        // null handling mirrors Levenshtein
        assertEquals(0, StringUtilities.damerauLevenshteinDistance(null, null));
        assertEquals(2, StringUtilities.damerauLevenshteinDistance(null, "ab"));
        // simple transposition
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("ab", "ba"));
        // no transposition needed
        assertEquals(2, StringUtilities.damerauLevenshteinDistance("ab", "cd"));
        // longer example with a transposition inside
        assertEquals(2, StringUtilities.damerauLevenshteinDistance("book", "boko"));
    }

    /* ----------------------------------------------------------------------
     * Random string utilities
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetRandomStringDeterministic() {
        Random rng = new Random(12345L);
        String s = StringUtilities.getRandomString(rng, 5, 5);
        assertEquals(5, s.length());
        assertTrue(Character.isUpperCase(s.charAt(0)));
        // verify that all other chars are lowercase letters
        for (int i = 1; i < s.length(); i++) {
            assertTrue(Character.isLowerCase(s.charAt(i)));
        }
    }

    @Test
    public void testGetRandomCharUpperAndLower() {
        Random rng = new Random(0);
        // Uppercase request
        String up = StringUtilities.getRandomChar(rng, true);
        assertEquals(1, up.length());
        assertTrue(Character.isUpperCase(up.charAt(0)));
        // Lowercase request
        String low = StringUtilities.getRandomChar(rng, false);
        assertEquals(1, low.length());
        assertTrue(Character.isLowerCase(low.charAt(0)));
    }

    /* ----------------------------------------------------------------------
     * Encoding / decoding byte arrays
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetBytesValidEncoding() {
        byte[] bytes = StringUtilities.getBytes("hello", "UTF-8");
        assertArrayEquals("hello".getBytes(StandardCharsets.UTF_8), bytes);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetBytesUnsupportedEncoding() {
        StringUtilities.getBytes("test", "UNSUPPORTED-ENCODING");
    }

    @Test
    public void testCreateUtf8StringDeprecatedAndNew() {
        byte[] data = "sample".getBytes(StandardCharsets.UTF_8);
        assertEquals("sample", StringUtilities.createUtf8String(data));
        assertEquals("sample", StringUtilities.createUTF8String(data));
    }

    @Test
    public void testGetUTF8Bytes() {
        byte[] bytes = StringUtilities.getUTF8Bytes("abc");
        assertArrayEquals("abc".getBytes(StandardCharsets.UTF_8), bytes);
    }

    @Test
    public void testCreateStringWithEncoding() {
        byte[] data = "ö".getBytes(StandardCharsets.UTF_8);
        String s = StringUtilities.createString(data, "UTF-8");
        assertEquals("ö", s);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateStringUnsupportedEncoding() {
        StringUtilities.createString(new byte[]{0x00}, "NOPE");
    }

    /* ----------------------------------------------------------------------
     * hashCodeIgnoreCase
     * ---------------------------------------------------------------------- */

    @Test
    public void testHashCodeIgnoreCaseAsciiPath() {
        Locale original = Locale.getDefault();
        try {
            Locale.setDefault(Locale.US); // forces ASCII compatible path
            int h1 = StringUtilities.hashCodeIgnoreCase("AbC");
            int h2 = StringUtilities.hashCodeIgnoreCase("aBc");
            assertEquals(h1, h2);
            assertEquals(0, StringUtilities.hashCodeIgnoreCase(null));
        } finally {
            Locale.setDefault(original);
        }
    }

    /* ----------------------------------------------------------------------
     * Trimming helpers
     * ---------------------------------------------------------------------- */

    @Test
    public void testTrim() {
        assertNull(StringUtilities.trim(null));
        assertEquals("x", StringUtilities.trim("  x  "));
    }

    @Test
    public void testTrimToEmpty() {
        assertEquals("", StringUtilities.trimToEmpty(null));
        assertEquals("", StringUtilities.trimToEmpty("   "));
        assertEquals("y", StringUtilities.trimToEmpty(" y "));
    }

    @Test
    public void testTrimToNull() {
        assertNull(StringUtilities.trimToNull(null));
        assertNull(StringUtilities.trimToNull("   "));
        assertEquals("z", StringUtilities.trimToNull(" z "));
    }

    @Test
    public void testTrimEmptyToDefault() {
        assertEquals("def", StringUtilities.trimEmptyToDefault(null, "def"));
        assertEquals("def", StringUtilities.trimEmptyToDefault("   ", "def"));
        assertEquals("val", StringUtilities.trimEmptyToDefault(" val ", "def"));
    }

    /* ----------------------------------------------------------------------
     * Quote removal
     * ---------------------------------------------------------------------- */

    @Test
    public void testRemoveLeadingAndTrailingQuotes() {
        assertNull(StringUtilities.removeLeadingAndTrailingQuotes(null));
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes(""));
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"text\""));
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"\"text\"\"\""));
        assertEquals("text \"inner\" quotes", StringUtilities.removeLeadingAndTrailingQuotes("\"text \"inner\" quotes\""));
        // No leading/trailing quotes – string unchanged
        assertEquals("noquotes", StringUtilities.removeLeadingAndTrailingQuotes("noquotes"));
    }

    /* ----------------------------------------------------------------------
     * CSV to Set conversion
     * ---------------------------------------------------------------------- */

    @Test
    public void testCommaSeparatedStringToSet() {
        Set<String> empty = StringUtilities.commaSeparatedStringToSet(null);
        assertTrue(empty.isEmpty());

        Set<String> whitespace = StringUtilities.commaSeparatedStringToSet("   ");
        assertTrue(whitespace.isEmpty());

        Set<String> result = StringUtilities.commaSeparatedStringToSet(" a, b ,c , a ,  ");
        // order is not guaranteed; verify content only
        assertThat(result, containsInAnyOrder("a", "b", "c"));
        assertEquals(3, result.size());
    }

    /* ----------------------------------------------------------------------
     * Additional sanity checks for public API coverage
     * ---------------------------------------------------------------------- */

    @Test
    public void testIsEmptyStringOverload() {
        assertTrue(StringUtilities.isEmpty((String) null));
        assertTrue(StringUtilities.isEmpty(""));
        assertTrue(StringUtilities.isEmpty("   "));
        assertFalse(StringUtilities.isEmpty("x"));
    }

    @Test
    public void testIsWhitespaceWithNonStringCharSequence() {
        CharSequence cs = new StringBuilder(" \t\n");
        assertTrue(StringUtilities.isWhitespace(cs));
        CharSequence cs2 = new StringBuilder("a");
        assertFalse(StringUtilities.isWhitespace(cs2));
    }

    @Test
    public void testLengthStringOverload() {
        assertEquals(0, StringUtilities.length((String) null));
        assertEquals(4, StringUtilities.length("test"));
    }
}
