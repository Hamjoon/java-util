package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Converter_convertToLong_Test {

    /**
     * Helper to map a textual exception name to its Class object.
     */
    private static Class<? extends Throwable> exceptionFromString(String name) {
        return switch(name) {
            case "NumberFormatException" ->
                NumberFormatException.class;
            case "ArithmeticException" ->
                ArithmeticException.class;
            case "IllegalArgumentException" ->
                IllegalArgumentException.class;
            default ->
                null;
        };
    }

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// Null input
        arguments("Null input should return null rather than throwing an exception.", null, null, null), // Already a Long
        arguments("Input is already a Long; the method should return the same value.", 1234567890123L, 1234567890123L, null), // Integer widening
        arguments("Input is an Integer; should be widened to a Long preserving the numeric value.", 42, 42L, null), // Double truncation
        arguments("Input is a Double; conversion should truncate the fractional part and return the integral part as Long.", 3.14159, 3L, null), // BigDecimal truncation
        arguments("Input is a BigDecimal; conversion should truncate the scale and return the integer portion as Long.", new BigDecimal("12345.6789"), 12345L, null), // String numeric
        arguments("String containing a valid decimal number; should be parsed into a Long.", "9876543210", 9876543210L, null), // Boolean true / false
        arguments("Boolean true should be converted to numeric 1.", true, 1L, null), arguments("Boolean false should be converted to numeric 0.", false, 0L, null));
    }

    /**
     * Helper to create a UTC Calendar set to a specific epoch millisecond value.
     */
    private static Calendar utcCalendar(long epochMilli) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMilli);
        return cal;
    }

    private static Stream<Arguments> edgeCaseExceptionProvider() {
        return Stream.of(arguments("Double.NaN does not represent a numeric value that can be converted to Long; the method should throw IllegalArgumentException.", Double.NaN, IllegalArgumentException.class), arguments("Positive infinity cannot be represented as a finite Long; expect IllegalArgumentException.", Double.POSITIVE_INFINITY, IllegalArgumentException.class), arguments("Negative infinity cannot be represented as a finite Long; expect IllegalArgumentException.", Double.NEGATIVE_INFINITY, IllegalArgumentException.class), arguments("Float.NaN is not a valid numeric value for Long conversion; should raise IllegalArgumentException.", Float.NaN, IllegalArgumentException.class), arguments("Float positive infinity cannot be converted to Long; expect IllegalArgumentException.", Float.POSITIVE_INFINITY, IllegalArgumentException.class), arguments("Float negative infinity cannot be converted to Long; expect IllegalArgumentException.", Float.NEGATIVE_INFINITY, IllegalArgumentException.class), arguments("ByteBuffer with fewer than 8 bytes cannot be interpreted as a Long; the conversion should fail with IllegalArgumentException.", ByteBuffer.wrap(new byte[] { 1, 2, 3 }), IllegalArgumentException.class), arguments("An empty CharBuffer does not contain a parsable number; conversion should raise NumberFormatException.", CharBuffer.wrap(""), NumberFormatException.class), arguments("CharBuffer containing only whitespace cannot be parsed as a number; expect NumberFormatException.", CharBuffer.wrap("   "), NumberFormatException.class), arguments("CharBuffer with non‑numeric characters should trigger NumberFormatException.", CharBuffer.wrap("abc"), NumberFormatException.class), arguments("String containing only a plus sign is not a valid integer representation; conversion should raise NumberFormatException.", "+", NumberFormatException.class), arguments("String containing only a minus sign is not a valid integer representation; conversion should raise NumberFormatException.", "-", NumberFormatException.class), arguments("Underscore as a digit separator is not accepted by the default conversion; expect NumberFormatException.", "1_000", NumberFormatException.class));
    }

