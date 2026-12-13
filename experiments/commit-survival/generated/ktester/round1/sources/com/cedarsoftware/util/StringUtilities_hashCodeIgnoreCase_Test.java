package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringUtilities_hashCodeIgnoreCase_Test {

    static Stream<Arguments> nullInputProvider() {
        return Stream.of(Arguments.of(null, 0, "When the input string is null the method should return 0 according to the early null‑check."));
    }

    static Stream<Arguments> emptyStringProvider() {
        return Stream.of(Arguments.of("", 0, "An empty string should produce a hash of 0 because the loop does not execute."));
    }

    static Stream<Arguments> singleCharacterProvider() {
        return Stream.of(Arguments.of("a", 97, "Single lower‑case letter – hash = 0*31 + 'a' (97)."), Arguments.of("A", 97, "Single upper‑case letter – toLowerCase converts it to 'a' (97), same hash as \"a\"."));
    }

    static Stream<Arguments> mixedCaseEqualityProvider() {
        return Stream.of(Arguments.of("AbC", 96354, "Mixed case string; after lower‑casing each char the hash equals that of \"abc\"."), Arguments.of("abc", 96354, "All lower‑case version of the previous string – verifies case‑insensitivity."));
    }

    static Stream<Arguments> digitsAndSymbolsProvider() {
        return Stream.of(Arguments.of("123!", 1509423, "Digits and punctuation have no case mapping; hash is computed directly from their code points."));
    }

    static Stream<Arguments> unicodeBmpProvider() {
        return Stream.of(Arguments.of("é", 233, "Latin small letter e with acute (U+00E9) has no lower‑case change; hash equals its code point."), Arguments.of("Éé", 7456, "Capital É (U+00C9) lower‑cases to é (233); hash reflects the two identical lower‑case chars."));
    }

    static Stream<Arguments> supplementaryCharactersProvider() {
        return Stream.of(Arguments.of("😀", 1772899, "String consisting of the surrogate pair for 😀 (U+1F600). Each surrogate is processed separately; they are unchanged by toLowerCase."));
    }

    static Stream<Arguments> longStringOverflowProvider() {
        return Stream.of(Arguments.of("aaaaaaaaaaaaaaaaaaaa", 1542361408, "Twenty lower‑case 'a' characters cause integer overflow; the expected value matches Java's 32‑bit signed arithmetic."));
    }

    static Stream<Arguments> consistencyProvider() {
        return Stream.of(Arguments.of("TeSt", 3556498, "hashCodeIgnoreCase should equal \"test\".hashCode() (standard String hash) because each character is lower‑cased before hashing."), Arguments.of("test", 3556498, "Direct verification that a fully lower‑case string yields the same hash as Java's String.hashCode()."));
    }

    static Stream<Arguments> specialUnicodeProvider() {
        return Stream.of(Arguments.of("İ", 105, "Capital I with dot above (U+0130) lower‑cases to 'i' (105) because Character.toLowerCase returns a single char; hash reflects the lower‑cased value."));
    }

    @Test
    @DisplayName("hashCodeIgnoreCase returns 0 for null input")
    void hashCodeIgnoreCase_NullInput_ReturnsZero() {
        int actual = StringUtilities.hashCodeIgnoreCase(null);
        assertEquals(0, actual, "Expected hash code of null to be 0");
    }

    @Test
    @DisplayName("hashCodeIgnoreCase returns 0 for empty string")
    void hashCodeIgnoreCase_EmptyString_ReturnsZero() {
        int actual = StringUtilities.hashCodeIgnoreCase("");
        assertEquals(0, actual, "Expected hash code of empty string to be 0");
    }

    @Test
    @DisplayName("hashCodeIgnoreCase is case‑insensitive")
    void hashCodeIgnoreCase_CaseInsensitive_Matches() {
        String lower = "abcDefG";
        String upper = "ABCdefg";
        int hashLower = StringUtilities.hashCodeIgnoreCase(lower);
        int hashUpper = StringUtilities.hashCodeIgnoreCase(upper);
        assertEquals(hashLower, hashUpper, "Hash codes should be identical irrespective of case");
    }

    @Test
    @DisplayName("hashCodeIgnoreCase produces expected value for a known string")
    void hashCodeIgnoreCase_KnownString_ProducesExpectedHash() {
        // "abc" → 97, 98, 99 (already lower case)
        // hash calculation:
        // h0 = 0
        // h1 = 31*0 + 'a' = 97
        // h2 = 31*97 + 'b' = 3105
        // h3 = 31*3105 + 'c' = 96354
        int expected = 96_354;
        int actual = StringUtilities.hashCodeIgnoreCase("abc");
        assertEquals(expected, actual, "Hash code for \"abc\" does not match expected value");
    }

    @Test
    @DisplayName("hashCodeIgnoreCase handles Unicode characters correctly")
    void hashCodeIgnoreCase_UnicodeCharacter_CorrectHash() {
        // Capital A with diaeresis (U+00C4) lower‑cased is U+00E4 (228)
        // "Ä"
        String input = "\u00C4";
        // because hash = 0*31 + 228
        int expected = 228;
        int actual = StringUtilities.hashCodeIgnoreCase(input);
        assertEquals(expected, actual, "Hash code for Unicode character \"Ä\" should equal hash of its lower‑case form");
    }

    @Test
    @DisplayName("Different strings produce different hash codes")
    void hashCodeIgnoreCase_DifferentStrings_DifferentHashes() {
        int hash1 = StringUtilities.hashCodeIgnoreCase("testOne");
        int hash2 = StringUtilities.hashCodeIgnoreCase("testTwo");
        assertNotEquals(hash1, hash2, "Distinct strings should not yield the same hash code");
    }

    /**
     * Null input should yield 0.
     */
    @ParameterizedTest(name = "{index} {2}")
    @MethodSource("nullInputProvider")
    @DisplayName("Null Input")
    void hashCodeIgnoreCase_NullInput(String input, int expected, String description) {
        int actual = StringUtilities.hashCodeIgnoreCase(input);
        assertEquals(expected, actual, description);
    }

    /**
     * Empty string should also yield 0.
     */
    @ParameterizedTest(name = "{index} {2}")
    @MethodSource("emptyStringProvider")
    @DisplayName("Empty String")
    void hashCodeIgnoreCase_EmptyString(String input, int expected, String description) {
        int actual = StringUtilities.hashCodeIgnoreCase(input);
        assertEquals(expected, actual, description);
    }

    /**
     * Single‑character inputs – case‑insensitive handling.
     */
    @ParameterizedTest(name = "{index} {2}")
    @MethodSource("singleCharacterProvider")
    @DisplayName("Single Character")
    void hashCodeIgnoreCase_SingleCharacter(String input, int expected, String description) {
        int actual = StringUtilities.hashCodeIgnoreCase(input);
        assertEquals(expected, actual, description);
    }

    /**
     * Mixed‑case strings should hash the same as their lower‑case equivalents.
     */
    @ParameterizedTest(name = "{index} {2}")
    @MethodSource("mixedCaseEqualityProvider")
    @DisplayName("Mixed Case Equality")
    void hashCodeIgnoreCase_MixedCaseEquality(String input, int expected, String description) {
        int actual = StringUtilities.hashCodeIgnoreCase(input);
        assertEquals(expected, actual, description);
    }

    /**
     * Digits and symbols – no case mapping, direct code‑point hashing.
     */
    @ParameterizedTest(name = "{index} {2}")
    @MethodSource("digitsAndSymbolsProvider")
    @DisplayName("Digits and Symbols")
    void hashCodeIgnoreCase_DigitsAndSymbols(String input, int expected, String description) {
        int actual = StringUtilities.hashCodeIgnoreCase(input);
        assertEquals(expected, actual, description);
    }

    /**
     * Unicode BMP characters with and without case mapping.
     */
    @ParameterizedTest(name = "{index} {2}")
    @MethodSource("unicodeBmpProvider")
    @DisplayName("Unicode BMP Case Mapping")
    void hashCodeIgnoreCase_UnicodeBmp(String input, int expected, String description) {
        int actual = StringUtilities.hashCodeIgnoreCase(input);
        assertEquals(expected, actual, description);
    }

    /**
     * Supplementary (outside BMP) characters are processed as surrogate pairs.
     */
    @ParameterizedTest(name = "{index} {2}")
    @MethodSource("supplementaryCharactersProvider")
    @DisplayName("Supplementary Characters")
    void hashCodeIgnoreCase_Supplementary(String input, int expected, String description) {
        int actual = StringUtilities.hashCodeIgnoreCase(input);
        assertEquals(expected, actual, description);
    }

    /**
     * Long strings that cause integer overflow – verify Java's 32‑bit arithmetic.
     */
    @ParameterizedTest(name = "{index} {2}")
    @MethodSource("longStringOverflowProvider")
    @DisplayName("Long String Overflow")
    void hashCodeIgnoreCase_LongStringOverflow(String input, int expected, String description) {
        int actual = StringUtilities.hashCodeIgnoreCase(input);
        assertEquals(expected, actual, description);
    }

    /**
     * Consistency with the standard {@code String.hashCode()} after lower‑casing.
     */
    @ParameterizedTest(name = "{index} {2}")
    @MethodSource("consistencyProvider")
    @DisplayName("Consistency with String.hashCode")
    void hashCodeIgnoreCase_Consistency(String input, int expected, String description) {
        int actual = StringUtilities.hashCodeIgnoreCase(input);
        assertEquals(expected, actual, description);
    }

    /**
     * Special Unicode case mapping (Turkish dotted capital I).
     */
    @ParameterizedTest(name = "{index} {2}")
    @MethodSource("specialUnicodeProvider")
    @DisplayName("Special Unicode Mapping")
    void hashCodeIgnoreCase_SpecialUnicode(String input, int expected, String description) {
        int actual = StringUtilities.hashCodeIgnoreCase(input);
        assertEquals(expected, actual, description);
    }
}
