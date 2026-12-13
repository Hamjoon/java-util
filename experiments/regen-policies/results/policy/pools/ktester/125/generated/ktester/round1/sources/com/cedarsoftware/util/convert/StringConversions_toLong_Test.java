package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringConversions_toLong_Test {

    @Mock
    private Converter // not used by the method but required by the signature
    converter;

    static Stream<Arguments> validNumberProvider() {
        return Stream.of(// plain positive
        Arguments.of("12345", 12345L), // plain negative
        Arguments.of("-987", -987L), // leading plus sign
        Arguments.of("+42", 42L), // zero
        Arguments.of("0", 0L), // max long
        Arguments.of("9223372036854775807", Long.MAX_VALUE), // min long
        Arguments.of("-9223372036854775808", Long.MIN_VALUE), // decimal – fraction truncated
        Arguments.of("98765.4321", 98765L));
    }

    static Stream<String> emptyOrNullProvider() {
        return Stream.of(// empty string
        "", // null reference
        null);
    }

    static Stream<Arguments> illegalArgumentProvider() {
        return Stream.of(// non‑numeric strings
        Arguments.of("abcXYZ"), // whitespace‑padded numeric string
        Arguments.of("  77  "), // decimal string – according to current implementation it is handled,
        // but we keep this test to document the expected behaviour if the fallback changes.
        // Arguments.of("12.34"),
        // scientific notation
        Arguments.of("1e6"), // hexadecimal notation
        Arguments.of("0x1A"), // strings consisting only of sign characters
        Arguments.of("+"), Arguments.of("-"), // whitespace only (not considered empty by StringUtilities)
        Arguments.of("   "), // numbers outside the long range
        Arguments.of("9223372036854775808"), Arguments.of("-9223372036854775809"));
    }

    @Test
    void emptyStringReturnsZero() {
        // given
        String input = "";
        // when
        Long result = StringConversions.toLong(input, converter);
        // then
        assertEquals(0L, result);
    }

    @Test
    void validLongStringIsParsed() {
        // given
        String input = "123456789";
        // when
        Long result = StringConversions.toLong(input, converter);
        // then
        assertEquals(123456789L, result);
    }

    @Test
    void decimalStringFallsBackToBigDecimalParsing() {
        // given
        // not a plain long, will trigger the fallback
        String input = "98765.4321";
        // when
        Long result = StringConversions.toLong(input, converter);
        // then
        // The fallback uses BigDecimal and then casts to long (truncates the fraction)
        assertEquals(98765L, result);
    }

    @Test
    void valueOutsideLongRangeThrowsException() {
        // given
        // Long.MAX_VALUE = 9223372036854775807, so this is one greater
        String input = "9223372036854775808";
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toLong(input, converter));
        assertTrue(ex.getMessage().contains("not parseable as a long value"));
    }

    /**
     * Valid numeric strings that should be parsed successfully.
     * Includes positive, negative, leading plus sign and a decimal string that is
     * truncated by the fallback logic.
     */
    @ParameterizedTest(name = "[{index}] toLong(\"{0}\") => {1}")
    @MethodSource("validNumberProvider")
    void testValidNumberStrings(String input, Long expected) {
        Long result = StringConversions.toLong(input, converter);
        assertEquals(expected, result);
    }

    /**
     * Empty or {@code null} inputs are treated as empty by {@link StringUtilities}
     * and should result in {@code 0L}.
     */
    @ParameterizedTest(name = "[{index}] toLong({0}) => 0")
    @MethodSource("emptyOrNullProvider")
    void testEmptyOrNullInputs(String input) {
        Long result = StringConversions.toLong(input, converter);
        assertEquals(0L, result);
    }

    /**
     * Inputs that are syntactically invalid as a long and must cause
     * {@link IllegalArgumentException}.
     */
    @ParameterizedTest(name = "[{index}] toLong(\"{0}\") throws IllegalArgumentException")
    @MethodSource("illegalArgumentProvider")
    void testIllegalArgumentInputs(String input) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toLong(input, converter));
        // Verify that the exception message mentions parsing failure (implementation detail)
        assertTrue(ex.getMessage().contains("not parseable as a long value"));
    }

    /**
     * Passing an object that is not a {@link String} should result in a
     * {@link ClassCastException} because the method casts the argument directly.
     */
    @Test
    void testNonStringObjectThrowsClassCastException() {
        StringBuilder sb = new StringBuilder("123");
        assertThrows(ClassCastException.class, () -> StringConversions.toLong(sb, converter));
    }
}
