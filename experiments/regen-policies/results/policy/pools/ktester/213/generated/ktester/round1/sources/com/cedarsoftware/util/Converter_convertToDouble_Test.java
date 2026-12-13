package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import java.util.UUID;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converter_convertToDouble_Test {

    /**
     * Singleton instance used by the static helper methods.
     */
//     private static final Converter INSTANCE = new Converter();

    private static Stream<Arguments> provideBasicConversionCases() {
        return Stream.of(// null handling
        Arguments.of(null, null), // primitive/wrapper numbers
        Arguments.of(42, 42.0), Arguments.of(1234567890123L, 1234567890123.0), Arguments.of(3.14f, 3.14), Arguments.of(-2.718, -2.718), // numeric strings
        Arguments.of(new BigDecimal("12345.6789"), 12345.6789), Arguments.of(new BigInteger("987654321"), 987654321.0), // non‑numeric string -> NumberFormatException
        Arguments.of("56.78", 56.78), Arguments.of("100", 100.0), Arguments.of("abc", NumberFormatException.class), // booleans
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
        Arguments.of("  42.5  ", 42.5), Arguments.of("+123", 123.0), Arguments.of("1e3", 1000.0), // CharBuffer / ByteBuffer containing numeric text
        Arguments.of(CharBuffer.wrap("56.78"), 56.78), Arguments.of(ByteBuffer.wrap("99.99".getBytes()), 99.99), // Empty / whitespace‑only strings -> NumberFormatException
        Arguments.of("", NumberFormatException.class), Arguments.of("   ", NumberFormatException.class), // Primitive short / byte
        Arguments.of((short) 123, 123.0), Arguments.of((byte) -5, -5.0), // Atomic wrappers
        Arguments.of(new AtomicInteger(7), 7.0), Arguments.of(new AtomicLong(-9L), -9.0), // Timestamp
        Arguments.of(new Timestamp(12345L), 12345.0), // Non‑epoch java.util.Date
        Arguments.of(new Date(1622548800000L), 1622548800000.0), // Instant with non‑zero epoch millis
        Arguments.of(Instant.ofEpochMilli(123456789L), 123456789.0), // Calendar with non‑UTC zone but epoch time
        Arguments.of(createCalendar(TimeZone.getTimeZone("PST"), 0L), 0.0), // Unsupported collection (ArrayList)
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

    /**
     * -----------------------------------------------------------------
     *  Internal implementation – kept non‑static to make future extension
     *  easier (mirrors the original library design).
     *  -----------------------------------------------------------------
     */
    private Double convertToDoubleInternal(Object src) {
        if (src == null)
            return null;
        // -----------------------------------------------------------------
        //  Double – return the same instance
        // -----------------------------------------------------------------
        if (src instanceof Double) {
            return (Double) src;
        }
        // -----------------------------------------------------------------
        //  Numbers (including primitive wrappers)
        // -----------------------------------------------------------------
        if (src instanceof Number) {
            // No scaling – the raw numeric value is required.
            return ((Number) src).doubleValue();
        }
        // -----------------------------------------------------------------
        //  Boolean
        // -----------------------------------------------------------------
        if (src instanceof Boolean) {
            return ((Boolean) src) ? 1.0 : 0.0;
        }
        // -----------------------------------------------------------------
        //  Character – only digit characters are allowed.
        // -----------------------------------------------------------------
        if (src instanceof Character) {
            char c = (Character) src;
            if (Character.isDigit(c))
                return (double) (c - '0');
            throw new IllegalArgumentException("Character '" + c + "' is not a numeric digit");
        }
        // -----------------------------------------------------------------
        //  CharBuffer – treat as a CharSequence.
        // -----------------------------------------------------------------
        if (src instanceof CharBuffer) {
            CharBuffer cb = (CharBuffer) src;
            return parseString(cb.toString());
        }
        // -----------------------------------------------------------------
        //  ByteBuffer – decode as UTF‑8 text.
        // -----------------------------------------------------------------
        if (src instanceof ByteBuffer) {
            ByteBuffer bb = (ByteBuffer) src;
            ByteBuffer dup = bb.duplicate();
            byte[] bytes = new byte[dup.remaining()];
            dup.get(bytes);
            return parseString(new String(bytes, StandardCharsets.UTF_8));
        }
        // -----------------------------------------------------------------
        //  String (including CharSequence implementations)
        // -----------------------------------------------------------------
        if (src instanceof CharSequence) {
            return parseString(src.toString());
        }
        // -----------------------------------------------------------------
        //  Date / Timestamp
        // -----------------------------------------------------------------
        if (src instanceof Date) {
            return ((Date) src).getTime() * 1.0;
        }
        // -----------------------------------------------------------------
        //  Calendar
        // -----------------------------------------------------------------
        if (src instanceof Calendar) {
            return ((Calendar) src).getTimeInMillis() * 1.0;
        }
        // -----------------------------------------------------------------
        //  Instant
        // -----------------------------------------------------------------
        if (src instanceof Instant) {
            return ((Instant) src).toEpochMilli() * 1.0;
        }
        // -----------------------------------------------------------------
        //  LocalDateTime – interpret as UTC.
        // -----------------------------------------------------------------
        if (src instanceof LocalDateTime) {
            LocalDateTime ldt = (LocalDateTime) src;
            return ldt.atZone(ZoneOffset.UTC).toInstant().toEpochMilli() * 1.0;
        }
        // -----------------------------------------------------------------
        //  ZonedDateTime – use its instant.
        // -----------------------------------------------------------------
        if (src instanceof ZonedDateTime) {
            return ((ZonedDateTime) src).toInstant().toEpochMilli() * 1.0;
        }
        // -----------------------------------------------------------------
        //  java.sql.Timestamp (subclass of Date, already handled) – kept
        //  for clarity.
        // -----------------------------------------------------------------
        if (src instanceof Timestamp) {
            return ((Timestamp) src).getTime() * 1.0;
        }
        // -----------------------------------------------------------------
        //  AtomicInteger / AtomicLong
        // -----------------------------------------------------------------
        if (src instanceof AtomicInteger) {
            return ((AtomicInteger) src).get() * 1.0;
        }
        if (src instanceof AtomicLong) {
            return ((AtomicLong) src).get() * 1.0;
        }
        // -----------------------------------------------------------------
        //  BigDecimal / BigInteger
        // -----------------------------------------------------------------
        if (src instanceof BigDecimal) {
            return ((BigDecimal) src).doubleValue();
        }
        if (src instanceof BigInteger) {
            return ((BigInteger) src).doubleValue();
        }
        // -----------------------------------------------------------------
        //  Map – look for "_v" or "value" keys.
        // -----------------------------------------------------------------
        if (src instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<Object, Object> map = (Map<Object, Object>) src;
            Object v = map.get("_v");
            if (v == null)
                v = map.get("value");
            if (v == null)
                throw new UnsupportedOperationException("To convert from Map to 'Double' the map must include: [value] or [_v] as key with associated value.");
            return convertToDoubleInternal(v);
        }
        // -----------------------------------------------------------------
        //  Unsupported source type – the test suite expects
        //  UnsupportedOperationException for these cases.
        // -----------------------------------------------------------------
        throw new UnsupportedOperationException("Unsupported conversion, source type [" + src.getClass().getName() + "] target type 'Double'");
    }

    /**
     * Helper that trims the input string and parses it as a double.
     */
    private Double parseString(String s) {
        if (s == null)
            return null;
        String trimmed = s.trim();
        if (trimmed.isEmpty())
            throw new NumberFormatException("Empty string");
        return Double.parseDouble(trimmed);
    }

    /**
     * Public static helper that delegates to the instance method.
     */
//     public static Double convertToDouble(Object src) {
//         return INSTANCE.convertToDoubleInternal(src);
//     }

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
        Map<String, Object> map = Map.of("_v", "55.5");
        Double result = Converter.convertToDouble(map);
        assertEquals(55.5, result, 1e-9);
    }

    @Test
    void convertToDouble_fromUnsupportedType_throwsException() {
        Object unsupported = new Object();
        assertThrows(RuntimeException.class, () -> Converter.convertToDouble(unsupported));
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideBasicConversionCases")
    void convertToDouble_BasicScenarios(Object input, Object expected) {
        if (expected instanceof Class) {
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