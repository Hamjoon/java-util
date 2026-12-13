package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Converter_convertToBigDecimal_Test {

    /**
     * Supplies successful conversion inputs together with the expected
     * {@link BigDecimal} string representation.  The expected string is
     * converted to a {@code BigDecimal} inside the test for an exact match.
     */
    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(// Integer
        Arguments.of(123, "123"), // Long exceeding Integer range
        Arguments.of(1234567890123456789L, "1234567890123456789"), // Double
        Arguments.of(12.34, "12.34"), // Small Double (scientific notation)
        Arguments.of(1.23e-06, "0.00000123"), // Numeric String
        Arguments.of("98765.4321", "98765.4321"), // String with whitespace
        Arguments.of("   42   ", "42"), // Boolean true -> 1
        Arguments.of(true, "1"), // Boolean false -> 0
        Arguments.of(false, "0"), // Scientific‑notation String
        Arguments.of("9.99e2", "999"), // Double that is an integer value
        Arguments.of(12345.0, "12345"), // Double with many fractional digits
        Arguments.of(12345.6789, "12345.6789"), // Double with >15 decimal places
        Arguments.of(12345.678901234567, "12345.67890123456789"), // String zero
        Arguments.of("0", "0"), // Negative numeric String
        Arguments.of("-123.456", "-123.456"), // Integer zero
        Arguments.of(0, "0"), // Double zero
        Arguments.of(0.0, "0"), // Very large numeric String (> Long.MAX_VALUE)
        Arguments.of("9223372036854775808", "9223372036854775808"), // Double.MAX_VALUE in scientific notation
        Arguments.of("1.7976931348623157E308", "1.7976931348623157E308"), // Double expressed in scientific notation
        Arguments.of(1.23e-10, "1.23E-10"));
    }

    /**
     * Supplies inputs that are expected to cause a {@link NumberFormatException}
     * when converted to {@link BigDecimal}.
     */
    private static Stream<Arguments> numberFormatExceptionProvider() {
        return Stream.of(Arguments.of("not-a-number"), Arguments.of("NaN"), Arguments.of("Infinity"));
    }

    /**
     * Supplies inputs that are expected to cause an {@link IllegalArgumentException}
     * because the source type is not supported for conversion to {@link BigDecimal}.
     */
    private static Stream<Arguments> illegalArgumentExceptionProvider() {
        // Helper objects for the test cases
        Date date = new Date();
        LocalDate localDate = LocalDate.now();
        UUID uuid = UUID.randomUUID();
        CharBuffer charBuffer = CharBuffer.wrap("123");
        ByteBuffer byteBuffer = ByteBuffer.allocate(4).putInt(42).flip();
        return Stream.of(// plain Object
        Arguments.of(new Object()), // java.util.Date
        Arguments.of(date), // java.time.LocalDate
        Arguments.of(localDate), // UUID
        Arguments.of(uuid), // CharBuffer
        Arguments.of(charBuffer), // ByteBuffer
        Arguments.of(byteBuffer));
    }

    /**
     * Supplies special floating‑point constants that are not valid decimal literals.
     * The library treats them as illegal and should raise {@link NumberFormatException}.
     */
    private static Stream<Arguments> specialFloatingPointProvider() {
        return Stream.of(Arguments.of(Double.NaN), Arguments.of(Double.POSITIVE_INFINITY), Arguments.of(Double.NEGATIVE_INFINITY), Arguments.of(Float.NaN), Arguments.of(Float.POSITIVE_INFINITY), Arguments.of(Float.NEGATIVE_INFINITY));
    }

    @Test
    void shouldConvertStringToBigDecimal() {
        // given
        String source = "12345.6789";
        // when
        BigDecimal result = Converter.convertToBigDecimal(source);
        // then
        assertEquals(new BigDecimal("12345.6789"), result, "String representation should be converted to an equivalent BigDecimal");
    }

    @Test
    void shouldConvertIntegerToBigDecimal() {
        // given
        Integer source = 42;
        // when
        BigDecimal result = Converter.convertToBigDecimal(source);
        // then
        assertEquals(BigDecimal.valueOf(42), result, "Integer should be converted to a BigDecimal with the same numeric value");
    }

    @Test
    void shouldReturnSameInstanceWhenSourceIsBigDecimal() {
        // given
        BigDecimal source = new BigDecimal("9876.54321");
        // when
        BigDecimal result = Converter.convertToBigDecimal(source);
        // then
        assertSame(source, result, "When the source is already a BigDecimal the same instance should be returned");
    }

    @Test
    void shouldReturnNullWhenSourceIsNull() {
        // given
        Object source = null;
        // when
        BigDecimal result = Converter.convertToBigDecimal(source);
        // then
        assertNull(result, "Null source must result in a null BigDecimal");
    }

    @Test
    void shouldConvertMapWithValueKeyToBigDecimal() {
        // given: a map that follows the Converter's convention – a single "value" entry.
        Map<String, Object> source = new HashMap<>();
        source.put("value", "555.55");
        // when
        BigDecimal result = Converter.convertToBigDecimal(source);
        // then
        assertEquals(new BigDecimal("555.55"), result, "Map containing a \"value\" key should be converted to the corresponding BigDecimal");
    }

    @ParameterizedTest(name = "[{index}] convertToBigDecimal({0}) → {1}")
    @MethodSource("successfulConversionProvider")
    void shouldConvertVariousTypesToBigDecimal(Object input, String expectedString) {
        // when
        BigDecimal result = Converter.convertToBigDecimal(input);
        // then
        assertNotNull(result, "Result should not be null for non‑null input");
        BigDecimal expected = new BigDecimal(expectedString);
        assertEquals(0, expected.compareTo(result), () -> "Expected BigDecimal " + expected + " but got " + result);
    }

    @ParameterizedTest(name = "[{index}] convertToBigDecimal({0}) throws NumberFormatException")
    @MethodSource("numberFormatExceptionProvider")
    void shouldThrowNumberFormatException(Object input) {
        assertThrows(NumberFormatException.class, () -> Converter.convertToBigDecimal(input), () -> "Expected NumberFormatException for input: " + input);
    }

    @ParameterizedTest(name = "[{index}] convertToBigDecimal({0}) throws IllegalArgumentException")
    @MethodSource("illegalArgumentExceptionProvider")
    void shouldThrowIllegalArgumentException(Object input) {
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToBigDecimal(input), () -> "Expected IllegalArgumentException for input type: " + input.getClass().getName());
    }

    @ParameterizedTest(name = "[{index}] convertToBigDecimal({0}) throws NumberFormatException (special FP)")
    @MethodSource("specialFloatingPointProvider")
    void shouldThrowNumberFormatExceptionForSpecialFloatingPoints(Object input) {
        assertThrows(NumberFormatException.class, () -> Converter.convertToBigDecimal(input), () -> "Expected NumberFormatException for special floating‑point value: " + input);
    }

    @Test
    void shouldConvertEmptyStringToZeroBigDecimal() {
        // given
        String source = "";
        // when
        BigDecimal result = Converter.convertToBigDecimal(source);
        // then
        assertEquals(BigDecimal.ZERO, result, "Empty string should be converted to a BigDecimal representing zero");
    }
}