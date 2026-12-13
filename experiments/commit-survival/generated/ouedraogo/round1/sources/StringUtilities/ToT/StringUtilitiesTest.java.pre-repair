package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Before;
import java.util.Random;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StringUtilitiesTest {

    private Random random;

    @Before
    public void setUp() {
        // Fixed seed makes getRandomString deterministic for testing
        random = new Random(12345L);
    }

    /* ==================== equals / equalsIgnoreCase ==================== */

    @Test
    public void testEquals_SameReferenceAndNulls() {
        String s = "test";
        assertTrue(StringUtilities.equals(s, s));          // same reference
        assertTrue(StringUtilities.equals(null, null));  // both null
        assertFalse(StringUtilities.equals(s, null));      // one null
    }

    @Test
    public void testEquals_DifferentTypesAndContent() {
        CharSequence cs1 = new StringBuilder("Abc");
        CharSequence cs2 = "Abc";
        CharSequence cs3 = "abc";

        assertTrue(StringUtilities.equals(cs1, cs2));
        assertFalse(StringUtilities.equals(cs1, cs3));
    }

    @Test
    public void testEqualsIgnoreCase_VariousScenarios() {
        assertTrue(StringUtilities.equalsIgnoreCase("Hello", "hello"));
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));
        assertFalse(StringUtilities.equalsIgnoreCase("Hello", null));
        assertFalse(StringUtilities.equalsIgnoreCase("Hello", "World"));
    }

    @Test
    public void testRegionMatches_CaseSensitiveAndInsensitive() {
        CharSequence src = "AbCdEf";
        CharSequence sub = "bcd";

        // case‑insensitive match
        assertTrue(StringUtilities.regionMatches(src, true, 1, sub, 0, sub.length()));

        // case‑sensitive should fail
        assertFalse(StringUtilities.regionMatches(src, false, 1, sub, 0, sub.length()));

        // invalid parameters (negative start) → false
        assertFalse(StringUtilities.regionMatches(src, true, -1, sub, 0, sub.length()));
    }

    /* ==================== equalsWithTrim / equalsIgnoreCaseWithTrim ==================== */

    @Test
    public void testEqualsWithTrim() {
        assertTrue(StringUtilities.equalsWithTrim("  abc  ", "abc"));
        assertFalse(StringUtilities.equalsWithTrim(" abc ", "ab c"));
        assertTrue(StringUtilities.equalsWithTrim(null, null));
        assertFalse(StringUtilities.equalsWithTrim("x", null));
    }

    @Test
    public void testEqualsIgnoreCaseWithTrim() {
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("  ABC ", "abc"));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("  ABC ", "ab d"));
    }

    /* ==================== isEmpty / isWhitespace / hasContent ==================== */

    @Test
    public void testIsEmptyAndWhitespace() {
        assertTrue(StringUtilities.isEmpty(""));
        assertTrue(StringUtilities.isEmpty("   "));
        assertTrue(StringUtilities.isEmpty(null));
        assertFalse(StringUtilities.isEmpty(" a "));
    }

    @Test
    public void testHasContent() {
        assertFalse(StringUtilities.hasContent(""));
        assertFalse(StringUtilities.hasContent("  "));
        assertTrue(StringUtilities.hasContent("x"));
    }

    /* ==================== length / trimLength ==================== */

    @Test
    public void testLengthUtilities() {
        assertEquals(0, StringUtilities.length((String) null));
        assertEquals(3, StringUtilities.length("abc"));
        assertEquals(0, StringUtilities.length((CharSequence) null));
        assertEquals(5, StringUtilities.length(new StringBuilder("hello")));
    }

    @Test
    public void testTrimLength() {
        assertEquals(0, StringUtilities.trimLength("   "));
        assertEquals(3, StringUtilities.trimLength("  abc  "));
    }

    /* ==================== lastIndexOf ==================== */

    @Test
    public void testLastIndexOf() {
        assertEquals(-1, StringUtilities.lastIndexOf(null, '/'));
        assertEquals(5, StringUtilities.lastIndexOf("a/b/c/d", '/'));
        assertEquals(0, StringUtilities.lastIndexOf("/", '/'));
    }

    /* ==================== decode / encode ==================== */

    @Test
    public void testDecodeEvenLength() {
        String hex = "0A1B2C";
        byte[] expected = new byte[] {0x0A, 0x1B, 0x2C};
        assertArrayEquals(expected, StringUtilities.decode(hex));
    }

    @Test
    public void testDecodeOddLengthReturnsNull() {
        assertNull(StringUtilities.decode("ABC")); // odd number of chars
    }

    @Test
    public void testEncodeDecodeRoundTrip() {
        byte[] data = new byte[] {(byte)0xFF, 0x00, 0x7A, 0x13};
        String encoded = StringUtilities.encode(data);
        assertEquals("FF007A13", encoded);
        assertArrayEquals(data, StringUtilities.decode(encoded));
    }

    /* ==================== count ==================== */

    @Test
    public void testCountSimple() {
        assertEquals(3, StringUtilities.count("banana", 'a'));
        assertEquals(0, StringUtilities.count(null, 'a'));
        assertEquals(0, StringUtilities.count("test", null));
    }

    @Test
    public void testCountToken() {
        assertEquals(2, StringUtilities.count("ababab", "ab"));
        assertEquals(0, StringUtilities.count("abc", "d"));
        assertEquals(0, StringUtilities.count("", "a"));
        assertEquals(0, StringUtilities.count("abc", ""));
    }

    /* ==================== wildcardToRegexString ==================== */

    @Test
    public void testWildcardToRegexString() {
        String wildcard = "*file?.[cC][sS][vV]";
        String regex = StringUtilities.wildcardToRegexString(wildcard);
        assertThat(regex, matchesPattern("^.*file.\\.[cC][sS][vV]$"));
    }

    /* ==================== levenshteinDistance ==================== */

    @Test
    public void testLevenshteinDistanceBasic() {
        assertEquals(0, StringUtilities.levenshteinDistance("", ""));
        assertEquals(3, StringUtilities.levenshteinDistance("", "abc"));
        assertEquals(2, StringUtilities.levenshteinDistance("kitten", "sitting"));
    }

    @Test
    public void testLevenshteinDistanceNulls() {
        assertEquals(0, StringUtilities.levenshteinDistance(null, null));
        assertEquals(4, StringUtilities.levenshteinDistance(null, "test"));
        assertEquals(5, StringUtilities.levenshteinDistance("hello", null));
    }

    /* ==================== damerauLevenshteinDistance ==================== */

    @Test
    public void testDamerauLevenshteinDistanceTransposition() {
        // "ca" -> "ac" is a single transposition
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("ca", "ac"));
        // No transposition, just substitution
        assertEquals(2, StringUtilities.damerauLevenshteinDistance("ab", "cd"));
    }

    @Test
    public void testDamerauLevenshteinDistanceNulls() {
        assertEquals(0, StringUtilities.damerauLevenshteinDistance(null, null));
        assertEquals(3, StringUtilities.damerauLevenshteinDistance(null, "cat"));
        assertEquals(4, StringUtilities.damerauLevenshteinDistance("test", null));
    }

    /* ==================== getRandomString / getRandomChar ==================== */

    @Test
    public void testGetRandomStringDeterministicLengthAndCase() {
        String randomStr = StringUtilities.getRandomString(random, 5, 5);
        assertEquals(5, randomStr.length());
        assertTrue(Character.isUpperCase(randomStr.charAt(0)));
        // subsequent characters should be lower case
        for (int i = 1; i < randomStr.length(); i++) {
            assertTrue(Character.isLowerCase(randomStr.charAt(i)));
        }
        // With the fixed seed we can assert the exact string
        assertEquals("Kqjqn", randomStr);
    }

    @Test
    public void testGetRandomCharUpperAndLower() {
        // Upper case
        String upper = StringUtilities.getRandomChar(new Random(1L), true);
        assertEquals(1, upper.length());
        assertTrue(Character.isUpperCase(upper.charAt(0)));

        // Lower case
        String lower = StringUtilities.getRandomChar(new Random(1L), false);
        assertEquals(1, lower.length());
        assertTrue(Character.isLowerCase(lower.charAt(0)));
    }

    /* ==================== getBytes / createString / UTF‑8 helpers ==================== */

    @Test
    public void testGetBytesValidEncoding() {
        byte[] utf8 = StringUtilities.getBytes("café", "UTF-8");
        assertNotNull(utf8);
        assertEquals(5, utf8.length); // c a f é (2 bytes for é)
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetBytesInvalidEncodingThrows() {
        StringUtilities.getBytes("test", "UNSUPPORTED-ENCODING");
    }

    @Test
    public void testCreateStringAndUtf8Helpers() {
        byte[] data = StringUtilities.getUTF8Bytes("hello");
        String roundTrip = StringUtilities.createUtf8String(data);
        assertEquals("hello", roundTrip);
    }

    @Test
    public void testCreateStringWithNull() {
        assertNull(StringUtilities.createString(null, "UTF-8"));
        assertNull(StringUtilities.createUTF8String(null));
    }

    /* ==================== hashCodeIgnoreCase ==================== */

    @Test
    public void testHashCodeIgnoreCaseConsistency() {
        String s1 = "AbC";
        String s2 = "aBc";
        assertEquals(StringUtilities.hashCodeIgnoreCase(s1),
                     StringUtilities.hashCodeIgnoreCase(s2));
        // Null handling
        assertEquals(0, StringUtilities.hashCodeIgnoreCase(null));
    }

    /* ==================== trim / trimToEmpty / trimToNull / trimEmptyToDefault ==================== */

    @Test
    public void testTrimUtilities() {
        assertNull(StringUtilities.trim(null));
        assertEquals("abc", StringUtilities.trim("  abc  "));

        assertEquals("", StringUtilities.trimToEmpty(null));
        assertEquals("", StringUtilities.trimToEmpty("   "));

        assertNull(StringUtilities.trimToNull("   "));
        assertEquals("x", StringUtilities.trimToNull(" x "));

        String defaulted = StringUtilities.trimEmptyToDefault(null, "def");
        assertEquals("def", defaulted);
        defaulted = StringUtilities.trimEmptyToDefault("   ", "def");
        assertEquals("def", defaulted);
        defaulted = StringUtilities.trimEmptyToDefault("  ok  ", "def");
        assertEquals("ok", defaulted);
    }
}
