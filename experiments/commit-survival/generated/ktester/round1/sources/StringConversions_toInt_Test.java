package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class StringConversions_toInt_Test {

    private static Stream<Arguments> provideSuccessfulConversions() {
        return Stream.of(// Empty handling – empty string and null are treated as zero
        Arguments.of("", 0), Arguments.of(null, 0), // blank string is considered empty by StringUtilities
        Arguments.of("   ", 0), // Direct integer parsing
        Arguments.of("12345", 12345), Arguments.of("-2147483648", Integer.MIN_VALUE), Arguments.of("2147483647", Integer.MAX_VALUE), // Fallback to long parsing (leading zeros, explicit plus sign, etc.)
        Arguments.of("00000123", 123), Arguments.of("+42", 42), Arguments.of("0000", 0), Arguments.of("+00042", 42), Arguments.of("-00042", -42));
    }

    private static Stream<Arguments> provideIllegalArgumentConversions() {
        return Stream.of(// Values outside the int range
        Arguments.of("2147483648"), Arguments.of("-2147483649"), Arguments.of("9999999999999999999999"), // Non‑numeric strings
        Arguments.of("abc123"), Arguments.of("12.34"), // Whitespace handling (leading/trailing space)
        Arguments.of(" 123"), Arguments.of("123 "), // Sign‑only strings
        Arguments.of("+"), Arguments.of("-"), // Unsupported numeric notations
        Arguments.of("0xFF"), Arguments.of("1e3"), Arguments.of("42_000"), Arguments.of("0b1010"), // Alphanumeric mixtures
        Arguments.of("42abc"), Arguments.of("+ 42"), // Unicode digits (Arabic‑Indic)
        Arguments.of("\u0661\u0662\u0663"), // Embedded spaces
        Arguments.of("1 23"), // Control characters
        Arguments.of("\n123"), Arguments.of("123\t"), // Literal non‑numeric words
        Arguments.of("null"), Arguments.of("NaN"), Arguments.of("Infinity"), // Leading whitespace before sign
        Arguments.of(" +42"), // Multiple sign characters
        Arguments.of("++42"), Arguments.of("--42"), Arguments.of("-+42"), // Trailing whitespace after plus sign
        Arguments.of("+42 "));
    }

    /**
     * Verify that an empty or blank string is treated as zero.
     */
    @Test
    void toInt_EmptyString_ReturnsZero() {
        assertEquals(0, StringConversions.toInt("", null));
        assertEquals(0, StringConversions.toInt("   ", null));
    }

    /**
     * Verify that a well‑formed integer string is parsed correctly.
     */
    @Test
    void toInt_ValidIntegerString_ReturnsParsedValue() {
        assertEquals(42, StringConversions.toInt("42", null));
        assertEquals(-7, StringConversions.toInt("-7", null));
        assertEquals(Integer.MAX_VALUE, StringConversions.toInt(String.valueOf(Integer.MAX_VALUE), null));
        assertEquals(Integer.MIN_VALUE, StringConversions.toInt(String.valueOf(Integer.MIN_VALUE), null));
    }

    /**
     * Verify that a numeric string that is not an integer (e.g., contains a decimal point)
     * is converted via the fallback long conversion and then truncated to int.
     */
    @Test
    void toInt_NonIntegerNumericString_ConvertsViaLong() {
        // 123.99 should become 123 after truncation
        assertEquals(123, StringConversions.toInt("123.99", null));
        // Negative decimal
        assertEquals(-456, StringConversions.toInt("-456.78", null));
    }

    /**
     * Verify that values outside the int range cause an IllegalArgumentException.
     */
    @Test
    void toInt_ValueOutOfIntRange_ThrowsException() {
        String tooLarge = String.valueOf((long) Integer.MAX_VALUE + 1);
        String tooSmall = String.valueOf((long) Integer.MIN_VALUE - 1);
        IllegalArgumentException ex1 = assertThrows(IllegalArgumentException.class, () -> StringConversions.toInt(tooLarge, null));
        assertTrue(ex1.getMessage().contains("not parseable as an int value"));
        IllegalArgumentException ex2 = assertThrows(IllegalArgumentException.class, () -> StringConversions.toInt(tooSmall, null));
        assertTrue(ex2.getMessage().contains("not parseable as an int value"));
    }

    /**
     * Verify that passing a non‑String object results in a ClassCastException.
     * This mirrors the current implementation which casts directly to String.
     */
    @Test
    void toInt_NonStringInput_ThrowsClassCastException() {
        // The implementation casts directly to String, so any non‑String argument
        // triggers a ClassCastException.
        assertThrows(ClassCastException.class, () -> StringConversions.toInt(123, null));
    }

    @ParameterizedTest(name = "[{index}] from=\"{0}\" → {1}")
    @MethodSource("provideSuccessfulConversions")
    void toInt_SuccessfulConversions(String from, int expected) {
        assertEquals(expected, StringConversions.toInt(from, null));
    }

    @ParameterizedTest(name = "[{index}] from=\"{0}\" throws IllegalArgumentException")
    @MethodSource("provideIllegalArgumentConversions")
    void toInt_IllegalArgumentConversions(String from) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toInt(from, null));
        // Verify that the message mentions the original value – this guards against
        // accidental changes in the exception text while still allowing localisation.
        assertTrue(ex.getMessage().contains(String.valueOf(from)));
    }
}