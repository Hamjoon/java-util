package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import java.nio.CharBuffer;

@ExtendWith(MockitoExtension.class)
class Converter_convertToInteger_Test {

    private static Stream<Arguments> validConversionsProvider() {
        return Stream.of(// Group: Valid conversions to Integer
        Arguments.of("null returns null", null, null), Arguments.of("Integer unchanged", Integer.valueOf(42), 42), Arguments.of("Long converted via intValue()", Long.valueOf(123L), 123), Arguments.of("Double truncates fractional part", Double.valueOf(45.67), 45), Arguments.of("Numeric String parsed", "100", 100), Arguments.of("Negative numeric String parsed", "-5", -5), Arguments.of("Boolean TRUE maps to 1", Boolean.TRUE, 1), Arguments.of("Boolean FALSE maps to 0", Boolean.FALSE, 0), Arguments.of("Character digit '7' → 7", Character.valueOf('7'), 7), Arguments.of("BigDecimal converted (truncates)", new BigDecimal("1234"), 1234), Arguments.of("BigInteger converted", new BigInteger("5678"), 5678), // Group: Boundary values for numeric types
        Arguments.of("Integer.MAX_VALUE unchanged", Integer.MAX_VALUE, Integer.MAX_VALUE), Arguments.of("Integer.MIN_VALUE unchanged", Integer.MIN_VALUE, Integer.MIN_VALUE), Arguments.of("Long just above MAX_VALUE wraps to MIN_VALUE", Long.valueOf(2147483648L), Integer.MIN_VALUE), Arguments.of("Long just below MIN_VALUE wraps to MAX_VALUE", Long.valueOf(-2147483649L), Integer.MAX_VALUE), Arguments.of("BigDecimal with fractional part truncates", new BigDecimal("123.99"), 123), // Group: Atomic and wrapper numeric types
        Arguments.of("AtomicInteger value", new AtomicInteger(7), 7), Arguments.of("AtomicLong value truncated", new AtomicLong(1234567890123L), (int) 1234567890123L), Arguments.of("AtomicBoolean TRUE → 1", new AtomicBoolean(true), 1), Arguments.of("AtomicBoolean FALSE → 0", new AtomicBoolean(false), 0), // Group: String edge cases
        Arguments.of("String with plus sign", "+15", 15), Arguments.of("String with leading zeros", "000123", 123), // Group: CharSequence based sources
        Arguments.of("StringBuilder numeric", new StringBuilder("77"), 77), Arguments.of("CharBuffer numeric", CharBuffer.wrap("88"), 88), // Group: Date and Calendar conversions
        Arguments.of("Date epoch (0 ms) → 0", new Date(0L), 0), Arguments.of("Date within int range", new Date(1234567890L), 1234567890), Arguments.of("Calendar instance → its timeInMillis truncated", Calendar.getInstance(), (int) Calendar.getInstance().getTimeInMillis()));
    }

