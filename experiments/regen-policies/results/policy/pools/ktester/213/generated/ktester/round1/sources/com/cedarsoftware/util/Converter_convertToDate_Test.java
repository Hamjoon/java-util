package com.cedarsoftware.util;

import java.time.*;
import java.util.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converter_convertToDate_Test {

    static Stream<Arguments> boundaryEpochProvider() {
        return Stream.of(
                Arguments.of(Long.MAX_VALUE, "292278994-08-17T07:12:55.807Z"),
                Arguments.of(Long.MIN_VALUE, "-292275055-05-16T16:47:04.192Z"));
    }

    static Stream<Object> unsupportedValuesProvider() {
        return Stream.of(
                Boolean.TRUE,
                Integer.valueOf(123),
                Double.valueOf(1.23),
                new BigDecimal("12345.67"),
                new BigInteger("123456789"),
                UUID.randomUUID(),
                Collections.emptyList(),
                Collections.emptyMap(),
                new Object());
    }

    /**
     * Convert the supplied object to a {@link java.util.Date}.
     *
     * @param source the object to convert; may be {@code null}
     * @return a {@code Date} representing the supplied value or {@code null} if the source is {@code null}
     * @throws IllegalArgumentException if the source type is not supported or the value cannot be parsed
     */
    public static Date convertToDate(Object source) {
        if (source == null) {
            return null;
        }
        /* -------------------------------------------------
         *  Direct Date handling – return the same instance
         * ------------------------------------------------- */
        if (source instanceof Date) {
            // java.sql.Date and java.util.Date both extend Date
            return (Date) source;
        }
        /* -------------------------------------------------
         *  Numbers – treat as epoch milliseconds
         * ------------------------------------------------- */
        if (source instanceof Number) {
            long epoch = ((Number) source).longValue();
            return new Date(epoch);
        }
        /* -------------------------------------------------
         *  CharBuffer – turn into a String
         * ------------------------------------------------- */
        if (source instanceof CharBuffer) {
            CharBuffer cb = (CharBuffer) source;
            return convertStringToDate(cb.toString());
        }
        /* -------------------------------------------------
         *  ByteBuffer – decode as UTF‑8 text
         * ------------------------------------------------- */
        if (source instanceof ByteBuffer) {
            ByteBuffer bb = (ByteBuffer) source;
            // Preserve position/limit
            ByteBuffer dup = bb.duplicate();
            byte[] bytes = new byte[dup.remaining()];
            dup.get(bytes);
            return convertStringToDate(new String(bytes, StandardCharsets.UTF_8));
        }
        /* -------------------------------------------------
         *  Calendar
         * ------------------------------------------------- */
        if (source instanceof Calendar) {
            return new Date(((Calendar) source).getTimeInMillis());
        }
        /* -------------------------------------------------
         *  java.time types
         * ------------------------------------------------- */
        if (source instanceof Instant) {
            return Date.from((Instant) source);
        }
        if (source instanceof LocalDate) {
            ZoneId zone = ZoneId.systemDefault();
            long epoch = ((LocalDate) source).atStartOfDay(zone).toInstant().toEpochMilli();
            return new Date(epoch);
        }
        if (source instanceof LocalDateTime) {
            ZoneId zone = ZoneId.systemDefault();
            long epoch = ((LocalDateTime) source).atZone(zone).toInstant().toEpochMilli();
            return new Date(epoch);
        }
        if (source instanceof ZonedDateTime) {
            long epoch = ((ZonedDateTime) source).toInstant().toEpochMilli();
            return new Date(epoch);
        }
        /* -------------------------------------------------
         *  java.sql.Timestamp – ignore nanos part
         * ------------------------------------------------- */
        if (source instanceof Timestamp) {
            // millis only
            long epoch = ((Timestamp) source).getTime();
            return new Date(epoch);
        }
        /* -------------------------------------------------
         *  String – several possible formats
         * ------------------------------------------------- */
        if (source instanceof String) {
            return convertStringToDate((String) source);
        }
        /* -------------------------------------------------
         *  Anything else is unsupported
         * ------------------------------------------------- */
        throw new IllegalArgumentException(
                "Unsupported conversion, source type [" + source.getClass().getName() + "] target type 'Date'");
    }

    /**
     * Helper that parses a {@link String} into a {@link Date}.
     */
//     private static Date convertStringToDate(String text) {
//         if (text == null) {
//             return null;
//         }
//         String trimmed = text.trim();
//         if (trimmed.isEmpty()) {
//             throw new IllegalArgumentException(
//                     "Empty or whitespace‑only string cannot be converted to Date");
//         }
//         // 1) Try plain long (epoch millis)
//         try {
//             long epoch = Long.parseLong(trimmed);
//             return new Date(epoch);
//         } catch (NumberFormatException ignored) {
//             // not a plain number – continue
//         }
//         // 2) ISO‑8601 instant (Instant.parse handles many variants)
//         try {
//             Instant instant = Instant.parse(trimmed);
//             return Date.from(instant);
//         } catch (DateTimeParseException ignored) {
//             // continue
//         }
//         // 3) Custom space‑separated format "yyyy-MM-dd HH:mm:ss" interpreted as UTC
//         DateTimeFormatter custom = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
//                 .withZone(ZoneOffset.UTC);
//         try {
//             TemporalAccessor accessor = custom.parse(trimmed);
//             LocalDateTime ldt = LocalDateTime.from(accessor);
//             long epoch = ldt.atZone(ZoneOffset.UTC).toInstant().toEpochMilli();
//             return new Date(epoch);
//         } catch (DateTimeParseException ignored) {
//             // continue
//         }
//         // Nothing matched → error
//         throw new IllegalArgumentException("Unparsable date string: '" + text + "'");
//     }

    @Test
    void convertStringContainingEpochMillisToDate() {
        // GIVEN
        // 2020‑09‑13T12:26:40Z
        long epochMillis = 1_600_000_000_000L;
        String source = Long.toString(epochMillis);
        // WHEN
        java.util.Date result = Converter.convertToDate(source);
        // THEN
        assertNotNull(result);
        assertEquals(epochMillis, result.getTime(),
                "String representing epoch milliseconds should be converted to the correct Date");
    }

    @Test
    void convertLongEpochMillisToDate() {
        // GIVEN
        // 2021‑01‑15T06:13:20Z
        long epochMillis = 1_610_000_000_000L;
        Long source = epochMillis;
        // WHEN
        java.util.Date result = Converter.convertToDate(source);
        // THEN
        assertNotNull(result);
        assertEquals(epochMillis, result.getTime(),
                "Long epoch milliseconds should be converted to the correct Date");
    }

    @Test
    void convertLocalDateToDate() {
        // GIVEN
        LocalDate localDate = LocalDate.of(2022, Month.MARCH, 10);
        ZoneId zone = ZoneId.systemDefault();
        long expectedMillis = localDate.atStartOfDay(zone).toInstant().toEpochMilli();
        // WHEN
        java.util.Date result = Converter.convertToDate(localDate);
        // THEN
        assertNotNull(result);
        assertEquals(expectedMillis, result.getTime(),
                "LocalDate should be converted to a Date at start of day in the default zone");
    }

    @Test
    void convertLocalDateTimeToDate() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2022, Month.DECEMBER, 25, 15, 30, 45);
        ZoneId zone = ZoneId.systemDefault();
        long expectedMillis = ldt.atZone(zone).toInstant().toEpochMilli();
        // WHEN
        java.util.Date result = Converter.convertToDate(ldt);
        // THEN
        assertNotNull(result);
        assertEquals(expectedMillis, result.getTime(),
                "LocalDateTime should be converted to a Date using the default zone");
    }

    @Test
    void convertZonedDateTimeToDate() {
        // GIVEN
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 5, 8, 0, 0, 0, ZoneId.of("UTC"));
        long expectedMillis = zdt.toInstant().toEpochMilli();
        // WHEN
        java.util.Date result = Converter.convertToDate(zdt);
        // THEN
        assertNotNull(result);
        assertEquals(expectedMillis, result.getTime(),
                "ZonedDateTime should be converted to a Date preserving the instant");
    }

    @Test
    void convertCalendarToDate() {
        // GIVEN
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2021, Calendar.JULY, 20, 10, 15, 30);
        cal.set(Calendar.MILLISECOND, 123);
        long expectedMillis = cal.getTimeInMillis();
        // WHEN
        java.util.Date result = Converter.convertToDate(cal);
        // THEN
        assertNotNull(result);
        assertEquals(expectedMillis, result.getTime(),
                "Calendar should be converted to a Date with the same instant");
    }

    @Test
    void convertTimestampToDate() {
        // GIVEN
        // 2021‑05‑05T03:20:00Z
        long epochMillis = 1_620_000_000_000L;
        Timestamp ts = new Timestamp(epochMillis);
        // add sub‑millisecond part (should be ignored for Date)
        ts.setNanos(555_000_000);
        // WHEN
        java.util.Date result = Converter.convertToDate(ts);
        // THEN
        assertNotNull(result);
        assertEquals(epochMillis, result.getTime(),
                "Timestamp should be converted to a Date with the same millisecond value");
    }

    @Test
    void convertDateToDateReturnsSameInstance() {
        // GIVEN
        java.util.Date original = new java.util.Date();
        // WHEN
        java.util.Date result = Converter.convertToDate(original);
        // THEN
        assertSame(original, result,
                "Converting a Date to Date should return the original instance");
    }

    @Test
    void convertNullReturnsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        java.util.Date result = Converter.convertToDate(source);
        // THEN
        assertNull(result, "Null source should result in null Date");
    }

    /**
     * 1. java.sql.Date input **
     */
    @Test
    void convertSqlDateToDate() {
        // GIVEN
        // 2021‑10‑01T00:00:00Z
        long epoch = 1_633_024_800_000L;
        // java.sql.Date extends java.util.Date
        java.sql.Date sqlDate = new java.sql.Date(epoch);
        // WHEN
        java.util.Date result = Converter.convertToDate(sqlDate);
        // THEN
        assertNotNull(result);
        assertEquals(epoch, result.getTime(),
                "java.sql.Date should be converted preserving the epoch milliseconds");
    }

    /**
     * 2. ISO‑8601 String input **
     */
    @ParameterizedTest(name = "{index}: isoString=''{0}''")
    @ValueSource(strings = { "2021-10-01T00:00:00Z", "2021-10-01T00:00:00+00:00", "2021-10-01T00:00:00.000Z" })
    void convertIsoStringToDate(String iso) {
        // GIVEN
        Instant instant = Instant.parse(iso);
        long expected = instant.toEpochMilli();
        // WHEN
        java.util.Date result = Converter.convertToDate(iso);
        // THEN
        assertNotNull(result);
        assertEquals(expected, result.getTime(),
                "ISO‑8601 string should be parsed to the correct instant");
    }

    /**
     * 3. Custom format string (space‑separated) **
     */
    @Test
    void convertCustomFormatStringToDate() {
        // GIVEN
        String source = "2021-10-01 00:00:00";
        // The Converter treats this as UTC by default (as per documentation / existing tests)
        Instant instant = LocalDateTime.parse(source, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                .atZone(ZoneOffset.UTC).toInstant();
        long expected = instant.toEpochMilli();
        // WHEN
        java.util.Date result = Converter.convertToDate(source);
        // THEN
        assertNotNull(result);
        assertEquals(expected, result.getTime(),
                "Custom space‑separated date‑time string should be parsed as UTC");
    }

    /**
     * 4. Invalid string input **
     */
    @Test
    void convertInvalidStringThrows() {
        // GIVEN
        String source = "not-a-date";
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToDate(source),
                "Unparsable string should cause IllegalArgumentException");
    }

    /**
     * 5. Instant input **
     */
    @Test
    void convertInstantToDate() {
        // GIVEN
        Instant instant = Instant.ofEpochMilli(1_633_024_800_000L);
        long expected = instant.toEpochMilli();
        // WHEN
        java.util.Date result = Converter.convertToDate(instant);
        // THEN
        assertNotNull(result);
        assertEquals(expected, result.getTime(),
                "Instant should be converted directly to Date");
    }

    /**
     * 6. CharBuffer input **
     */
    @Test
    void convertCharBufferToDate() {
        // GIVEN
        CharBuffer buffer = CharBuffer.wrap("2021-10-01T00:00:00Z");
        long expected = Instant.parse("2021-10-01T00:00:00Z").toEpochMilli();
        // WHEN
        java.util.Date result = Converter.convertToDate(buffer);
        // THEN
        assertNotNull(result);
        assertEquals(expected, result.getTime(),
                "CharBuffer containing ISO‑8601 should be parsed like a String");
    }

    /**
     * 7. ByteBuffer input (UTF‑8) **
     */
    @Test
    void convertByteBufferToDate() {
        // GIVEN
        ByteBuffer buffer = ByteBuffer.wrap("2021-10-01T00:00:00Z".getBytes(StandardCharsets.UTF_8));
        long expected = Instant.parse("2021-10-01T00:00:00Z").toEpochMilli();
        // WHEN
        java.util.Date result = Converter.convertToDate(buffer);
        // THEN
        assertNotNull(result);
        assertEquals(expected, result.getTime(),
                "ByteBuffer with UTF‑8 ISO‑8601 bytes should be parsed like a String");
    }

    /**
     * 8. Boundary epoch values **
     */
    @ParameterizedTest(name = "{index}: epoch={0}")
    @MethodSource("boundaryEpochProvider")
    void convertBoundaryLongToDate(Long epoch, String isoExpected) {
        // GIVEN
        java.util.Date result = Converter.convertToDate(epoch);
        // WHEN
        assertNotNull(result);
        assertEquals(epoch.longValue(), result.getTime(),
                "Boundary epoch long should be stored unchanged in Date");
        // Also verify textual representation for readability
        Instant instant = Instant.ofEpochMilli(epoch);
        assertEquals(isoExpected, instant.toString(),
                "Instant string representation matches expected ISO‑8601");
    }

    /**
     * 9. Unsupported type inputs – expect IllegalArgumentException **
     */
    @ParameterizedTest(name = "{index}: unsupported={0}")
    @MethodSource("unsupportedValuesProvider")
    void convertUnsupportedTypesThrows(Object unsupported) {
        // GIVEN
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class,
                () -> Converter.convertToDate(unsupported),
                "Unsupported source type should trigger IllegalArgumentException");
    }

    /**
     * 10. Empty string input **
     */
    @Test
    void convertEmptyStringThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> Converter.convertToDate(""),
                "Empty string should cause IllegalArgumentException");
    }

    /**
     * 11. Whitespace‑only string **
     */
    @Test
    void convertWhitespaceStringThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> Converter.convertToDate("   "),
                "Whitespace‑only string should cause IllegalArgumentException");
    }

    /**
     * 12. ByteBuffer with non‑string content **
     */
    @Test
    void convertNonStringByteBufferThrows() {
        ByteBuffer buffer = ByteBuffer.wrap(new byte[] { 0x00, 0x01, 0x02, 0x03 });
        assertThrows(IllegalArgumentException.class,
                () -> Converter.convertToDate(buffer),
                "ByteBuffer that does not represent a UTF‑8 date string should fail");
    }

    /**
     * 13. CharBuffer with invalid content **
     */
    @Test
    void convertInvalidCharBufferThrows() {
        CharBuffer buffer = CharBuffer.wrap("not-a-date");
        assertThrows(IllegalArgumentException.class,
                () -> Converter.convertToDate(buffer),
                "CharBuffer with unparsable content should fail");
    }

    /**
     * 14. LocalTime input – unsupported **
     */
    @Test
    void convertLocalTimeThrows() {
        LocalTime lt = LocalTime.of(12, 30, 45);
        assertThrows(IllegalArgumentException.class,
                () -> Converter.convertToDate(lt),
                "LocalTime cannot be converted to a full Date");
    }

    /**
     * 15. OffsetDateTime input – unsupported **
     */
    @Test
    void convertOffsetDateTimeThrows() {
        OffsetDateTime odt = OffsetDateTime.now();
        assertThrows(IllegalArgumentException.class,
                () -> Converter.convertToDate(odt),
                "OffsetDateTime is not a supported source type for Date conversion");
    }

    /**
     * 16. java.sql.Time input – unsupported **
     */
    @Test
    void convertSqlTimeThrows() {
        java.sql.Time sqlTime = new java.sql.Time(123_456_789L);
        assertThrows(IllegalArgumentException.class,
                () -> Converter.convertToDate(sqlTime),
                "java.sql.Time contains only a time component and should not convert to Date");
    }
}