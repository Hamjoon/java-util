package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.regex.Pattern;
import java.nio.charset.StandardCharsets;

/**
 * Comprehensive JUnit4 test suite for {@link StringUtilities}.
 */
public class StringUtilitiesTest {

    /* --------------------------------------------------------------------- */
    /*                     Equality and Comparison Tests                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEqualsBasic() {
        assertTrue(StringUtilities.equals("abc", "abc"));
        assertFalse(StringUtilities.equals("abc", "ABC"));
        assertFalse(StringUtilities.equals("abc", null));
        assertTrue(StringUtilities.equals(null, null));
    }

    @Test
    public void testEqualsCharSequence() {
        CharSequence cs1 = new StringBuilder("xyz");
        CharSequence cs2 = "xyz";
        assertTrue(StringUtilities.equals(cs1, cs2));
        assertFalse(StringUtilities.equals(cs1, "xy"));
    }

    @Test
    public void testEqualsIgnoreCase() {
        assertTrue(StringUtilities.equalsIgnoreCase("TeSt", "test"));
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));
        assertFalse(StringUtilities.equalsIgnoreCase(null, "test"));
        assertFalse(StringUtilities.equalsIgnoreCase("test", null));
    }

    @Test
    public void testEqualsWithTrim() {
        assertTrue(StringUtilities.equalsWithTrim("  hello ", "hello"));
        assertTrue(StringUtilities.equalsWithTrim(null, null));
        assertFalse(StringUtilities.equalsWithTrim("hello", null));
    }

    @Test
    public void testEqualsIgnoreCaseWithTrim() {
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("  HeLLo ", "hello"));
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim(null, null));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("hello", null));
    }

    /* --------------------------------------------------------------------- */
    /*                         Empty / Whitespace Tests                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsEmptyAndWhitespace() {
        assertTrue(StringUtilities.isEmpty(""));
        assertTrue(StringUtilities.isEmpty("   "));
        assertTrue(StringUtilities.isEmpty((String) null));
        assertFalse(StringUtilities.isEmpty(" a "));
        assertTrue(StringUtilities.isWhitespace("\t\n\r"));
        assertFalse(StringUtilities.isWhitespace("x"));
    }

    @Test
    public void testHasContent() {
        assertFalse(StringUtilities.hasContent("   "));
        assertTrue(StringUtilities.hasContent("  a "));
        assertFalse(StringUtilities.hasContent(null));
    }

    /* --------------------------------------------------------------------- */
    /*                           Length Utilities Tests                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testLength() {
        assertEquals(0, StringUtilities.length((String) null));
        assertEquals(0, StringUtilities.length(""));
        assertEquals(5, StringUtilities.length("hello"));
    }

    @Test
    public void testTrimLength() {
        assertEquals(0, StringUtilities.trimLength(null));
        assertEquals(0, StringUtilities.trimLength("   "));
        assertEquals(4, StringUtilities.trimLength("  test  "));
    }

    @Test
    public void testLastIndexOf() {
        assertEquals(-1, StringUtilities.lastIndexOf(null, '/'));
        assertEquals(5, StringUtilities.lastIndexOf("a/b/c/d", '/'));
        assertEquals(0, StringUtilities.lastIndexOf("x", 'x'));
    }

    /* --------------------------------------------------------------------- */
    /*                         Encode / Decode Tests                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEncodeDecodeRoundTrip() {
        byte[] original = new byte[] { (byte)0xAB, (byte)0x01, (byte)0xFF };
        String encoded = StringUtilities.encode(original);
        byte[] decoded = StringUtilities.decode(encoded);
        assertArrayEquals(original, decoded);
    }

    @Test
    public void testDecodeInvalidLength() {
        assertNull(StringUtilities.decode("ABC")); // odd length
    }

    @Test
    public void testEncodeProducesHex() {
        byte[] data = new byte[] { 0x0F, 0xA0 };
        String hex = StringUtilities.encode(data);
        assertEquals("0FA0", hex);
    }

    /* --------------------------------------------------------------------- */
    /*                              Count Tests                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCountChar() {
        assertEquals(3, StringUtilities.count("banana", 'a'));
        assertEquals(0, StringUtilities.count(null, 'a'));
        assertEquals(0, StringUtilities.count("test", '\0'));
    }

    @Test
    public void testCountSubstring() {
        assertEquals(2, StringUtilities.count("ababab", "ab"));
        // overlapping occurrences: "aaa" contains "aa" twice when scanning with index+1
        assertEquals(2, StringUtilities.count("aaa", "aa"));
        assertEquals(0, StringUtilities.count("abc", "d"));
        assertEquals(0, StringUtilities.count(null, "a"));
        assertEquals(0, StringUtilities.count("a", null));
    }

    /* --------------------------------------------------------------------- */
    /*                         Wildcard to Regex Tests                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testWildcardToRegexString() {
        String wc = "*test?.(txt|doc)";
        String regex = StringUtilities.wildcardToRegexString(wc);
        assertThat(regex, startsWith("^"));
        assertThat(regex, endsWith("$"));
        Pattern p = Pattern.compile(regex);
        assertTrue(p.matcher("mytest1.txt").matches());
        assertTrue(p.matcher("testA.doc").matches());
        assertFalse(p.matcher("testAB.txt").matches());
    }

    /* --------------------------------------------------------------------- */
    /*                        Levenshtein Distance Tests                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testLevenshteinDistanceBasic() {
        assertEquals(0, StringUtilities.levenshteinDistance("", ""));
        assertEquals(3, StringUtilities.levenshteinDistance("kitten", "sitting"));
        assertEquals(2, StringUtilities.levenshteinDistance(null, "ab"));
        assertEquals(2, StringUtilities.levenshteinDistance("ab", null));
    }

    @Test
    public void testDamerauLevenshteinDistanceBasic() {
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("", ""));
        assertEquals(2, StringUtilities.damerauLevenshteinDistance("book", "back"));
        // transposition case
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("ca", "ac"));
    }

    /* --------------------------------------------------------------------- */
    /*                         Random String Generation Tests                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetRandomStringLengthAndCase() {
        Random rng = new Random(12345L); // deterministic seed
        String random = StringUtilities.getRandomString(rng, 5, 10);
        assertTrue(random.length() >= 5 && random.length() <= 10);
        // first character must be uppercase
        assertTrue(Character.isUpperCase(random.charAt(0)));
        // remaining characters must be lowercase
        for (int i = 1; i < random.length(); i++) {
            assertTrue(Character.isLowerCase(random.charAt(i)));
        }
    }

    @Test
    public void testGetRandomChar() {
        Random rng = new Random(1L);
        String upper = StringUtilities.getRandomChar(rng, true);
        String lower = StringUtilities.getRandomChar(rng, false);
        assertEquals(1, upper.length());
        assertEquals(1, lower.length());
        assertTrue(Character.isUpperCase(upper.charAt(0)));
        assertTrue(Character.isLowerCase(lower.charAt(0)));
    }

    /* --------------------------------------------------------------------- */
    /*                     Byte Conversion Encoding Tests                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetBytesWithValidEncoding() {
        byte[] bytes = StringUtilities.getBytes("hello", "UTF-8");
        assertArrayEquals("hello".getBytes(StandardCharsets.UTF_8), bytes);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetBytesWithInvalidEncoding() {
        StringUtilities.getBytes("test", "UNSUPPORTED-ENCODING");
    }

    @Test
    public void testCreateUtf8StringDeprecated() {
        byte[] data = "sample".getBytes(StandardCharsets.UTF_8);
        String result = StringUtilities.createUtf8String(data);
        assertEquals("sample", result);
    }

    @Test
    public void testCreateUTF8String() {
        byte[] data = "sample".getBytes(StandardCharsets.UTF_8);
        String result = StringUtilities.createUTF8String(data);
        assertEquals("sample", result);
    }

    @Test
    public void testGetUTF8Bytes() {
        byte[] bytes = StringUtilities.getUTF8Bytes("test");
        assertArrayEquals("test".getBytes(StandardCharsets.UTF_8), bytes);
    }

    @Test
    public void testCreateStringWithEncoding() {
        byte[] data = "ö".getBytes(StandardCharsets.ISO_8859_1);
        String s = StringUtilities.createString(data, "ISO-8859-1");
        assertEquals("ö", s);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateStringWithInvalidEncoding() {
        StringUtilities.createString("abc".getBytes(), "BAD-ENC");
    }

    /* --------------------------------------------------------------------- */
    /*                        Hash Code Ignore Case Tests                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testHashCodeIgnoreCaseConsistency() {
        String mixed = "AbCdEf";
        int expected = mixed.toLowerCase(Locale.ROOT).hashCode();
        assertEquals(expected, StringUtilities.hashCodeIgnoreCase(mixed));
        // Different case should give same hash
        assertEquals(expected, StringUtilities.hashCodeIgnoreCase(mixed.toUpperCase()));
    }

    @Test
    public void testHashCodeIgnoreCaseNull() {
        assertEquals(0, StringUtilities.hashCodeIgnoreCase(null));
    }

    /* --------------------------------------------------------------------- */
    /*                              Trim Utilities Tests                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testTrim() {
        assertEquals("abc", StringUtilities.trim("  abc  "));
        assertNull(StringUtilities.trim(null));
    }

    @Test
    public void testTrimToEmpty() {
        assertEquals("", StringUtilities.trimToEmpty(null));
        assertEquals("", StringUtilities.trimToEmpty("   "));
        assertEquals("x", StringUtilities.trimToEmpty(" x "));
    }

    @Test
    public void testTrimToNull() {
        assertNull(StringUtilities.trimToNull(null));
        assertNull(StringUtilities.trimToNull("  "));
        assertEquals("y", StringUtilities.trimToNull(" y "));
    }

    @Test
    public void testTrimEmptyToDefault() {
        assertEquals("def", StringUtilities.trimEmptyToDefault(null, "def"));
        assertEquals("def", StringUtilities.trimEmptyToDefault("   ", "def"));
        assertEquals("z", StringUtilities.trimEmptyToDefault(" z ", "def"));
    }

    /* --------------------------------------------------------------------- */
    /*                       Quote Removal Tests                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void testRemoveLeadingAndTrailingQuotes() {
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"text\""));
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"text\"\""));
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"\"text\"\"\""));
        assertEquals("text with \"quotes\" inside", StringUtilities.removeLeadingAndTrailingQuotes("\"text with \"quotes\" inside\""));
        assertNull(StringUtilities.removeLeadingAndTrailingQuotes(null));
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes(""));
    }

    /* --------------------------------------------------------------------- */
    /*                      Comma Separated String to Set Tests               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCommaSeparatedStringToSet() {
        Set<String> set = StringUtilities.commaSeparatedStringToSet("a, b, a, ,c");
        assertEquals(new HashSet<>(Arrays.asList("a", "b", "c")), set);
        assertTrue(StringUtilities.commaSeparatedStringToSet(null).isEmpty());
        assertTrue(StringUtilities.commaSeparatedStringToSet("   ").isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /*                     Additional Edge Cases (Coverage)                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testRegionMatchesEdgeCases() {
        // Directly test the private static method via reflection is not allowed.
        // Instead, verify that equalsIgnoreCase works with regionMatches internally.
        assertTrue(StringUtilities.equalsIgnoreCase("abc", "ABC"));
        // Ensure false when region length exceeds string length
        assertFalse(StringUtilities.equalsIgnoreCase("ab", "abc"));
    }

    @Test
    public void testWildcardEscaping() {
        String wc = "file?.(txt|log)";
        String regex = StringUtilities.wildcardToRegexString(wc);
        Pattern p = Pattern.compile(regex);
        assertTrue(p.matcher("file1.txt").matches());
        assertTrue(p.matcher("file2.log").matches());
        assertFalse(p.matcher("file12.txt").matches());
    }
}
