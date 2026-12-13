package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Converter_convertToDouble_Test {

    private static Stream<Arguments> provideBasicConversionCases() {
        return Stream.of(// null
        Arguments.of(null, null), // primitive/wrapper numbers
        Arguments.of(42, 42.0), Arguments.of(1234567890123L, 1234567890123.0), Arguments.of(3.14f, 3.14), Arguments.of(-2.718, -2.718), // BigDecimal / BigInteger
        Arguments.of(new BigDecimal("12345.6789"), 12345.6789), Arguments.of(new BigInteger("987654321"), 987654321.0), // numeric strings
        Arguments.of("56.78", 56.78), Arguments.of("100", 100.0), // non‑numeric string -> NumberFormatException
        Arguments.of("abc", NumberFormatException.class), // booleans
        Arguments.of(Boolean.TRUE, 1.0), Arguments.of(Boolean.FALSE, 0.0), // characters
        Arguments.of('7', 7.0), Arguments.of('A', IllegalArgumentException.class), // Date / Calendar / Instant / LocalDateTime / ZonedDateTime (epoch)
        Arguments.of(new Date(0L), 0.0), Arguments.of(createCalendar(TimeZone.getTimeZone("UTC"), 0L), 0.0), Arguments.of(Instant.EPOCH, 0.0), Arguments.of(LocalDateTime.of(1970, 1, 1, 0, 0), 0.0), Arguments.of(ZonedDateTime.ofInstant(Instant.EPOCH, ZoneOffset.UTC), 0.0), // Unsupported type (UUID)
        Arguments.of(UUID.randomUUID(), UnsupportedOperationException.class));
    }

    private static Stream<Arguments> provideAdditionalConversionCases() {
        return Stream.of(// Integer extremes
        Arguments.of(Integer.MAX_VALUE, (double) Integer.MAX_VALUE), Arguments.of(Integer.MIN_VALUE, (double) Integer.MIN_VALUE), // Long extremes (precision loss acceptable)
        Arguments.of(Long.MAX_VALUE, 9.223372036854776E18), Arguments.of(Long.MIN_VALUE, -9.223372036854776E18), // Double extremes
        Arguments.of(Double.MAX_VALUE, Double.MAX_VALUE), Arguments.of(Double.MIN_VALUE, Double.MIN_VALUE), // Float extremes
        Arguments.of(Float.MAX_VALUE, (double) Float.MAX_VALUE), Arguments.of(Float.MIN_VALUE, (double) Float.MIN_VALUE), // NaN / infinities
        Arguments.of(Double.NaN, Double.NaN), Arguments.of(Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY), Arguments.of(Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY), // Strings with whitespace / signs / scientific notation
        Arguments.of("  42.5  ", 42.5), Arguments.of("+123", 123.0), Arguments.of("1e3", 1000.0), // Empty / whitespace‑only strings -> NumberFormatException
        Arguments.of("", NumberFormatException.class), Arguments.of("   ", NumberFormatException.class), // CharBuffer / ByteBuffer containing numeric text
        Arguments.of(CharBuffer.wrap("56.78"), 56.78), Arguments.of(ByteBuffer.wrap("99.99".getBytes()), 99.99), // Primitive short / byte
        Arguments.of((short) 123, 123.0), Arguments.of((byte) -5, -5.0), // Atomic wrappers
        Arguments.of(new AtomicInteger(7), 7.0), Arguments.of(new AtomicLong(-9L), -9.0), // Timestamp
        Arguments.of(new Timestamp(12345L), 12345.0), // Non‑epoch java.util.Date
        Arguments.of(new Date(1622548800000L), 1622548800000.0), // Calendar with non‑UTC zone but epoch time
        Arguments.of(createCalendar(TimeZone.getTimeZone("PST"), 0L), 0.0), // Instant with non‑zero epoch millis
        Arguments.of(Instant.ofEpochMilli(123456789L), 123456789.0), // Unsupported collection (ArrayList)
        Arguments.of(new ArrayList<>(), UnsupportedOperationException.class));
    }

    private static Stream<Arguments> provideExceptionCases() {
        return Stream.of(// CharBuffer non‑numeric / empty / whitespace
        Arguments.of(CharBuffer.wrap("abc"), NumberFormatException.class), Arguments.of(CharBuffer.wrap(""), NumberFormatException.class), Arguments.of(CharBuffer.wrap("   "), NumberFormatException.class), // ByteBuffer non‑numeric / empty / whitespace
        Arguments.of(ByteBuffer.wrap("abc".getBytes()), NumberFormatException.class), Arguments.of(ByteBuffer.wrap(new byte[0]), NumberFormatException.class), Arguments.of(ByteBuffer.wrap("   ".getBytes()), NumberFormatException.class), // Mixed / hex strings
        Arguments.of("12abc", NumberFormatException.class), Arguments.of("0x10", NumberFormatException.class), // Unsupported temporal types
        Arguments.of(LocalDate.of(2020, 1, 1), UnsupportedOperationException.class), Arguments.of(LocalTime.of(12, 34, 56), UnsupportedOperationException.class), Arguments.of(java.sql.Date.valueOf("2020-01-01"), UnsupportedOperationException.class), // Empty map
        Arguments.of(Collections.emptyMap(), UnsupportedOperationException.class), // Primitive array
        Arguments.of(new int[] { 1, 2, 3 }, UnsupportedOperationException.class), // ZonedDateTime with non‑UTC zone
        Arguments.of(ZonedDateTime.of(LocalDateTime.of(2020, 1, 1, 0, 0), ZoneId.of("America/New_York")), UnsupportedOperationException.class));
    }

    /* --------------------------------------------------------------------- */
    private static Calendar createCalendar(TimeZone tz, long epochMillis) {
        Calendar cal = Calendar.getInstance(tz);
        cal.setTimeInMillis(epochMillis);
        return cal;
    }

    @Test
    void convertToDouble_nullInput_returnsNull() {
        Double result = Converter.convertToDouble(null);
        assertNull(result, "Converting null should return null for object target types");
    }

    @Test
    void convertToDouble_fromInteger_returnsDouble() {
        Double result = Converter.convertToDouble(42);
        assertEquals(42.0, result);
    }

    @Test
    void convertToDouble_fromLong_returnsDouble() {
        Double result = Converter.convertToDouble(123456789L);
        assertEquals(123456789.0, result);
    }

    @Test
    void convertToDouble_fromFloat_returnsDouble() {
        Double result = Converter.convertToDouble(3.14f);
        assertEquals(3.14, result, 1e-6);
    }

    @Test
    void convertToDouble_fromDouble_returnsSameValue() {
        Double source = 2.71828;
        Double result = Converter.convertToDouble(source);
        assertSame(source, result, "When the source is already a Double the same instance should be returned");
    }

    @Test
    void convertToDouble_fromStringNumeric_returnsDouble() {
        Double result = Converter.convertToDouble("99.99");
        assertEquals(99.99, result, 1e-9);
    }

    @Test
    void convertToDouble_fromStringNonNumeric_throwsException() {
        assertThrows(RuntimeException.class, () -> Converter.convertToDouble("not-a-number"));
    }

    @Test
    void convertToDouble_fromBigDecimal_returnsDouble() {
        Double result = Converter.convertToDouble(new BigDecimal("12345.6789"));
        assertEquals(12345.6789, result, 1e-9);
    }

    @Test
    void convertToDouble_fromBigInteger_returnsDouble() {
        Double result = Converter.convertToDouble(new BigInteger("987654321"));
        assertEquals(987654321.0, result);
    }

    @Test
    void convertToDouble_fromMapWithValueKey_returnsDouble() {
        // The Converter extracts the value associated with the key "_v" (or "value") for map conversions.
        Map<String, Object> map = Map.of("_v", "55.5");
        Double result = Converter.convertToDouble(map);
        assertEquals(55.5, result, 1e-9);
    }

    @Test
    void convertToDouble_fromUnsupportedType_throwsException() {
        // No conversion defined from Object to Double
        Object unsupported = new Object();
        assertThrows(RuntimeException.class, () -> Converter.convertToDouble(unsupported));
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideBasicConversionCases")
    void convertToDouble_BasicScenarios(Object input, Object expected) {
        if (expected instanceof Class) {
            // Expected an exception
            assertThrows((Class<? extends Throwable>) expected, () -> Converter.convertToDouble(input));
        } else {
            Double result = Converter.convertToDouble(input);
            if (expected == null) {
                assertNull(result);
            } else if (expected instanceof Double) {
                Double exp = (Double) expected;
                if (exp.isNaN()) {
                    assertTrue(Double.isNaN(result), "Result should be NaN");
                } else if (exp.isInfinite()) {
                    assertEquals(exp, result, "Result should be infinite");
                } else {
                    assertEquals(exp, result, 1e-12);
                }
            } else {
                fail("Unexpected expected value type: " + expected);
            }
        }
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideAdditionalConversionCases")
    void convertToDouble_AdditionalScenarios(Object input, Object expected) {
        if (expected instanceof Class) {
            assertThrows((Class<? extends Throwable>) expected, () -> Converter.convertToDouble(input));
        } else {
            Double result = Converter.convertToDouble(input);
            Double exp = (Double) expected;
            if (exp.isNaN()) {
                assertTrue(Double.isNaN(result), "Result should be NaN");
            } else if (exp.isInfinite()) {
                assertEquals(exp, result, "Result should be infinite");
            } else {
                assertEquals(exp, result, 1e-12);
            }
        }
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideExceptionCases")
    void convertToDouble_ExceptionScenarios(Object input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> Converter.convertToDouble(input));
    }
}
