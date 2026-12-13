package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converter_convert2long_Test {

    /* --------------------------------------------------------------------- *
     *  Parameter providers
     * --------------------------------------------------------------------- */

    private static Stream<Arguments> primitiveNumericProvider() {
        return Stream.of(
                Arguments.of(123, 123L),
                Arguments.of(0, 0L),
                Arguments.of(-456, -456L),
                Arguments.of(Short.valueOf((short) 32767), 32767L),
                Arguments.of(Byte.valueOf((byte) 127), 127L));
    }

    private static Stream<Arguments> floatingPointProvider() {
        return Stream.of(
                Arguments.of(123.456, 123L),
                Arguments.of(-987.654, -987L),
                Arguments.of(3.0f, 3L));
    }

    private static Stream<Arguments> stringNumericProvider() {
        return Stream.of(
                Arguments.of("42", 42L),
                Arguments.of("-9999999999", -9999999999L),
                Arguments.of("0", 0L),
                Arguments.of("  12345  ", 12345L));
    }

    private static Stream<Arguments> stringNonNumericProvider() {
        return Stream.of(Arguments.of("abc"), Arguments.of(""));
    }

    private static Stream<Arguments> booleanProvider() {
        return Stream.of(Arguments.of(Boolean.TRUE, 1L), Arguments.of(Boolean.FALSE, 0L));
    }

    private static Stream<Arguments> characterProvider() {
        return Stream.of(
                Arguments.of('A', (long) 'A'),
                Arguments.of('0', (long) '0'));
    }

    private static Stream<Arguments> dateTimeProvider() {
        // epoch: 2021‑10‑01T00:00:00Z = 1633046400000L (not used directly)
        long epochMillis = 1633024800000L; // arbitrary epoch for the test

        // Days since 1970‑01‑01 for LocalDate
        long daysSinceEpoch = ChronoUnit.DAYS.between(LocalDate.ofEpochDay(0), LocalDate.of(2021, 10, 1));

        // LocalDateTime → epoch milliseconds (UTC)
        long ldtEpoch = LocalDateTime.of(2021, 10, 1, 12, 34, 56)
                .atZone(ZoneOffset.UTC).toInstant().toEpochMilli();

        // ZonedDateTime (Europe/Paris is UTC+02 at that date)
        long zdtEpoch = ZonedDateTime.of(2021, 10, 1, 12, 34, 56, 0,
                ZoneId.of("Europe/Paris")).toInstant().toEpochMilli();

        return Stream.of(
                Arguments.of(new Date(epochMillis), epochMillis),
                Arguments.of(new java.sql.Timestamp(epochMillis), epochMillis),
                Arguments.of(createUtcCalendar(epochMillis), epochMillis),
                Arguments.of(LocalDate.of(2021, 10, 1), daysSinceEpoch),
                Arguments.of(LocalDateTime.of(2021, 10, 1, 12, 34, 56), ldtEpoch),
                Arguments.of(ZonedDateTime.of(2021, 10, 1, 12, 34, 56, 0,
                        ZoneId.of("Europe/Paris")), zdtEpoch));
    }

    private static Calendar createUtcCalendar(long millis) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(millis);
        return cal;
    }

    private static Stream<Arguments> atomicProvider() {
        return Stream.of(
                Arguments.of(new AtomicLong(123456789L), 123456789L),
                Arguments.of(new AtomicInteger(42), 42L),
                Arguments.of(new AtomicBoolean(true), 1L),
                Arguments.of(new AtomicBoolean(false), 0L));
    }

    private static Stream<Arguments> bigNumberProvider() {
        return Stream.of(
                Arguments.of(new BigInteger("1234567890123456789"), 1234567890123456789L),
                Arguments.of(new BigDecimal("12345.6789"), 12345L),
                Arguments.of(new BigDecimal("-98765.4321"), -98765L));
    }

    private static Stream<Arguments> edgeCaseStringProvider() {
        return Stream.of(
                Arguments.of("9223372036854775807", Long.MAX_VALUE),
                Arguments.of("-9223372036854775808", Long.MIN_VALUE));
    }

    private static Stream<Arguments> edgeCaseOverflowProvider() {
        return Stream.of(
                Arguments.of("9223372036854775808"),
                Arguments.of("-9223372036854775809"));
    }

    private static Stream<Arguments> unsupportedProvider() {
        return Stream.of(
                Arguments.of(new Object()),
                Arguments.of(new int[]{1, 2, 3}),
                Arguments.of(Instant.parse("2021-10-01T12:34:56Z")),
                Arguments.of(LocalTime.of(12, 34, 56)));
    }

    /* --------------------------------------------------------------------- *
     *  Tests for convert2long
     * --------------------------------------------------------------------- */

