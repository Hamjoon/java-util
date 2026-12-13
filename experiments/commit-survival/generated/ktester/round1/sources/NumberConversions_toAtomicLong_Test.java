package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.*;
import java.math.BigInteger;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toAtomicLong_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

    /**
     * Simple user‑defined type used in the custom‑converter test.
     */
    static class MyNumber {

        private final int value;

        MyNumber(int value) {
            this.value = value;
        }

        int getValue() {
            return value;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static converter reference.
        converter = null;
    }

    /**
     * Provides successful conversion test data.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>the source object to convert</li>
     *   <li>the expected long value inside the resulting {@link AtomicLong}</li>
     *   <li>a short description (used only for readability)</li>
     * </ul>
     */
    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(// simple numeric types
        Arguments.of(123L, 123L, "Long → AtomicLong"), Arguments.of(45, 45L, "Integer → AtomicLong"), Arguments.of("678", 678L, "String numeric → AtomicLong"), Arguments.of("-10", -10L, "Negative numeric String → AtomicLong"), // Boolean handling
        Arguments.of(true, 1L, "Boolean true → 1"), Arguments.of(false, 0L, "Boolean false → 0"), // Floating‑point truncation
        Arguments.of(12.34, 12L, "Double → truncation"), Arguments.of(12.34f, 12L, "Float → truncation"), // Big types
        Arguments.of(new BigDecimal("12345.67"), 12345L, "BigDecimal → truncation"), Arguments.of(new BigInteger("9223372036854775807"), 9223372036854775807L, "BigInteger Long.MAX_VALUE"), Arguments.of(new BigInteger("-9223372036854775808"), -9223372036854775808L, "BigInteger Long.MIN_VALUE"), // Primitive wrappers
        Arguments.of(Byte.valueOf((byte) 5), 5L, "Byte → long"), Arguments.of(Short.valueOf((short) -3), -3L, "Short → long"), // Atomic wrappers
        Arguments.of(new AtomicInteger(42), 42L, "AtomicInteger → long"), Arguments.of(new AtomicLong(99), 99L, "AtomicLong → long"), // String with explicit plus sign
        Arguments.of("+88", 88L, "String '+88' → 88"), // Date → epoch milliseconds
        Arguments.of(new Date(0L), 0L, "Date epoch → 0"), // Long boundary values
        Arguments.of(Long.MAX_VALUE, Long.MAX_VALUE, "Long.MAX_VALUE"), Arguments.of(Long.MIN_VALUE, Long.MIN_VALUE, "Long.MIN_VALUE"));
    }

    /**
     * Provides inputs that must cause a {@link NumberFormatException}.
     */
    private static Stream<Arguments> numberFormatExceptionProvider() {
        return Stream.of(Arguments.of("not a number", "String not parsable"), Arguments.of("  77  ", "String with surrounding whitespace"), Arguments.of("0x10", "Hexadecimal string without radix"), Arguments.of("", "Empty string"), Arguments.of("   ", "String containing only whitespace"), Arguments.of("1e3", "Scientific notation"), Arguments.of("123.45", "Decimal point in string"), Arguments.of("+", "Sign only"), Arguments.of(Double.NaN, "Double.NaN"));
    }

    /**
     * Provides inputs that must cause an {@link IllegalArgumentException}.
     * According to the specification, a {@code null} source is not convertible.
     */
    private static Stream<Arguments> illegalArgumentExceptionProvider() {
        return Stream.of(Arguments.of(null, "null source"));
    }

    @Test
    void toAtomicLong_fromLong_returnsSameValue() {
        Long source = 123L;
        var result = NumberConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        assertEquals(123L, result.get());
    }

    @Test
    void toAtomicLong_fromInteger_returnsConvertedLong() {
        Integer source = 45;
        var result = NumberConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        assertEquals(45L, result.get());
    }

    @Test
    void toAtomicLong_fromStringNumeric_returnsParsedLong() {
        String source = "67";
        var result = NumberConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        assertEquals(67L, result.get());
    }

    @Test
    void toAtomicLong_fromBigDecimal_returnsLongValue() {
        BigDecimal source = new BigDecimal("12345.678");
        var result = NumberConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        // BigDecimal to long truncates the fractional part
        assertEquals(12345L, result.get());
    }

    @Test
    void toAtomicLong_fromNull_returnsZeroAtomicLong() {
        Object source = null;
        var result = NumberConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        // The built‑in conversion treats null as zero for numeric targets
        assertEquals(0L, result.get());
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("successfulConversionProvider")
    void toAtomicLong_successfulConversions(Object from, long expected, String description) {
        AtomicLong result = NumberConversions.toAtomicLong(from, converter);
        assertNotNull(result, "Resulting AtomicLong must not be null");
        assertEquals(expected, result.get(), () -> "Conversion of [" + description + "] produced unexpected value");
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("numberFormatExceptionProvider")
    void toAtomicLong_numberFormatException(Object from, String description) {
        assertThrows(NumberFormatException.class, () -> NumberConversions.toAtomicLong(from, converter), () -> "Expected NumberFormatException for: " + description);
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("illegalArgumentExceptionProvider")
    void toAtomicLong_illegalArgumentException(Object from, String description) {
        assertThrows(IllegalArgumentException.class, () -> NumberConversions.toAtomicLong(from, converter), () -> "Expected IllegalArgumentException for: " + description);
    }

    @Test
    void toAtomicLong_customConverterTransformsMyNumber() {
        // Arrange: a mock Converter that knows how to turn MyNumber into a Long
        Converter mockConverter = mock(Converter.class);
        MyNumber myNumber = new MyNumber(99);
        // Stub the conversion that NumberConversions will invoke:
        // converter.convert(myNumber, Long.class) -> 99L
        when(mockConverter.convert(eq(myNumber), eq(Long.class))).thenReturn(99L);
        // Act
        AtomicLong result = NumberConversions.toAtomicLong(myNumber, mockConverter);
        // Assert
        assertNotNull(result, "Result must not be null");
        assertEquals(99L, result.get(), "Custom converter should produce AtomicLong(99)");
        // Verify that the mock was indeed consulted.
        verify(mockConverter, atLeastOnce()).convert(eq(myNumber), eq(Long.class));
    }

    @Test
    void toAtomicLong_nullInput_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> NumberConversions.toAtomicLong(null, converter), "Null input should cause IllegalArgumentException");
    }

    @Test
    void toAtomicLong_nullInput_returnsZeroAtomicLong() {
        AtomicLong result = NumberConversions.toAtomicLong(null, converter);
        assertNotNull(result, "Result must not be null");
        assertEquals(0L, result.get(), "Null input should be converted to AtomicLong with value 0");
    }
}