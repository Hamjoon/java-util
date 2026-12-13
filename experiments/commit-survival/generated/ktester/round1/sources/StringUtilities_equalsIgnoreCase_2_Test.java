package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class StringUtilities_equalsIgnoreCase_2_Test {

    private static Stream<Arguments> nullHandlingProvider() {
        return Stream.of(arguments(null, null, true, "Both arguments are null – method should treat two null references as equal."), arguments(null, "any", false, "First argument is null while second is non‑null – should return false."), arguments("any", null, false, "Second argument is null while first is non‑null – should return false."));
    }

    private static Stream<Arguments> exactMatchProvider() {
        return Stream.of(arguments("HelloWorld", "HelloWorld", true, "Identical strings with same case – should be equal."));
    }

    private static Stream<Arguments> caseInsensitiveProvider() {
        return Stream.of(arguments("HelloWorld", "helloworld", true, "Same letters but different case – method must ignore case."), arguments("JAVA", "java", true, "All‑uppercase vs all‑lowercase – should be considered equal."), arguments("MiXeD CaSe", "mIxEd cAsE", true, "Mixed case strings – case is ignored for each character."));
    }

    private static Stream<Arguments> lengthMismatchProvider() {
        return Stream.of(arguments("short", "longer", false, "Different lengths – method should return false without further character comparison."), arguments("", "nonEmpty", false, "One empty string and one non‑empty – lengths differ, result false."));
    }

    private static Stream<Arguments> emptyStringsProvider() {
        return Stream.of(arguments("", "", true, "Both strings are empty – should be equal."));
    }

    private static Stream<Arguments> unicodeSpecialProvider() {
        return Stream.of(arguments("café", "CAFÉ", true, "Unicode characters with accents – case‑insensitive comparison must handle them correctly."), arguments("ß", "SS", false, "German sharp‑s vs. 'SS' – Java's toLowerCase does not map 'SS' to 'ß', so strings are not equal."), arguments("İstanbul", "i̇stanbul", true, "Turkish dotted capital I – case conversion should treat them as equal."));
    }

    private static Stream<Arguments> whitespaceProvider() {
        return Stream.of(arguments("  spaced  ", "  SPACED  ", true, "Strings contain leading/trailing spaces but are otherwise same – method does not trim, only ignores case."), arguments("space\t", "SPACE", false, "One string ends with a tab character; lengths differ, so result is false."));
    }

    private static Stream<Arguments> referenceEqualityProvider() {
        String same = "sameInstance";
        return Stream.of(arguments(same, same, true, "Both parameters refer to the exact same String object – method should return true without inspecting characters."));
    }

    private static Stream<Arguments> supplementaryUnicodeProvider() {
        return Stream.of(arguments("𝔘𝔫𝔦𝔱", "𝔲𝔫𝔦𝔱", true, "Mathematical Fraktur letters – lower‑case forms differ only by case; surrogate pairs must be handled correctly."), arguments("𝔘𝔫𝔦𝔱", "𝔲𝔫𝔦𝔱𝔱", false, "Same leading surrogate‑pair characters but different length – method should detect length mismatch early."));
    }

    private static Stream<Arguments> combiningDiacriticsProvider() {
        // "é" = 'e' + COMBINING ACUTE ACCENT (U+0301)
        return Stream.of(arguments("e\u0301", "É", false, "String 1 uses 'e' + COMBINING ACUTE ACCENT, String 2 uses pre‑composed 'É'. equalsIgnoreCase does not perform Unicode normalization, so they are considered different."));
    }

    private static Stream<Arguments> greekSigmaProvider() {
        return Stream.of(arguments("Σ", "σ", true, "Capital sigma lower‑cases to normal sigma; method should treat them as equal."), arguments("Σ", "ς", false, "Final sigma (U+03C2) is not the lower‑case of capital sigma; method should return false."));
    }

    private static Stream<Arguments> controlCharactersProvider() {
        return Stream.of(arguments("\u0000ABC", "\u0000abc", true, "Strings start with a null character (U+0000) followed by letters differing only by case – method must compare the null character as equal and ignore case for the letters."), arguments("\u0001XYZ", "\u0002xyz", false, "First characters are different control codes (U+0001 vs U+0002); even though the letters match case‑insensitively, result is false."));
    }

    private static Stream<Arguments> nonAlphabeticProvider() {
        return Stream.of(arguments("123!@#", "123!@#", true, "Strings contain only digits and punctuation which have no case – method should return true."), arguments("123!@#", "123!@$", false, "Only the last punctuation differs; method should detect the mismatch."));
    }

    private static Stream<Arguments> veryLongStringsProvider() {
        // Build strings of length > 10,000
        StringBuilder sbA = new StringBuilder();
        StringBuilder sba = new StringBuilder();
        for (int i = 0; i < 12_000; i++) {
            sbA.append('A');
            sba.append('a');
        }
        String longUpper = sbA.toString();
        String longLower = sba.toString();
        return Stream.of(arguments(longUpper, longLower, true, "Two extremely long strings (each > 10,000 characters) consisting of repeated 'A' and 'a' respectively. They are case‑insensitively equal; this test ensures the algorithm handles large inputs without overflow or performance degradation."));
    }

    @Test
    void givenBothStringsAreNull_thenResultIsTrue() {
        // given
        String s1 = null;
        String s2 = null;
        // when
        boolean result = StringUtilities.equalsIgnoreCase(s1, s2);
        // then
        assertTrue(result, "Both null strings should be considered equal (ignore case).");
    }

    @Test
    void givenFirstStringIsNullAndSecondIsNot_thenResultIsFalse() {
        // given
        String s1 = null;
        String s2 = "abc";
        // when
        boolean result = StringUtilities.equalsIgnoreCase(s1, s2);
        // then
        assertFalse(result, "Null and non‑null strings should not be equal.");
    }

    @Test
    void givenSecondStringIsNullAndFirstIsNot_thenResultIsFalse() {
        // given
        String s1 = "abc";
        String s2 = null;
        // when
        boolean result = StringUtilities.equalsIgnoreCase(s1, s2);
        // then
        assertFalse(result, "Non‑null and null strings should not be equal.");
    }

    @Test
    void givenBothStringsAreEmpty_thenResultIsTrue() {
        // given
        String s1 = "";
        String s2 = "";
        // when
        boolean result = StringUtilities.equalsIgnoreCase(s1, s2);
        // then
        assertTrue(result, "Two empty strings should be equal.");
    }

    @Test
    void givenStringsDifferOnlyInCase_thenResultIsTrue() {
        // given
        String s1 = "HelloWorld";
        String s2 = "helloworld";
        // when
        boolean result = StringUtilities.equalsIgnoreCase(s1, s2);
        // then
        assertTrue(result, "Strings that differ only by case should be equal (ignore case).");
    }

    @Test
    void givenStringsDifferInContent_thenResultIsFalse() {
        // given
        String s1 = "HelloWorld";
        String s2 = "HelloWorld!";
        // when
        boolean result = StringUtilities.equalsIgnoreCase(s1, s2);
        // then
        assertFalse(result, "Strings with different content should not be equal.");
    }

    @Test
    void givenStringsContainMixedCaseAndUnicode_thenResultIsTrue() {
        // given
        String s1 = "Café";
        String s2 = "café";
        // when
        boolean result = StringUtilities.equalsIgnoreCase(s1, s2);
        // then
        assertTrue(result, "Unicode characters should be compared case‑insensitively.");
    }

    @Test
    void givenStringsContainTrailingSpaces_thenResultIsFalse() {
        // given
        String s1 = "test ";
        String s2 = "test";
        // when
        boolean result = StringUtilities.equalsIgnoreCase(s1, s2);
        // then
        assertFalse(result, "Trailing spaces affect equality when not trimmed.");
    }

    @Test
    void givenStringsContainLeadingSpaces_thenResultIsFalse() {
        // given
        String s1 = " test";
        String s2 = "test";
        // when
        boolean result = StringUtilities.equalsIgnoreCase(s1, s2);
        // then
        assertFalse(result, "Leading spaces affect equality when not trimmed.");
    }

    @Test
    void givenStringsContainDifferentLengthsButSamePrefix_thenResultIsFalse() {
        // given
        String s1 = "abcde";
        String s2 = "abc";
        // when
        boolean result = StringUtilities.equalsIgnoreCase(s1, s2);
        // then
        assertFalse(result, "Different lengths should result in inequality even if one is a prefix of the other.");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("nullHandlingProvider")
    void testNullHandling(String s1, String s2, boolean expected, String description) {
        boolean result = StringUtilities.equalsIgnoreCase(s1, s2);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("exactMatchProvider")
    void testExactMatch(String s1, String s2, boolean expected, String description) {
        boolean result = StringUtilities.equalsIgnoreCase(s1, s2);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("caseInsensitiveProvider")
    void testCaseInsensitiveMatch(String s1, String s2, boolean expected, String description) {
        boolean result = StringUtilities.equalsIgnoreCase(s1, s2);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("lengthMismatchProvider")
    void testLengthMismatch(String s1, String s2, boolean expected, String description) {
        boolean result = StringUtilities.equalsIgnoreCase(s1, s2);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("emptyStringsProvider")
    void testEmptyStrings(String s1, String s2, boolean expected, String description) {
        boolean result = StringUtilities.equalsIgnoreCase(s1, s2);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("unicodeSpecialProvider")
    void testUnicodeAndSpecialCharacters(String s1, String s2, boolean expected, String description) {
        boolean result = StringUtilities.equalsIgnoreCase(s1, s2);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("whitespaceProvider")
    void testWhitespaceNoTrim(String s1, String s2, boolean expected, String description) {
        boolean result = StringUtilities.equalsIgnoreCase(s1, s2);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("referenceEqualityProvider")
    void testReferenceEquality(String s1, String s2, boolean expected, String description) {
        // The same literal may be interned – we explicitly use the same reference.
        boolean result = StringUtilities.equalsIgnoreCase(s1, s2);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("supplementaryUnicodeProvider")
    void testSupplementaryUnicode(String s1, String s2, boolean expected, String description) {
        boolean result = StringUtilities.equalsIgnoreCase(s1, s2);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("combiningDiacriticsProvider")
    void testCombiningDiacritics(String s1, String s2, boolean expected, String description) {
        boolean result = StringUtilities.equalsIgnoreCase(s1, s2);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("greekSigmaProvider")
    void testGreekSigma(String s1, String s2, boolean expected, String description) {
        boolean result = StringUtilities.equalsIgnoreCase(s1, s2);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("controlCharactersProvider")
    void testControlCharactersAndNullByte(String s1, String s2, boolean expected, String description) {
        boolean result = StringUtilities.equalsIgnoreCase(s1, s2);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("nonAlphabeticProvider")
    void testNonAlphabeticCharacters(String s1, String s2, boolean expected, String description) {
        boolean result = StringUtilities.equalsIgnoreCase(s1, s2);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("veryLongStringsProvider")
    void testVeryLongStrings(String s1, String s2, boolean expected, String description) {
        boolean result = StringUtilities.equalsIgnoreCase(s1, s2);
        assertEquals(expected, result, description);
    }
}
