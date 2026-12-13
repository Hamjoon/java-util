package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class StringUtilities_length_2_Test {

    private static Stream<Arguments> typicalStringsProvider() {
        return Stream.of(arguments("abc", 3), arguments("Hello, World!", 13));
    }

    private static Stream<Arguments> unicodeStringsProvider() {
        return Stream.of(// Latin‑1 accented character – still a single char unit
        arguments("café", 4), // Emoji – surrogate pair
        arguments("😀", 2), // Gothic letters – each is a surrogate pair (7 letters → 14 code units)
        arguments("𝔘𝔫𝔦𝔠𝔬𝔡𝔢", 14));
    }

    @Test
    @DisplayName("length(null) should return 0")
    void testLengthWithNull() {
        // given
        String input = null;
        // when
        int result = StringUtilities.length(input);
        // then
        assertEquals(0, result, "Expected length of null to be 0");
    }

    @Test
    @DisplayName("length(\"\") should return 0")
    void testLengthWithEmptyString() {
        // given
        String input = "";
        // when
        int result = StringUtilities.length(input);
        // then
        assertEquals(0, result, "Expected length of empty string to be 0");
    }

    @Test
    @DisplayName("length(\"Hello World\") should return correct length")
    void testLengthWithRegularString() {
        // given
        String input = "Hello World";
        // when
        int result = StringUtilities.length(input);
        // then
        assertEquals(11, result, "Expected length of \"Hello World\" to be 11");
    }

    @Test
    @DisplayName("length with Unicode characters should count UTF‑16 code units")
    void testLengthWithUnicodeString() {
        // given
        // The string contains a surrogate pair (𝄞, U+1D11E) which occupies two UTF‑16 code units
        // length should be 4: 'A' (1) + surrogate pair (2) + 'B' (1)
        String input = "A𝄞B";
        // when
        int result = StringUtilities.length(input);
        // then
        assertEquals(4, result, "Expected length to reflect UTF‑16 code unit count, not code points");
    }

    @Test
    @DisplayName("length(null) should return 0")
    void testLength_NullInput() {
        // given
        String input = null;
        // when
        int result = StringUtilities.length(input);
        // then
        assertEquals(0, result, "Expected length of null to be 0");
    }

    @Test
    @DisplayName("length(\"\") should return 0")
    void testLength_EmptyString() {
        // given
        String input = "";
        // when
        int result = StringUtilities.length(input);
        // then
        assertEquals(0, result, "Expected length of empty string to be 0");
    }

    @Test
    @DisplayName("length(\"   \") should count whitespace characters")
    void testLength_WhitespaceOnly() {
        String input = "   ";
        int result = StringUtilities.length(input);
        assertEquals(3, result, "Whitespace characters must be counted");
    }

    @Test
    @DisplayName("length(string containing null character) should be 1")
    void testLength_StringWithNullChar() {
        // literal null character
        String input = "\u0000";
        int result = StringUtilities.length(input);
        assertEquals(1, result, "Null character counts as a single char");
    }

    @Test
    @DisplayName("length(combining diacritical marks) should count each code unit")
    void testLength_CombiningDiacriticalMarks() {
        // 'e' + COMBINING ACUTE ACCENT (U+0301)
        String input = "e\u0301";
        int result = StringUtilities.length(input);
        assertEquals(2, result, "Combining mark is a separate char unit");
    }

    @Test
    @DisplayName("length(mixed BMP and supplementary characters) should count surrogate pairs correctly")
    void testLength_MixedBmpAndSupplementary() {
        // 'a' (1) + surrogate pair (2) + 'b' (1) = 4
        String input = "a😀b";
        int result = StringUtilities.length(input);
        assertEquals(4, result, "Mixed characters length should be 4");
    }

    @Test
    @DisplayName("length(line‑feed and carriage‑return) should be 2")
    void testLength_LineFeedCarriageReturn() {
        String input = "\n\r";
        int result = StringUtilities.length(input);
        assertEquals(2, result, "Control characters count like any other char");
    }

    @Test
    @DisplayName("length(tab and space) should be 2")
    void testLength_TabAndSpace() {
        String input = "\t ";
        int result = StringUtilities.length(input);
        assertEquals(2, result, "Tab and space each count as one char");
    }

    @Test
    @DisplayName("length(supplementary plane character – musical symbol G clef) should be 2")
    void testLength_SupplementaryPlaneCharacter() {
        // U+1D11E, surrogate pair
        String input = "𝄞";
        int result = StringUtilities.length(input);
        assertEquals(2, result, "Supplementary character is represented by two UTF‑16 units");
    }

    @Test
    @DisplayName("length(very long string of 255 'a's) should be 255")
    void testLength_VeryLongString() {
        String input = "a".repeat(255);
        int result = StringUtilities.length(input);
        assertEquals(255, result, "Length should correctly handle long inputs");
    }

    /**
     * Typical non‑empty strings.
     */
    @ParameterizedTest(name = "[{index}] \"{0}\" → {1}")
    @MethodSource("typicalStringsProvider")
    @DisplayName("Typical non‑empty strings")
    void testLength_TypicalNonEmpty(String input, int expected) {
        int result = StringUtilities.length(input);
        assertEquals(expected, result, () -> String.format("Expected length of \"%s\" to be %d", input, expected));
    }

    /**
     * Unicode strings with various code‑point characteristics.
     */
    @ParameterizedTest(name = "[{index}] \"{0}\" → {1}")
    @MethodSource("unicodeStringsProvider")
    @DisplayName("Unicode characters")
    void testLength_UnicodeStrings(String input, int expected) {
        int result = StringUtilities.length(input);
        assertEquals(expected, result, () -> String.format("Unicode test failed for \"%s\"", input));
    }
}
