package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class StringConversions_toShort_Test {

    /**
     * Mocked Converter – the method under test does not use it, but it must be supplied.
     */
    @Mock
    private Converter converter;

    /**
     * Supplies the successful conversion scenarios.
     *
     * <ul>
     *   <li>Empty string → 0</li>
     *   <li>Valid short literals (including sign and decimal representation)</li>
     *   <li>Boundary values {@code Short.MIN_VALUE} and {@code Short.MAX_VALUE}</li>
     *   <li>Null input (treated as empty) → 0</li>
     *   <li>Non‑null {@link Converter} instance (should have no effect)</li>
     * </ul>
     */
    Stream<Arguments> successfulCases() {
        return Stream.of(// Empty string → zero
        arguments("", Short.valueOf((short) 0), null), // Normal short literals
        arguments("123", Short.valueOf((short) 123), null), // Boundary values
        arguments("-32768", Short.valueOf(Short.MIN_VALUE), null), arguments("32767", Short.valueOf(Short.MAX_VALUE), null), // Decimal representation that can be parsed as a long and then cast
        arguments("123.0", Short.valueOf((short) 123), null), // Explicit plus sign – accepted by Short.valueOf
        arguments("+123", Short.valueOf((short) 123), null), // Null input – treated as empty by StringUtilities.isEmpty
        arguments(null, Short.valueOf((short) 0), null), // Valid short with a non‑null Converter (the converter is unused)
        arguments("456", Short.valueOf((short) 456), converter));
    }

    /**
     * Supplies the scenarios that are expected to raise either
     * {@link IllegalArgumentException} or {@link ClassCastException}.
     *
     * <p>All cases correspond to the JSON test specification.</p>
     */
    Stream<Arguments> exceptionCases() {
        return Stream.of(// Out‑of‑range numeric strings
        arguments("40000", IllegalArgumentException.class, null), arguments("-40000", IllegalArgumentException.class, null), // Non‑numeric strings
        arguments("abc", IllegalArgumentException.class, null), // Hexadecimal notation – not supported
        arguments("0x7F", IllegalArgumentException.class, null), // Fractional numbers that cannot be represented as a short
        arguments("123.45", IllegalArgumentException.class, null), // Strings with surrounding whitespace – Short.valueOf does not trim
        arguments(" 123", IllegalArgumentException.class, null), arguments("123 ", IllegalArgumentException.class, null), // Scientific notation – not accepted
        arguments("1e2", IllegalArgumentException.class, null), // Number exceeding Long.MAX_VALUE – toLong cannot parse
        arguments("9223372036854775808", IllegalArgumentException.class, null), // Non‑String objects cause a ClassCastException when cast to String
        arguments(Integer.valueOf(123), ClassCastException.class, null), arguments(Boolean.TRUE, ClassCastException.class, null));
    }

    @Test
    void toShort_WithNullString_ReturnsZero() {
        // GIVEN
        Object input = null;
        // WHEN
        Short result = StringConversions.toShort(input, converter);
        // THEN
        assertEquals((short) 0, result);
    }

    @Test
    void toShort_WithEmptyString_ReturnsZero() {
        // GIVEN
        Object input = "";
        // WHEN
        Short result = StringConversions.toShort(input, converter);
        // THEN
        assertEquals((short) 0, result);
    }

    @Test
    void toShort_WithValidShortString_ReturnsParsedValue() {
        // GIVEN
        Object input = "123";
        // WHEN
        Short result = StringConversions.toShort(input, converter);
        // THEN
        assertEquals(Short.valueOf((short) 123), result);
    }

    @Test
    void toShort_WithOutOfRangeString_ThrowsIllegalArgumentException() {
        // GIVEN
        // larger than Short.MAX_VALUE (32767)
        Object input = "40000";
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> StringConversions.toShort(input, converter));
    }

    @Test
    void toShort_WithNonNumericString_ThrowsIllegalArgumentException() {
        // GIVEN
        Object input = "notANumber";
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> StringConversions.toShort(input, converter));
    }

    /**
     * Parameterised test for all inputs that should successfully convert to a {@link Short}.
     *
     * The expected value is compared using {@link Assertions#assertEquals(Object, Object)}.
     */
    @ParameterizedTest(name = "toShort(''{0}'' ) => {1}")
    @MethodSource("successfulCases")
    void toShort_ReturnsExpectedShort(Object from, Short expected, Converter conv) {
        // WHEN
        Short result = StringConversions.toShort(from, conv);
        // THEN
        assertEquals(expected, result);
    }

    /**
     * Parameterised test for inputs that must result in an exception.
     *
     * The test verifies that the correct exception type is thrown.
     */
    @ParameterizedTest(name = "toShort(''{0}'' ) throws {2}")
    @MethodSource("exceptionCases")
    void toShort_ThrowsExpectedException(Object from, Class<? extends Throwable> exceptionClass, Converter conv) {
        // WHEN / THEN
        assertThrows(exceptionClass, () -> StringConversions.toShort(from, conv));
    }
}
