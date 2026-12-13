package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class StringConversions_toLong_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The conversion logic does not depend on a Converter instance.
        // Using null keeps the test simple and avoids instantiating the abstract
        // ConverterOptions class.
        converter = null;
    }

    private static Stream<Arguments> validNumericStringProvider() {
        return Stream.of(Arguments.of("12345", 12_345L), Arguments.of("-9876543210", -9_876_543_210L), Arguments.of("0", 0L));
    }

    @Test
    @DisplayName("Empty string should be converted to 0L")
    void emptyStringReturnsZero() {
        Long result = StringConversions.toLong("", converter);
        assertEquals(0L, result);
    }

    @Test
    @DisplayName("Valid numeric string should be parsed to its Long value")
    void validLongStringParsed() {
        Long result = StringConversions.toLong("1234567890", converter);
        assertEquals(1_234_567_890L, result);
    }

    @Test
    @DisplayName("Decimal string within Long range should be converted via BigDecimal handling")
    void decimalStringConverted() {
        // The private toLong(String, low, high) parses decimal numbers,
        // truncating the fractional part.  "42.99" should become 42L.
        Long result = StringConversions.toLong("42.99", converter);
        assertEquals(42L, result);
    }

    @Test
    @DisplayName("String representing a value outside Long range should throw IllegalArgumentException")
    void outOfRangeStringThrows() {
        // Long.MAX_VALUE + 1
        String outOfRange = "9223372036854775808";
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toLong(outOfRange, converter));
        assertTrue(ex.getMessage().contains("not parseable as a long value"));
    }

    @Test
    @DisplayName("Non‑numeric string that cannot be converted should throw IllegalArgumentException")
    void nonNumericStringThrows() {
        String bad = "not-a-number";
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toLong(bad, converter));
        assertTrue(ex.getMessage().contains("not parseable as a long value"));
    }

    /**
     * Test groups for valid numeric strings – covers positive, negative and zero values.
     * The {@code converter} argument is deliberately passed as {@code null} to verify that
     * the method works without a Converter instance.
     */
    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("validNumericStringProvider")
    @DisplayName("Valid numeric strings are parsed directly")
    void validNumericStringsParsed(String from, Long expected) {
        // Pass null for the converter as the JSON test case specifies.
        Long result = StringConversions.toLong(from, null);
        assertEquals(expected, result);
    }

    /**
     * Empty input test where the {@code converter} argument is {@code null}.
     * Mirrors the JSON case: empty string should be treated as empty and return 0L.
     */
    @Test
    @DisplayName("Empty string with null converter returns 0L")
    void emptyStringWithNullConverterReturnsZero() {
        Long result = StringConversions.toLong("", null);
        assertEquals(0L, result);
    }

    /**
     * Verify that passing a non‑String object results in a {@code ClassCastException}.
     * The method casts the input to {@code String} without any type checking.
     */
    @Test
    @DisplayName("Non‑String input causes ClassCastException")
    void nonStringInputThrowsClassCastException() {
        // Integer, not a String
        Integer nonString = 123;
        assertThrows(ClassCastException.class, () -> StringConversions.toLong(nonString, null));
    }
}
