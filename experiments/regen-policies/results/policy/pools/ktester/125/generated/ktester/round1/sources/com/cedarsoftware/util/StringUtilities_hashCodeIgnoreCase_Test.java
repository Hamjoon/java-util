package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StringUtilities_hashCodeIgnoreCase_Test {

    private static Stream<Arguments> caseInsensitivePairs() {
        return Stream.of(Arguments.of("HelloWorld", "helloworld"), Arguments.of("Java", "java"), Arguments.of("TeStInG", "testing"), // German sharp s is already lower case; still equal
        Arguments.of("ß", "ß"));
    }

    private static Stream<Arguments> sampleStrings() {
        return Stream.of(Arguments.of("abc"), Arguments.of("ABC"), Arguments.of("AbC123!@#"), Arguments.of("   leading and trailing spaces   "), Arguments.of("MiXeD CaSe StRiNg"), Arguments.of(""), Arguments.of(null));
    }

    private static Stream<Arguments> differentStrings() {
        return Stream.of(Arguments.of("apple", "banana"), Arguments.of("Case", "casey"), Arguments.of("12345", "54321"), Arguments.of("foo", "bar"), Arguments.of("Hello", "World"));
    }

    /**
     * Re‑implementation of {@link StringUtilities#hashCodeIgnoreCase(String)} that
     * does not rely on the method under test. Used to verify the algorithm.
     */
    private static int manualHashCodeIgnoreCase(String s) {
        if (s == null) {
            return 0;
        }
        int hash = 0;
        final int len = s.length();
        for (int i = 0; i < len; i++) {
            hash = 31 * hash + Character.toLowerCase(s.charAt(i));
        }
        return hash;
    }

    private static Stream<Arguments> singleCharacterCases() {
        return Stream.of(// 'a' → 97
        Arguments.of("a", 97), // 'A' lower‑cased to 'a'
        Arguments.of("A", 97));
    }

    private static Stream<Arguments> mixedCaseStrings() {
        return Stream.of(// Computed with the same algorithm as the method under test
        Arguments.of("AbC", 96_354));
    }

    private static Stream<Arguments> unicodeCases() {
        return Stream.of(// 'Ä' (U+00C4) lower‑cased to 'ä' (U+00E4) → code point 228
        Arguments.of("Ä", 228), // Mathematical Fraktur Capital U (U+1D518) – represented by a surrogate pair.
        // Neither surrogate changes with toLowerCase, the hash is pre‑computed.
        Arguments.of("𝔘", 1_772_419));
    }

    private static Stream<Arguments> whitespaceAndSymbolCases() {
        return Stream.of(Arguments.of(" a ", 33_791), Arguments.of("aa", 3_104), Arguments.of("123", 48_690));
    }

    private static Stream<Arguments> caseInsensitiveWholeStringPairs() {
        return Stream.of(Arguments.of("TestString", "tESTsTRING", 1_383_880_467));
    }

    /**
     * Null input must yield 0.
     */
    @Test
    void hashCodeIgnoreCase_null_returnsZero() {
        assertEquals(0, StringUtilities.hashCodeIgnoreCase(null));
    }

    /**
     * Empty string must behave like the standard {@code String.hashCode()} (which is 0).
     */
    @Test
    void hashCodeIgnoreCase_emptyString_returnsZero() {
        assertEquals(0, StringUtilities.hashCodeIgnoreCase(""));
    }

    /**
     * Two strings that differ only in case must produce identical hashes.
     */
    @ParameterizedTest
    @MethodSource("caseInsensitivePairs")
    void hashCodeIgnoreCase_caseInsensitivePairs(String original, String differentCase) {
        int hashOriginal = StringUtilities.hashCodeIgnoreCase(original);
        int hashDifferentCase = StringUtilities.hashCodeIgnoreCase(differentCase);
        assertEquals(hashOriginal, hashDifferentCase, () -> "Hashes should be equal for case‑insensitive pair: [" + original + "] vs [" + differentCase + "]");
    }

    /**
     * Verify that the implementation matches the expected algorithm.
     */
    @ParameterizedTest
    @MethodSource("sampleStrings")
    void hashCodeIgnoreCase_computedMatchesExpected(String s) {
        int expected = manualHashCodeIgnoreCase(s);
        int actual = StringUtilities.hashCodeIgnoreCase(s);
        assertEquals(expected, actual, () -> "Computed hash does not match expected for string: " + s);
    }

    /**
     * Two different strings (ignoring case) should normally produce different hashes.
     */
    @ParameterizedTest
    @MethodSource("differentStrings")
    void hashCodeIgnoreCase_differentStrings_mostlyDifferentHashes(String a, String b) {
        // It's theoretically possible for a hash collision, but extremely unlikely for the small set used.
        int hashA = StringUtilities.hashCodeIgnoreCase(a);
        int hashB = StringUtilities.hashCodeIgnoreCase(b);
        assertNotEquals(hashA, hashB, () -> "Unexpected hash collision for distinct strings: [" + a + "] and [" + b + "]");
    }

    @ParameterizedTest(name = "[{index}] ''{0}'' → {1}")
    @MethodSource("singleCharacterCases")
    void hashCodeIgnoreCase_singleCharacter_expected(String input, int expected) {
        assertEquals(expected, StringUtilities.hashCodeIgnoreCase(input), () -> "Unexpected hash for single‑character input: '" + input + "'");
    }

    @ParameterizedTest(name = "[{index}] ''{0}'' → {1}")
    @MethodSource("mixedCaseStrings")
    void hashCodeIgnoreCase_mixedCaseMultiCharacter_expected(String input, int expected) {
        assertEquals(expected, StringUtilities.hashCodeIgnoreCase(input), () -> "Unexpected hash for mixed‑case string: '" + input + "'");
    }

    @ParameterizedTest(name = "[{index}] ''{0}'' → {1}")
    @MethodSource("unicodeCases")
    void hashCodeIgnoreCase_unicodeNonAscii_expected(String input, int expected) {
        assertEquals(expected, StringUtilities.hashCodeIgnoreCase(input), () -> "Unexpected hash for Unicode input: '" + input + "'");
    }

    @ParameterizedTest(name = "[{index}] ''{0}'' → {1}")
    @MethodSource("whitespaceAndSymbolCases")
    void hashCodeIgnoreCase_whitespaceAndSymbols_expected(String input, int expected) {
        assertEquals(expected, StringUtilities.hashCodeIgnoreCase(input), () -> "Unexpected hash for whitespace/symbol string: '" + input + "'");
    }

    @ParameterizedTest(name = "[{index}] ''{0}'' ↔ ''{1}'' → {2}")
    @MethodSource("caseInsensitiveWholeStringPairs")
    void hashCodeIgnoreCase_caseInsensitiveWholeString_expected(String a, String b, int expected) {
        int hashA = StringUtilities.hashCodeIgnoreCase(a);
        int hashB = StringUtilities.hashCodeIgnoreCase(b);
        assertEquals(expected, hashA, () -> "Unexpected hash for string: '" + a + "'");
        assertEquals(expected, hashB, () -> "Unexpected hash for string: '" + b + "'");
        assertEquals(hashA, hashB, () -> "Hashes differ for case‑insensitive pair: '" + a + "' vs '" + b + "'");
    }
}