    private static Stream<Arguments> exceptionConversionsProvider() {
        return Stream.of(// Group: Valid conversions to Integer – error cases
        Arguments.of("Non‑numeric String throws NumberFormatException", "abc", NumberFormatException.class), Arguments.of("Non‑digit character throws NumberFormatException", Character.valueOf('a'), NumberFormatException.class), // Group: Boundary values for numeric types – error cases
        Arguments.of("BigInteger out of int range throws ArithmeticException", new BigInteger("9999999999"), ArithmeticException.class), // Group: String edge cases – error cases
        Arguments.of("Empty string throws NumberFormatException", "", NumberFormatException.class), Arguments.of("String with surrounding whitespace throws NumberFormatException", "  42  ", NumberFormatException.class), // Group: Unsupported source types
        Arguments.of("Arbitrary Object throws IllegalArgumentException", new Object(), IllegalArgumentException.class), Arguments.of("Primitive array throws IllegalArgumentException", new int[] { 1, 2, 3 }, IllegalArgumentException.class), Arguments.of("List throws IllegalArgumentException", List.of(1, 2), IllegalArgumentException.class), // Group: Special floating‑point values
        Arguments.of("Float.NaN throws NumberFormatException", Float.NaN, NumberFormatException.class), Arguments.of("Float.POSITIVE_INFINITY throws NumberFormatException", Float.POSITIVE_INFINITY, NumberFormatException.class), Arguments.of("Double.NaN throws NumberFormatException", Double.NaN, NumberFormatException.class), Arguments.of("Double.POSITIVE_INFINITY throws NumberFormatException", Double.POSITIVE_INFINITY, NumberFormatException.class), // Group: Unsupported source types - additional
        Arguments.of("UUID throws IllegalArgumentException", UUID.randomUUID(), IllegalArgumentException.class), Arguments.of("LocalDate throws IllegalArgumentException", java.time.LocalDate.now(), IllegalArgumentException.class), Arguments.of("LocalDateTime throws IllegalArgumentException", java.time.LocalDateTime.now(), IllegalArgumentException.class), Arguments.of("ZonedDateTime throws IllegalArgumentException", java.time.ZonedDateTime.now(), IllegalArgumentException.class), Arguments.of("Timestamp throws IllegalArgumentException", java.sql.Timestamp.valueOf("2023-01-01 00:00:00"), IllegalArgumentException.class), Arguments.of("Enum (RoundingMode) throws IllegalArgumentException", java.math.RoundingMode.HALF_UP, IllegalArgumentException.class), // Group: Invalid numeric string formats
        Arguments.of("String \"12a\" throws NumberFormatException", "12a", NumberFormatException.class), Arguments.of("Hex string \"0x10\" throws NumberFormatException", "0x10", NumberFormatException.class), Arguments.of("Underscore numeric string \"1_000\" throws NumberFormatException", "1_000", NumberFormatException.class), // Group: BigDecimal out‑of‑range
        Arguments.of("BigDecimal > Integer.MAX_VALUE throws ArithmeticException", new BigDecimal("2147483648"), ArithmeticException.class), Arguments.of("BigDecimal < Integer.MIN_VALUE throws ArithmeticException", new BigDecimal("-2147483649"), ArithmeticException.class), // Group: CharSequence non‑numeric sources
        Arguments.of("StringBuilder non‑numeric throws NumberFormatException", new StringBuilder("9a"), NumberFormatException.class), Arguments.of("CharBuffer non‑numeric throws NumberFormatException", CharBuffer.wrap("abc"), NumberFormatException.class));
    }

    @Test
    void convertNullReturnsNull() {
        Integer result = Converter.convertToInteger(null);
        assertNull(result, "Converting null should return null for object target types");
    }

    @Test
    void convertIntegerReturnsSameValue() {
        Integer source = 123;
        Integer result = Converter.convertToInteger(source);
        assertEquals(source, result, "Converting an Integer should return the same value");
    }

    @Test
    void convertStringNumeric() {
        String source = "456";
        Integer result = Converter.convertToInteger(source);
        assertEquals(456, result);
    }

    @Test
    void convertDoubleTruncates() {
        Double source = 12.9;
        Integer result = Converter.convertToInteger(source);
        // The built‑in conversion truncates toward zero
        assertEquals(12, result);
    }

    @Test
    void convertBooleanTrueReturnsOne() {
        Boolean source = Boolean.TRUE;
        Integer result = Converter.convertToInteger(source);
        assertEquals(1, result);
    }

    @Test
    void convertBooleanFalseReturnsZero() {
        Boolean source = Boolean.FALSE;
        Integer result = Converter.convertToInteger(source);
        assertEquals(0, result);
    }

    @Test
    void convertBigDecimal() {
        BigDecimal source = new BigDecimal("789.123");
        Integer result = Converter.convertToInteger(source);
        assertEquals(789, result);
    }

    @Test
    void convertStringNonNumericThrowsException() {
        String source = "not-a-number";
        assertThrows(RuntimeException.class, () -> Converter.convertToInteger(source), "Converting a non‑numeric String should result in a conversion exception");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionsProvider")
    void testValidConversions(String description, Object input, Integer expected) {
        Integer result = Converter.convertToInteger(input);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("exceptionConversionsProvider")
    void testExceptionConversions(String description, Object input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> Converter.convertToInteger(input), description);
    }
}