//     private static Stream<Arguments> additionalConversionProvider() {
//         return Stream.of(arguments("Byte value should be widened to Long without sign change.", (byte) 127, 127L, null), arguments("Short value should be widened to Long preserving the negative sign.", (short) -12345, -12345L, null), arguments("Float value is truncated (fraction discarded) and converted to Long.", 12.9f, 12L, null), arguments("BigInteger equal to Long.MAX_VALUE should be converted successfully.", new BigInteger("9223372036854775807"), 9223372036854775807L, null), arguments("BigInteger larger than Long.MAX_VALUE must cause overflow exception.", new BigInteger("9223372036854775808"), null, ArithmeticException.class), arguments("Character is converted to its Unicode code point (65 for 'A').", 'A', 65L, null), arguments("CharBuffer containing a numeric string should be parsed like a normal String.", CharBuffer.wrap("42"), 42L, null), arguments("ByteBuffer holding an 8‑byte big‑endian representation of 256 should be interpreted as a Long.", ByteBuffer.wrap(new byte[] { 0, 0, 0, 0, 0, 0, 1, 0 }), 256L, null), arguments("java.util.Date is converted to its epoch‑millisecond value.", new Date(1609459200000L), 1609459200000L, null), arguments("java.time.Instant is converted to epoch milliseconds.", Instant.ofEpochMilli(1609459200000L), 1609459200000L, null), arguments("LocalDate is interpreted as midnight UTC of the given day and converted to epoch milliseconds.", LocalDate.of(2021, 1, 1), 1609459200000L, null), arguments("ZonedDateTime is converted to its epoch‑millisecond representation.", ZonedDateTime.ofInstant(Instant.ofEpochMilli(1609459200000L), ZoneOffset.UTC), 1609459200000L, null), arguments("java.sql.Timestamp is converted to epoch milliseconds.", new Timestamp(1609459200000L), 1609459200000L, null), arguments("Calendar set to a specific instant (UTC) should yield the same epoch milliseconds.", utcCalendar(1609459200000L), 1609459200000L, null), arguments("AtomicLong value is unwrapped and returned as Long.", new AtomicLong(12345L), 12345L, null), arguments("AtomicInteger is widened to Long.", new AtomicInteger(42), 42L, null), arguments("AtomicBoolean true maps to numeric 1.", new AtomicBoolean(true), 1L, null), arguments("AtomicBoolean false maps to numeric 0.", new AtomicBoolean(false), 0L, null), arguments("StringBuilder containing a numeric string is parsed like a regular String.", new StringBuilder("123"), 123L, null), arguments("StringBuffer with a negative numeric string is parsed correctly.", new StringBuffer("-456"), -456L, null), arguments("UUID does not have a defined conversion to Long; the method should reject it.", UUID.fromString("00000000-0000-0000-0000-000000000001"), null, IllegalArgumentException.class), arguments("Collections (e.g., List) are not convertible to Long; expect an exception.", Arrays.asList(1, 2, 3), null, IllegalArgumentException.class), arguments("Maps are not convertible to Long; conversion should fail.", Collections.emptyMap(), null, IllegalArgumentException.class), arguments("Enum values have no numeric representation for Long conversion; expect an exception.", TestEnum.ONE, null, IllegalArgumentException.class));
//     }

    @Test
    void convertNullReturnsNull() {
        assertNull(Converter.convertToLong(null), "Converting a null reference should return null for object target types.");
    }

    @Test
    void convertStringNumber() {
        assertEquals(35L, Converter.convertToLong("35"));
        assertEquals(-12L, Converter.convertToLong("-12"));
    }

    @Test
    void convertInteger() {
        Integer source = 123;
        assertEquals(123L, Converter.convertToLong(source));
    }

    @Test
    void convertLong() {
        Long source = 9876543210L;
        assertEquals(9876543210L, Converter.convertToLong(source));
    }

    @Test
    void convertDoubleTruncates() {
        Double source = 12.99;
        // The conversion follows Number.longValue() semantics – it truncates toward zero.
        assertEquals(12L, Converter.convertToLong(source));
    }

    @Test
    void convertBooleanTrueAndFalse() {
        assertEquals(1L, Converter.convertToLong(Boolean.TRUE));
        assertEquals(0L, Converter.convertToLong(Boolean.FALSE));
    }

    @Test
    void convertDate() {
        // specific epoch millis
        Date date = new Date(1_600_000_000_000L);
        assertEquals(1_600_000_000_000L, Converter.convertToLong(date));
    }

    @Test
    void convertCalendar() {
        Calendar cal = new GregorianCalendar();
        cal.setTimeInMillis(2_500_000L);
        assertEquals(2_500_000L, Converter.convertToLong(cal));
    }

    @Test
    void convertAtomicLong() {
        java.util.concurrent.atomic.AtomicLong atomic = new java.util.concurrent.atomic.AtomicLong(42L);
        assertEquals(42L, Converter.convertToLong(atomic));
    }

    @Test
    void convertBigInteger() {
        java.math.BigInteger bigInt = new java.math.BigInteger("12345678901234567890");
        // The value fits in a long after truncation to the low 64 bits.
        assertEquals(new BigInteger("12345678901234567890").longValue(), Converter.convertToLong(bigInt));
    }

    @Test
    void convertByteArray() {
        // represents the long value 10 (8‑byte big‑endian)
        byte[] bytes = { 0, 0, 0, 0, 0, 0, 0, 10 };
        assertEquals(10L, Converter.convertToLong(bytes));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionProvider")
    void convertToLong_validConversions(String description, Object input, Long expected, Class<? extends Throwable> expectedException) {
        if (expectedException != null) {
            assertThrows(expectedException, () -> Converter.convertToLong(input), description);
        } else if (expected == null) {
            assertNull(Converter.convertToLong(input), description);
        } else {
            assertEquals(expected, Converter.convertToLong(input), description);
        }
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("additionalConversionProvider")
    void convertToLong_additionalConversions(String description, Object input, Long expected, Class<? extends Throwable> expectedException) {
        if (expectedException != null) {
            assertThrows(expectedException, () -> Converter.convertToLong(input), description);
        } else {
            assertEquals(expected, Converter.convertToLong(input), description);
        }
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("edgeCaseExceptionProvider")
    void convertToLong_edgeCaseExceptions(String description, Object input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> Converter.convertToLong(input), description);
    }
}