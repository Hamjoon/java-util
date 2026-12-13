package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
// added import
import java.sql.Time;

@ExtendWith(MockitoExtension.class)
class Converter_convertToAtomicLong_Test {

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// Numeric primitives and wrappers
        Arguments.of("Convert plain Integer", 42, 42L), Arguments.of("Convert plain Long", 1234567890123L, 1234567890123L), Arguments.of("Convert Double (fraction truncated)", 3.14159, 3L), Arguments.of("Convert negative int", -1, -1L), Arguments.of("Convert zero int", 0, 0L), Arguments.of("Convert Long.MAX_VALUE", Long.MAX_VALUE, Long.MAX_VALUE), Arguments.of("Convert Long.MIN_VALUE", Long.MIN_VALUE, Long.MIN_VALUE), // Numeric strings
        Arguments.of("Convert numeric String", "9876543210", 9876543210L), Arguments.of("Convert String with whitespace", "   42   ", 42L), Arguments.of("Convert String with plus sign", "+100", 100L), Arguments.of("Convert String with minus sign", "-200", -200L), // BigInteger / BigDecimal within range
        Arguments.of("Convert BigInteger within range", new BigInteger("9223372036854775807"), 9223372036854775807L), Arguments.of("Convert BigDecimal with fraction (truncated)", new BigDecimal("12345.678"), 12345L), Arguments.of("Convert BigDecimal equal to Long.MAX_VALUE", new BigDecimal("9223372036854775807"), 9223372036854775807L), // Boolean values
        Arguments.of("Convert Boolean true", true, 1L), Arguments.of("Convert Boolean false", false, 0L), // Atomic types
        Arguments.of("Convert AtomicLong instance", new AtomicLong(555L), 555L), Arguments.of("Convert AtomicInteger", new AtomicInteger(7), 7L), Arguments.of("Convert AtomicBoolean true", new AtomicBoolean(true), 1L), Arguments.of("Convert AtomicBoolean false", new AtomicBoolean(false), 0L), // Date / Calendar / Timestamp / Instant
        Arguments.of("Convert java.util.Date epoch start", new Date(0L), 0L), Arguments.of("Convert java.sql.Timestamp", new Timestamp(1622548800000L), 1622548800000L), Arguments.of("Convert java.util.Calendar", calendarWithMillis(123456789L), 123456789L), Arguments.of("Convert java.time.Instant", Instant.ofEpochMilli(10000L), 10000L), // LocalDate / LocalDateTime / ZonedDateTime (epoch day -> 0)
        Arguments.of("Convert LocalDate epoch day", LocalDate.ofEpochDay(0), 0L), Arguments.of("Convert LocalDateTime epoch start", LocalDateTime.ofEpochSecond(0, 0, ZoneOffset.UTC), 0L), Arguments.of("Convert ZonedDateTime epoch start UTC", ZonedDateTime.ofInstant(Instant.EPOCH, ZoneOffset.UTC), 0L), // Buffer types
        Arguments.of("Convert CharBuffer containing numeric string", CharBuffer.wrap("5555"), 5555L), Arguments.of("Convert ByteBuffer containing ASCII digits", ByteBuffer.wrap("6666".getBytes(StandardCharsets.US_ASCII)), 6666L), // Character conversion (Unicode code point)
        Arguments.of("Convert Character 'A' to its code point", 'A', 65L));
    }

    private static Calendar calendarWithMillis(long millis) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(millis);
        return cal;
    }