//     @Test
//     @DisplayName("convert2long(null) returns logical zero")
//     void convert2long_NullInput_ReturnsZero() {
//         Object input = null;
//         long result = Converter.convert2long(input);
//         assertEquals(CommonValues.LONG_ZERO, result,
//                 "When the input is null, convert2long should return CommonValues.LONG_ZERO");
//     }

    @Test
    @DisplayName("convert2long(Integer) returns the same numeric value as long")
    void convert2long_IntegerInput_ReturnsLongValue() {
        Integer input = 42;
        long result = Converter.convert2long(input);
        assertEquals(42L, result, "An Integer should be converted to its long representation");
    }

    @Test
    @DisplayName("convert2long(String) parses the string as a long")
    void convert2long_StringInput_ReturnsLongValue() {
        String input = "123456";
        long result = Converter.convert2long(input);
        assertEquals(123456L, result, "A numeric String should be parsed and returned as a long");
    }

    @Test
    @DisplayName("convert2long(BigInteger) returns the long value")
    void convert2long_BigIntegerInput_ReturnsLongValue() {
        BigInteger input = new BigInteger("9876543210");
        long result = Converter.convert2long(input);
        assertEquals(9876543210L, result, "A BigInteger should be converted to its long value");
    }

    @Test
    @DisplayName("convert2long(Boolean) follows logical conversion rules")
    void convert2long_BooleanInput_ReturnsLongValue() {
        Boolean input = Boolean.TRUE;
        long result = Converter.convert2long(input);
        assertEquals(1L, result, "Boolean.TRUE should convert to 1L and Boolean.FALSE to 0L");
    }

    @ParameterizedTest(name = "[{index}] {0} → {1}")
    @MethodSource("primitiveNumericProvider")
    @DisplayName("convert2long – Primitive Numeric Types")
    void convert2long_PrimitiveNumeric_Types(Object input, long expected) {
        assertEquals(expected, Converter.convert2long(input));
    }

    @ParameterizedTest(name = "[{index}] {0} → {1}")
    @MethodSource("floatingPointProvider")
    @DisplayName("convert2long – Floating Point Types")
    void convert2long_FloatingPoint_Types(Object input, long expected) {
        assertEquals(expected, Converter.convert2long(input));
    }

    @ParameterizedTest(name = "[{index}] \"{0}\" → {1}")
    @MethodSource("stringNumericProvider")
    @DisplayName("convert2long – String Numeric Representations")
    void convert2long_StringNumeric_Types(String input, long expected) {
        assertEquals(expected, Converter.convert2long(input));
    }

    @ParameterizedTest(name = "[{index}] \"{0}\" throws NumberFormatException")
    @MethodSource("stringNonNumericProvider")
    @DisplayName("convert2long – String Non‑numeric")
    void convert2long_StringNonNumeric_Throws(String input) {
        assertThrows(NumberFormatException.class, () -> Converter.convert2long(input));
    }

    @ParameterizedTest(name = "[{index}] {0} → {1}")
    @MethodSource("booleanProvider")
    @DisplayName("convert2long – Boolean Values")
    void convert2long_Boolean_Types(Boolean input, long expected) {
        assertEquals(expected, Converter.convert2long(input));
    }

    @ParameterizedTest(name = "[{index}] '{0}' → {1}")
    @MethodSource("characterProvider")
    @DisplayName("convert2long – Character Input")
    void convert2long_Character_Types(Character input, long expected) {
        assertEquals(expected, Converter.convert2long(input));
    }

    @ParameterizedTest(name = "[{index}] {0} → {1}")
    @MethodSource("dateTimeProvider")
    @DisplayName("convert2long – Date / Time Types")
    void convert2long_DateTime_Types(Object input, long expected) {
        TimeZone original = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
            assertEquals(expected, Converter.convert2long(input));
        } finally {
            TimeZone.setDefault(original);
        }
    }

    @ParameterizedTest(name = "[{index}] {0} → {1}")
    @MethodSource("atomicProvider")
    @DisplayName("convert2long – Atomic Types")
    void convert2long_Atomic_Types(Object input, long expected) {
        assertEquals(expected, Converter.convert2long(input));
    }

    @ParameterizedTest(name = "[{index}] {0} → {1}")
    @MethodSource("bigNumberProvider")
    @DisplayName("convert2long – BigInteger / BigDecimal")
    void convert2long_BigNumber_Types(Object input, long expected) {
        assertEquals(expected, Converter.convert2long(input));
    }

    @Test
    @DisplayName("convert2long – BigInteger overflow throws ArithmeticException")
    void convert2long_BigInteger_Overflow_Throws() {
        BigInteger tooBig = new BigInteger("9223372036854775808");
        assertThrows(ArithmeticException.class, () -> Converter.convert2long(tooBig));
    }

    @ParameterizedTest(name = "[{index}] \"{0}\" → {1}")
    @MethodSource("edgeCaseStringProvider")
    @DisplayName("convert2long – Edge Cases and Overflow (String)")
    void convert2long_EdgeCases_String(String input, long expected) {
        assertEquals(expected, Converter.convert2long(input));
    }

    @ParameterizedTest(name = "[{index}] \"{0}\" throws NumberFormatException")
    @MethodSource("edgeCaseOverflowProvider")
    @DisplayName("convert2long – Edge Cases and Overflow (String causing exception)")
    void convert2long_EdgeCases_Overflow_Throws(String input) {
        assertThrows(NumberFormatException.class, () -> Converter.convert2long(input));
    }

    @ParameterizedTest(name = "[{index}] {0} throws IllegalArgumentException")
    @MethodSource("unsupportedProvider")
    @DisplayName("convert2long – Unsupported Types")
    void convert2long_Unsupported_Types_Throws(Object input) {
        assertThrows(IllegalArgumentException.class, () -> Converter.convert2long(input));
    }
}