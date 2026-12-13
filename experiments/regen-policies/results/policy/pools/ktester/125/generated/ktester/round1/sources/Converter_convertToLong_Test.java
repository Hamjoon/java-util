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
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Converter_convertToLong_Test {

    /**
     * Provides normal (successful) conversion cases.
     */
    private static Stream<Arguments> normalCasesProvider() {
        return Stream.of(// null → null
        Arguments.of(null, null), // Long instance (should be returned unchanged)
        Arguments.of(123L, 123L), // Integer → Long
        Arguments.of(42, 42L), // Short (represented as Integer in JSON) → Long
        Arguments.of(5, 5L), // Byte (represented as Integer) → Long
        Arguments.of(-7, -7L), // BigInteger → Long
        Arguments.of(new BigInteger("1234567890123456789"), 1234567890123456789L), // BigDecimal → Long (fraction truncated)
        Arguments.of(new BigDecimal("123.456"), 123L), // Double → Long (truncated)
        Arguments.of(99.99, 99L), // Float → Long (truncated)
        Arguments.of(-12.34f, -12L), // Numeric String → Long
        Arguments.of("9876543210", 9876543210L), // String with whitespace → Long
        Arguments.of("  42 ", 42L), // String with explicit plus sign → Long
        Arguments.of("+15", 15L), // String with minus sign → Long
        Arguments.of("-8", -8L), // Boolean true → 1
        Arguments.of(true, 1L), // Boolean false → 0
        Arguments.of(false, 0L), // Character '7' → Unicode code point 55
        Arguments.of('7', 55L), // Date → epoch milliseconds
        Arguments.of(new Date(1609459200000L), 1609459200000L), // Calendar → epoch milliseconds
        Arguments.of(createCalendar(1609459200000L), 1609459200000L), // Instant → epoch milliseconds
        Arguments.of(Instant.ofEpochMilli(1609459200000L), 1609459200000L), // AtomicLong → its long value
        Arguments.of(new AtomicLong(77L), 77L), // AtomicInteger → widened to long
        Arguments.of(new AtomicInteger(5), 5L), // CharBuffer containing numeric string → parsed
        Arguments.of(CharBuffer.wrap("123"), 123L), // ByteBuffer containing ASCII digits → parsed
        Arguments.of(ByteBuffer.wrap("456".getBytes(StandardCharsets.US_ASCII)), 456L), // ZonedDateTime → epoch milliseconds (2023‑01‑01T00:00Z[UTC])
        Arguments.of(ZonedDateTime.parse("2023-01-01T00:00Z[UTC]"), 1672531200000L));
    }

    /**
     * Provides cases that are expected to throw {@link IllegalArgumentException}.
     */
    private static Stream<Arguments> exceptionCasesProvider() {
        return Stream.of(// Non‑numeric string
        Arguments.of("abc", IllegalArgumentException.class), // LocalDateTime (unsupported)
        Arguments.of(LocalDateTime.parse("2023-01-01T00:00"), IllegalArgumentException.class), // UUID (unsupported)
        Arguments.of(UUID.fromString("123e4567-e89b-12d3-a456-426614174000"), IllegalArgumentException.class), // Collection (unsupported)
        Arguments.of(List.of(1, 2, 3), IllegalArgumentException.class), // Empty string
        Arguments.of("", IllegalArgumentException.class), // Whitespace only
        Arguments.of("   ", IllegalArgumentException.class), // Mixed alphanumeric string
        Arguments.of("12a34", IllegalArgumentException.class), // Overflow beyond Long.MAX_VALUE
        Arguments.of("9223372036854775808", IllegalArgumentException.class), // Underflow beyond Long.MIN_VALUE
        Arguments.of("-9223372036854775809", IllegalArgumentException.class), // CharBuffer with non‑numeric content
        Arguments.of(CharBuffer.wrap("abc"), IllegalArgumentException.class), // ByteBuffer with non‑numeric ASCII bytes
        Arguments.of(ByteBuffer.wrap("xyz".getBytes(StandardCharsets.US_ASCII)), IllegalArgumentException.class), // AtomicBoolean (unsupported)
        Arguments.of(new java.util.concurrent.atomic.AtomicBoolean(true), IllegalArgumentException.class), // LocalDate (unsupported)
        Arguments.of(LocalDate.parse("2023-01-01"), IllegalArgumentException.class), // Timestamp (unsupported)
        Arguments.of(new Timestamp(1609459200000L), IllegalArgumentException.class));
    }

    /**
     * Creates a {@link Calendar} instance with the given epoch milliseconds.
     */
    private static Calendar createCalendar(long epochMillis) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMillis);
        return cal;
    }

    /**
     * Safe string representation for debugging messages (handles nulls).
     */
    private static String safeToString(Object obj) {
        if (obj == null)
            return "null";
        if (obj instanceof CharSequence)
            return "\"" + obj + "\"";
        return obj.getClass().getSimpleName() + "@" + Integer.toHexString(System.identityHashCode(obj)) + " (" + obj.toString() + ")";
    }

    @Test
    void convertStringToLong() {
        Long result = Converter.convertToLong("12345");
        assertEquals(12345L, result);
    }

    @Test
    void convertIntegerToLong() {
        Long result = Converter.convertToLong(678);
        assertEquals(678L, result);
    }

    @Test
    void convertLongToLong() {
        Long source = 9_876_543_210L;
        Long result = Converter.convertToLong(source);
        // should return the same instance for Long
        assertSame(source, result);
    }

    @Test
    void convertDoubleToLong() {
        // Converter truncates toward zero for floating‑point numbers
        Long result = Converter.convertToLong(12.99);
        assertEquals(12L, result);
    }

    @Test
    void convertBooleanTrueToLong() {
        Long result = Converter.convertToLong(true);
        assertEquals(1L, result);
    }

    @Test
    void convertBooleanFalseToLong() {
        Long result = Converter.convertToLong(false);
        assertEquals(0L, result);
    }

    @Test
    void convertNullReturnsNull() {
        Long result = Converter.convertToLong(null);
        assertNull(result);
    }

    @Test
    void convertDateToLong() {
        Date now = new Date();
        Long result = Converter.convertToLong(now);
        assertEquals(now.getTime(), result);
    }

    @Test
    void convertCalendarToLong() {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(1_610_000_000_000L);
        Long result = Converter.convertToLong(cal);
        assertEquals(cal.getTimeInMillis(), result);
    }

    @Test
    void convertBigDecimalToLong() {
        BigDecimal bd = new BigDecimal("123456789.987");
        Long result = Converter.convertToLong(bd);
        assertEquals(123456789L, result);
    }

    @Test
    void convertBigIntegerToLong() {
        BigInteger bi = new BigInteger("9876543210");
        Long result = Converter.convertToLong(bi);
        assertEquals(9876543210L, result);
    }

    @Test
    void convertMapWithValueKeyToLong() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", "555");
        Long result = Converter.convertToLong(map);
        assertEquals(555L, result);
    }

    @ParameterizedTest(name = "[{index}] convertToLong({0}) ⇒ {1}")
    @MethodSource("normalCasesProvider")
    void testConvertToLongNormalCases(Object input, Long expected) {
        Long result = Converter.convertToLong(input);
        assertEquals(expected, result, () -> "Conversion of " + safeToString(input) + " should yield " + expected);
    }

    @ParameterizedTest(name = "[{index}] convertToLong({0}) throws {1}")
    @MethodSource("exceptionCasesProvider")
    void testConvertToLongExceptionCases(Object input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> Converter.convertToLong(input), () -> "Conversion of " + safeToString(input) + " should throw " + expectedException.getSimpleName());
    }
}