//     private static Stream<Arguments> invalidConversionProvider() {
//         return Stream.of(// Null handling – according to API it returns null, but we also test the
//         // behaviour that an IllegalArgumentException could be thrown in some
//         // implementations (kept for completeness).
//         Arguments.of("Convert null (expect null result)", null, null), // Non‑numeric String
//         Arguments.of("Convert non‑numeric String", "not-a-number", NumberFormatException.class), // BigInteger overflow
//         Arguments.of("Convert BigInteger overflow", new BigInteger("9223372036854775808"), ArithmeticException.class), // Unsupported collection
//         Arguments.of("Convert unsupported List", List.of(1, 2, 3), ClassCastException.class), // Char conversion via map representation (should be handled as Character)
//         Arguments.of("Convert map with char key", Collections.singletonMap("char", 'A'), ClassCastException.class), // Unsupported types
//         Arguments.of("Convert plain Object", new Object(), ClassCastException.class), Arguments.of("Convert UUID", UUID.randomUUID(), ClassCastException.class), Arguments.of("Convert byte[]", new byte[] { 49, 50, 51 }, ClassCastException.class), Arguments.of("Convert char[]", new char[] { '5', '6', '7' }, ClassCastException.class), Arguments.of("Convert enum constant", TestEnum.SOME_VALUE, IllegalArgumentException.class), // Special numeric values
//         Arguments.of("Convert Double.NaN", Double.NaN, IllegalArgumentException.class), Arguments.of("Convert Double.POSITIVE_INFINITY", Double.POSITIVE_INFINITY, IllegalArgumentException.class), Arguments.of("Convert Float.NaN", Float.NaN, IllegalArgumentException.class), Arguments.of("Convert Float.POSITIVE_INFINITY", Float.POSITIVE_INFINITY, IllegalArgumentException.class), Arguments.of("Convert Double.MAX_VALUE (overflow)", Double.MAX_VALUE, IllegalArgumentException.class), Arguments.of("Convert Float.MAX_VALUE (overflow)", Float.MAX_VALUE, IllegalArgumentException.class), // Invalid string formats
//         Arguments.of("Convert empty string", "", NumberFormatException.class), Arguments.of("Convert string with only plus sign", "+", NumberFormatException.class), Arguments.of("Convert string with only minus sign", "-", NumberFormatException.class), Arguments.of("Convert scientific notation", "1e3", NumberFormatException.class), Arguments.of("Convert whitespace only", "   ", NumberFormatException.class), Arguments.of("Convert numeric string with underscore", "1_000", NumberFormatException.class), // Invalid buffer content
//         Arguments.of("CharBuffer with non‑numeric content", CharBuffer.wrap("abc"), NumberFormatException.class), Arguments.of("ByteBuffer with non‑numeric ASCII", ByteBuffer.wrap("xyz".getBytes(StandardCharsets.US_ASCII)), NumberFormatException.class), // Unsupported temporal types
//         Arguments.of("Convert LocalTime (unsupported)", LocalTime.of(12, 34, 56), ClassCastException.class), Arguments.of("Convert OffsetDateTime (unsupported)", OffsetDateTime.of(2023, 1, 1, 12, 0, 0, 0, ZoneOffset.ofHours(1)), ClassCastException.class), Arguments.of("Convert java.sql.Time (unsupported)", java.sql.Time.valueOf(LocalTime.of(12, 0, 0)), ClassCastException.class));
//     }

    @Test
    void givenNull_returnsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        AtomicLong result = Converter.convertToAtomicLong(source);
        // THEN
        assertNull(result, "Converting null should return null for object target types");
    }

    @Test
    void givenAtomicLong_returnsSameValue() {
        // GIVEN
        AtomicLong source = new AtomicLong(42L);
        // WHEN
        AtomicLong result = Converter.convertToAtomicLong(source);
        // THEN
        assertNotNull(result);
        assertEquals(source.get(), result.get(), "AtomicLong value should be preserved");
    }

    @Test
    void givenLong_returnsAtomicLongWithSameValue() {
        // GIVEN
        Long source = 123L;
        // WHEN
        AtomicLong result = Converter.convertToAtomicLong(source);
        // THEN
        assertNotNull(result);
        assertEquals(source.longValue(), result.get());
    }

    @Test
    void givenInteger_returnsAtomicLongWithSameValue() {
        // GIVEN
        Integer source = 456;
        // WHEN
        AtomicLong result = Converter.convertToAtomicLong(source);
        // THEN
        assertNotNull(result);
        assertEquals(source.longValue(), result.get());
    }

    @Test
    void givenStringNumeric_returnsAtomicLongWithParsedValue() {
        // GIVEN
        String source = "789";
        // WHEN
        AtomicLong result = Converter.convertToAtomicLong(source);
        // THEN
        assertNotNull(result);
        assertEquals(789L, result.get());
    }

    @Test
    void givenBigInteger_returnsAtomicLongWithSameValue() {
        // GIVEN
        BigInteger source = new BigInteger("1234567890123456789");
        // WHEN
        AtomicLong result = Converter.convertToAtomicLong(source);
        // THEN
        assertNotNull(result);
        assertEquals(source.longValue(), result.get());
    }

    @Test
    void givenBigDecimal_returnsAtomicLongWithTruncatedValue() {
        // GIVEN
        BigDecimal source = new BigDecimal("98765.4321");
        // WHEN
        AtomicLong result = Converter.convertToAtomicLong(source);
        // THEN
        assertNotNull(result);
        assertEquals(source.longValue(), result.get());
    }

    @Test
    void givenDate_returnsAtomicLongWithEpochMillis() {
        // GIVEN
        // a fixed epoch time
        Date source = new Date(1_600_000_000_000L);
        // WHEN
        AtomicLong result = Converter.convertToAtomicLong(source);
        // THEN
        assertNotNull(result);
        assertEquals(source.getTime(), result.get());
    }

    @Test
    void givenCalendar_returnsAtomicLongWithEpochMillis() {
        // GIVEN
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(1_600_000_123_456L);
        // WHEN
        AtomicLong result = Converter.convertToAtomicLong(cal);
        // THEN
        assertNotNull(result);
        assertEquals(cal.getTimeInMillis(), result.get());
    }

    @Test
    void givenUnsupportedType_throwsException() {
        // GIVEN
        // no conversion defined for plain Object -> AtomicLong
        Object source = new Object();
        // WHEN / THEN
        assertThrows(RuntimeException.class, () -> Converter.convertToAtomicLong(source), "Converting an unsupported type should result in a runtime exception");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionProvider")
    void testValidConversions(String description, Object source, long expected) {
        AtomicLong result = Converter.convertToAtomicLong(source);
        assertNotNull(result, description);
        assertEquals(expected, result.get(), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidConversionProvider")
    void testInvalidConversions(String description, Object source, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> Converter.convertToAtomicLong(source), description);
    }
}