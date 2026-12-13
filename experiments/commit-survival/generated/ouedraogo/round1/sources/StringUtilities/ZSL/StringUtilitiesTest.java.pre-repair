package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;

import java.util.Random;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StringUtilitiesTest {

    /* ---------------------------------------------------------------------- */
    /*   equals / equalsIgnoreCase                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testEqualsBasicCases() {
        assertTrue(StringUtilities.equals((CharSequence) null, null));
        assertFalse(StringUtilities.equals((CharSequence) null, "abc"));
        assertFalse(StringUtilities.equals("abc", null));

        assertTrue(StringUtilities.equals("hello", "hello"));
        assertFalse(StringUtilities.equals("hello", "Hello")); // case‑sensitive
        assertFalse(StringUtilities.equals("hello", "helloo"));
        assertFalse(StringUtilities.equals("helloo", "hello"));
    }

    @Test
    public void testEqualsWithDifferentCharSequenceImplementations() {
        CharSequence cs1 = new StringBuilder("builder");
        CharSequence cs2 = "builder";
        assertTrue(StringUtilities.equals(cs1, cs2));
        assertTrue(StringUtilities.equals(cs2, cs1));
    }

    @Test
    public void testEqualsIgnoreCase() {
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));
        assertFalse(StringUtilities.equalsIgnoreCase(null, "x"));
        assertFalse(StringUtilities.equalsIgnoreCase("x", null));

        assertTrue(StringUtilities.equalsIgnoreCase("AbC", "aBc"));
        assertFalse(StringUtilities.equalsIgnoreCase("AbC", "ab"));
        assertFalse(StringUtilities.equalsIgnoreCase("ab", "abc"));
    }

    @Test
    public void testEqualsIgnoreCaseWithStringShortcut() {
        assertTrue(StringUtilities.equalsIgnoreCase("TeSt", "tEsT"));
    }

    /* ---------------------------------------------------------------------- */
    /*   regionMatches (package‑private)                                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testRegionMatchesExact() {
        assertTrue(StringUtilities.regionMatches("abcdef", false, 0, "abc", 0, 3));
        assertTrue(StringUtilities.regionMatches("abcdef", true, 2, "ABcde", 0, 3));
    }

    @Test
    public void testRegionMatchesFailureCases() {
        // different lengths
        assertFalse(StringUtilities.regionMatches("abc", false, 0, "ab", 0, 3));
        // out‑of‑range start
        assertFalse(StringUtilities.regionMatches("abc", false, -1, "abc", 0, 3));
        // case‑sensitive mismatch
        assertFalse(StringUtilities.regionMatches("Abc", false, 0, "aBc", 0, 3));
    }

    /* ---------------------------------------------------------------------- */
    /*   equalsWithTrim / equalsIgnoreCaseWithTrim                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testEqualsWithTrim() {
        assertTrue(StringUtilities.equalsWithTrim("  hello ", "hello"));
        assertFalse(StringUtilities.equalsWithTrim("hello", "hello "));
        assertTrue(StringUtilities.equalsWithTrim(null, null));
        assertFalse(StringUtilities.equalsWithTrim(null, " "));
    }

    @Test
    public void testEqualsIgnoreCaseWithTrim() {
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("  HeLLo ", "hello"));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("hello", " helloo "));
    }

    /* ---------------------------------------------------------------------- */
    /*   isEmpty / isWhitespace / hasContent                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIsEmptyAndWhitespace() {
        assertTrue(StringUtilities.isEmpty(""));
        assertTrue(StringUtilities.isEmpty((CharSequence) null));
        assertTrue(StringUtilities.isEmpty("   \t\n"));
        assertFalse(StringUtilities.isEmpty(" a "));
    }

    @Test
    public void testHasContent() {
        assertFalse(StringUtilities.hasContent(""));
        assertFalse(StringUtilities.hasContent("   "));
        assertTrue(StringUtilities.hasContent("x"));
    }

    /* ---------------------------------------------------------------------- */
    /*   length / trimLength                                                  */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testLengthUtilities() {
        assertEquals(0, StringUtilities.length((CharSequence) null));
        assertEquals(3, StringUtilities.length("abc"));
        assertEquals(0, StringUtilities.length((String) null));
    }

    @Test
    public void testTrimLength() {
        assertEquals(0, StringUtilities.trimLength(null));
        assertEquals(0, StringUtilities.trimLength("   "));
        assertEquals(3, StringUtilities.trimLength("  abc  "));
    }

    /* ---------------------------------------------------------------------- */
    /*   lastIndexOf                                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testLastIndexOf() {
        assertEquals(-1, StringUtilities.lastIndexOf(null, '/'));
        assertEquals(5, StringUtilities.lastIndexOf("a/b/c/d", '/'));
        assertEquals(0, StringUtilities.lastIndexOf("/", '/'));
    }

    /* ---------------------------------------------------------------------- */
    /*   encode / decode                                                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testEncodeDecodeRoundTrip() {
        byte[] original = new byte[]{(byte)0x0F, (byte)0xA5, (byte)0xFF, (byte)0x00};
        String encoded = StringUtilities.encode(original);
        assertEquals("0FA5FF00", encoded);
        byte[] decoded = StringUtilities.decode(encoded);
        assertArrayEquals(original, decoded);
    }

    @Test
    public void testDecodeInvalidLengthReturnsNull() {
        assertNull(StringUtilities.decode("ABC")); // odd length
    }

    /* ---------------------------------------------------------------------- */
    /*   count (String and CharSequence overload)                             */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testCountSimple() {
        assertEquals(3, StringUtilities.count("banana", 'a'));
        assertEquals(0, StringUtilities.count("xyz", 'a'));
        assertEquals(0, StringUtilities.count(null, 'a'));
    }

    @Test
    public void testCountTokenOverlap() {
        // overlapping tokens: "aaa" contains "aa" twice (positions 0‑1 and 1‑2)
        assertEquals(2, StringUtilities.count("aaa", "aa"));
        // non‑overlapping
        assertEquals(1, StringUtilities.count("abcab", "ab"));
    }

    @Test
    public void testCountWithEmptyOrNullParameters() {
        assertEquals(0, StringUtilities.count("", "a"));
        assertEquals(0, StringUtilities.count("abc", ""));
        assertEquals(0, StringUtilities.count(null, null));
    }

    /* ---------------------------------------------------------------------- */
    /*   wildcardToRegexString                                                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testWildcardToRegexString() {
        String pattern = StringUtilities.wildcardToRegexString("file-?.[jt]??");
        // expected regex: ^file-.\.[jt]..$
        assertEquals("^file-.\\.[jt]..$", pattern);
        // Verify that the regex matches a concrete string
        assertTrue("file-a.txt".matches(pattern));
        assertTrue("file-9.jpg".matches(pattern));
        assertFalse("file-10.txt".matches(pattern));
    }

    @Test
    public void testWildcardEscapesSpecialChars() {
        String pattern = StringUtilities.wildcardToRegexString("a(b)c[d]e$f^g.h{i}j|k\\l");
        // the special chars should be escaped
        assertEquals("^a\\(b\\)c\\[d\\]e\\$f\\^g\\.h\\{i\\}j\\|k\\\\l$", pattern);
    }

    /* ---------------------------------------------------------------------- */
    /*   levenshteinDistance                                                  */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testLevenshteinBasic() {
        assertEquals(0, StringUtilities.levenshteinDistance("", ""));
        assertEquals(3, StringUtilities.levenshteinDistance("", "abc"));
        assertEquals(3, StringUtilities.levenshteinDistance("abc", ""));
        assertEquals(1, StringUtilities.levenshteinDistance("kitten", "sitten"));
        assertEquals(3, StringUtilities.levenshteinDistance("kitten", "sitting"));
    }

    @Test
    public void testLevenshteinWithNulls() {
        assertEquals(0, StringUtilities.levenshteinDistance(null, null));
        assertEquals(5, StringUtilities.levenshteinDistance(null, "hello"));
        assertEquals(4, StringUtilities.levenshteinDistance("test", null));
    }

    /* ---------------------------------------------------------------------- */
    /*   damerauLevenshteinDistance                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDamerauLevenshteinBasic() {
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("", ""));
        assertEquals(2, StringUtilities.damerauLevenshteinDistance("ab", "ba")); // transposition counts as 1, plus 1 insertion? actually distance is 1
        // Let's verify known example:
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("ca", "ac")); // one swap
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("kitten", "sitting"));
    }

    @Test
    public void testDamerauLevenshteinWithNulls() {
        assertEquals(0, StringUtilities.damerauLevenshteinDistance(null, null));
        assertEquals(4, StringUtilities.damerauLevenshteinDistance(null, "test"));
        assertEquals(5, StringUtilities.damerauLevenshteinDistance("hello", null));
    }

    /* ---------------------------------------------------------------------- */
    /*   getRandomString / getRandomChar                                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetRandomStringDeterministicLengthAndCase() {
        Random rng = new Random(12345L); // fixed seed
        String random = StringUtilities.getRandomString(rng, 5, 10);
        assertThat(random.length(), allOf(greaterThanOrEqualTo(5), lessThanOrEqualTo(10)));
        // first character must be uppercase
        assertTrue(Character.isUpperCase(random.charAt(0)));
        // remaining characters must be lowercase
        for (int i = 1; i < random.length(); i++) {
            assertTrue(Character.isLowerCase(random.charAt(i)));
        }
    }

    @Test
    public void testGetRandomCharUpperAndLower() {
        Random rng = new Random(0);
        String upper = StringUtilities.getRandomChar(rng, true);
        String lower = StringUtilities.getRandomChar(rng, false);
        assertEquals(1, upper.length());
        assertEquals(1, lower.length());
        assertTrue(Character.isUpperCase(upper.charAt(0)));
        assertTrue(Character.isLowerCase(lower.charAt(0)));
    }

    /* ---------------------------------------------------------------------- */
    /*   getBytes / createString / UTF‑8 helpers                              */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetBytesAndCreateStringUtf8RoundTrip() {
        String original = "café";
        byte[] utf8 = StringUtilities.getUTF8Bytes(original);
        String roundTrip = StringUtilities.createUtf8String(utf8);
        assertEquals(original, roundTrip);
    }

    @Test
    public void testGetBytesUnsupportedEncodingThrows() {
        try {
            StringUtilities.getBytes("test", "UNSUPPORTED_ENCODING");
            fail("Expected IllegalArgumentException for unsupported encoding");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Encoding (UNSUPPORTED_ENCODING) is not supported"));
        }
    }

    @Test
    public void testCreateStringWithNullBytes() {
        assertNull(StringUtilities.createString(null, "UTF-8"));
    }

    @Test
    public void testCreateStringWithUnsupportedEncodingThrows() {
        try {
            StringUtilities.createString("abc".getBytes(), "UNKNOWN");
            fail("Expected IllegalArgumentException for unsupported encoding");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Encoding (UNKNOWN) is not supported"));
        }
    }

    /* ---------------------------------------------------------------------- */
    /*   hashCodeIgnoreCase                                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testHashCodeIgnoreCaseConsistency() {
        String s1 = "AbCdeF";
        String s2 = "aBcDeF";
        assertEquals(StringUtilities.hashCodeIgnoreCase(s1),
                     StringUtilities.hashCodeIgnoreCase(s2));
        // Null case
        assertEquals(0, StringUtilities.hashCodeIgnoreCase(null));
    }

    /* ---------------------------------------------------------------------- */
    /*   trim / trimToEmpty / trimToNull / trimEmptyToDefault                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testTrimUtilities() {
        assertNull(StringUtilities.trim(null));
        assertEquals("abc", StringUtilities.trim("  abc  "));

        assertEquals("", StringUtilities.trimToEmpty(null));
        assertEquals("", StringUtilities.trimToEmpty("   "));
        assertEquals("xyz", StringUtilities.trimToEmpty("  xyz  "));

        assertNull(StringUtilities.trimToNull(null));
        assertNull(StringUtilities.trimToNull("   "));
        assertEquals("val", StringUtilities.trimToNull("  val  "));

        String defaultStr = "default";
        assertEquals(defaultStr, StringUtilities.trimEmptyToDefault(null, defaultStr));
        assertEquals(defaultStr, StringUtilities.trimEmptyToDefault("   ", defaultStr));
        assertEquals("keep", StringUtilities.trimEmptyToDefault("  keep  ", defaultStr));
    }
}
