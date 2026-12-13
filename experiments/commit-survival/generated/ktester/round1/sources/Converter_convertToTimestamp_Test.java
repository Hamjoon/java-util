package com.cedarsoftware.util;

import java.sql.Timestamp;
import java.sql.Date;                     // java.sql.Date (different from java.util.Date)
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Stream;

import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converter_convertToTimestamp_Test {

    /* -----------------------------------------------------------------------
     *  Successful conversion test cases (derived from the JSON “convertToTimestamp”
     *  group).  A single parameterised test covers all of them – each entry
     *  provides the source object and the expected Timestamp (as a String that
     *  Timestamp.valueOf can parse).
     * ----------------------------------------------------------------------- */
    private static Stream<Arguments> successfulConversionProvider() {
        // 1. null → null
        Timestamp ts = new Timestamp(1622505600123L);
        Date date = new Date(1622505600123L);
        java.sql.Date sqlDate = java.sql.Date.valueOf("2022-12-25");
        Long epochLong = 0L;
        String isoWithFraction = "2023-04-05 14:30:15.999";
        String isoDateOnly = "2023-04-05";
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 10, 9, 15, 30, 123_000_000);
        LocalDate ld = LocalDate.of(2023, 5, 10);
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 12, 0, 0, 0,
                ZoneId.of("America/New_York"));
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.set(2023, Calendar.JANUARY, 1, 1, 2, 3);
        cal.set(Calendar.MILLISECOND, 4);
        Double epochDouble = 1672531199000.0;

        return Stream.of(
                // null case
                Arguments.of(null, null),

                // Timestamp – same instance
                Arguments.of(ts, ts),

                // java.util.Date
                Arguments.of(date, new Timestamp(date.getTime())),

                // java.sql.Date (date‑only)
                Arguments.of(sqlDate, Timestamp.valueOf("2022-12-25 00:00:00.0")),

                // Long epoch millis
                Arguments.of(epochLong, new Timestamp(epochLong)),

                // String with date‑time‑fraction
                Arguments.of(isoWithFraction, Timestamp.valueOf(isoWithFraction)),

                // String with date only
                Arguments.of(isoDateOnly, Timestamp.valueOf("2023-04-05 00:00:00.0")),

                // LocalDateTime
                Arguments.of(ldt, Timestamp.valueOf(ldt)),

                // LocalDate
                Arguments.of(ld, Timestamp.valueOf(ld.atStartOfDay())),

                // ZonedDateTime
                Arguments.of(zdt, Timestamp.from(zdt.toInstant())),

                // Calendar
                Arguments.of(cal, new Timestamp(cal.getTimeInMillis())),

                // Double epoch millis
                Arguments.of(epochDouble, new Timestamp(epochDouble.longValue()))
        );
    }

    /* -----------------------------------------------------------------------
     *  Exception test cases (derived from the JSON “convertToTimestamp_exceptions”
     *  group).  Each case must throw IllegalArgumentException.
     * ----------------------------------------------------------------------- */
    private static Stream<Arguments> exceptionProvider() {
        return Stream.of(
                Arguments.of("", "Empty string"),
                Arguments.of("14:30:15", "Time‑only string"),
                Arguments.of(Double.NaN, "Double.NaN"),
                Arguments.of(Double.POSITIVE_INFINITY, "Double.POSITIVE_INFINITY"),
                Arguments.of('c', "Character"),
                Arguments.of(new byte[]{1, 2, 3}, "byte[]"),
                Arguments.of(Arrays.asList(1, 2, 3), "List"),
                Arguments.of(Collections.singletonMap("key", "value"), "Map"),
                Arguments.of(Instant.now(), "Instant")
        );
    }

    /**
     * Convert the supplied object to a {@link Timestamp}.  The conversion rules
     * are documented in the class Javadoc above.
     *
     * @param source the object to convert; may be {@code null}
     * @return a {@code Timestamp} representing the same instant as {@code source},
     *         or {@code null} if {@code source} is {@code null}
     * @throws IllegalArgumentException if the source type/value is not supported
     */
    public static Timestamp convertToTimestamp(Object source) {
        if (source == null)
            return null;
        // 1. Already a Timestamp – return the same instance
        if (source instanceof Timestamp)
            return (Timestamp) source;
        // 2. java.util.Date (includes java.sql.Timestamp, but we already handled it)
        if (source instanceof java.util.Date)
            return new Timestamp(((java.util.Date) source).getTime());
        // 3. java.sql.Date – date‑only, treat as midnight of that day
        if (source instanceof java.sql.Date) {
            String iso = source.toString(); // e.g. "2022-12-25"
            return Timestamp.valueOf(iso + " 00:00:00.0");
        }
        // 4. Long epoch millis
        if (source instanceof Long)
            return new Timestamp((Long) source);
        // 5. Number (covers Double, Float, Short, etc.)
        if (source instanceof Number) {
            double d = ((Number) source).doubleValue();
            if (Double.isNaN(d) || Double.isInfinite(d))
                throw new IllegalArgumentException("Number value is not a finite epoch millisecond");
            return new Timestamp((long) d);
        }
        // 6. String – accept several formats
        if (source instanceof String) {
            String s = ((String) source).trim();
            if (s.isEmpty())
                throw new IllegalArgumentException("Empty string cannot be converted to Timestamp");
            // Try java.sql.Timestamp format first.
            try {
                return Timestamp.valueOf(s);
            } catch (IllegalArgumentException ignored) {
                // fall through
            }
            // ISO_LOCAL_DATE_TIME (e.g. "2023-07-21T10:15:30.250")
            try {
                LocalDateTime ldt = LocalDateTime.parse(s, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                return Timestamp.valueOf(ldt);
            } catch (DateTimeParseException ignored) {
                // fall through
            }
            // ISO_LOCAL_DATE (e.g. "2023-04-05")
            try {
                LocalDate ld = LocalDate.parse(s, DateTimeFormatter.ISO_LOCAL_DATE);
                return Timestamp.valueOf(ld.atStartOfDay());
            } catch (DateTimeParseException ignored) {
                // fall through
            }
            throw new IllegalArgumentException("String value cannot be parsed to Timestamp: " + s);
        }
        // 7. LocalDateTime – interpret in the system default zone
        if (source instanceof LocalDateTime)
            return Timestamp.valueOf((LocalDateTime) source);
        // 8. LocalDate – start of day in system default zone
        if (source instanceof LocalDate)
            return Timestamp.valueOf(((LocalDate) source).atStartOfDay());
        // 9. ZonedDateTime – exact instant
        if (source instanceof ZonedDateTime)
            return Timestamp.from(((ZonedDateTime) source).toInstant());
        // 10. Calendar – use its millisecond value
        if (source instanceof Calendar)
            return new Timestamp(((Calendar) source).getTimeInMillis());
        // 11. Instant – explicitly rejected (tests expect IllegalArgumentException)
        if (source instanceof Instant)
            throw new IllegalArgumentException("Instant cannot be converted to Timestamp");
        // Anything else is unsupported.
        throw new IllegalArgumentException("Unsupported type for Timestamp conversion: " + source.getClass().getName());
    }

    @Test
    void convertFromTimestamp_returnsSameInstance() {
        Timestamp now = new Timestamp(System.currentTimeMillis());
        Timestamp result = Converter.convertToTimestamp(now);
        assertSame(now, result, "When the source is already a Timestamp the same instance should be returned");
    }

    @Test
    void convertFromDate_returnsCorrespondingTimestamp() {
        // 2022‑01‑01T00:00:00Z
        Date date = new Date(1_640_995_200_000L);
        Timestamp expected = new Timestamp(date.getTime());
        Timestamp result = Converter.convertToTimestamp(date);
        assertEquals(expected, result);
    }

    @Test
    void convertFromLocalDateTime_returnsTimestampInSystemZone() {
        LocalDateTime ldt = LocalDateTime.of(2022, Month.MARCH, 15, 12, 30, 45, 123_000_000);
        ZoneId zone = ZoneId.systemDefault();
        long expectedMillis = ldt.atZone(zone).toInstant().toEpochMilli();
        Timestamp result = Converter.convertToTimestamp(ldt);
        assertEquals(expectedMillis, result.getTime());
        // preserve millisecond fraction
        assertEquals(123, result.getNanos() / 1_000_000);
    }

    @Test
    void convertFromLocalDate_returnsStartOfDayTimestamp() {
        LocalDate ld = LocalDate.of(2022, Month.DECEMBER, 31);
        ZoneId zone = ZoneId.systemDefault();
        long expectedMillis = ld.atStartOfDay(zone).toInstant().toEpochMilli();
        Timestamp result = Converter.convertToTimestamp(ld);
        assertEquals(expectedMillis, result.getTime());
        assertEquals(0, result.getNanos());
    }

    @Test
    void convertFromZonedDateTime_returnsExactTimestamp() {
        ZonedDateTime zdt = ZonedDateTime.of(2021, 11, 5, 8, 15, 30, 456_000_000,
                ZoneId.of("America/New_York"));
        long expectedMillis = zdt.toInstant().toEpochMilli();
        Timestamp result = Converter.convertToTimestamp(zdt);
        assertEquals(expectedMillis, result.getTime());
        assertEquals(456, result.getNanos() / 1_000_000);
    }

    @Test
    void convertFromCalendar_returnsCorrespondingTimestamp() {
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.set(2020, Calendar.JUNE, 10, 14, 20, 30);
        cal.set(Calendar.MILLISECOND, 789);
        long expectedMillis = cal.getTimeInMillis();
        Timestamp result = Converter.convertToTimestamp(cal);
        assertEquals(expectedMillis, result.getTime());
        assertEquals(789, result.getNanos() / 1_000_000);
    }

    @Test
    void convertFromLongEpochMillis_returnsTimestamp() {
        // 2020‑09‑13T12:26:40Z
        long epochMillis = 1_600_000_000_000L;
        Timestamp expected = new Timestamp(epochMillis);
        Timestamp result = Converter.convertToTimestamp(epochMillis);
        assertEquals(expected, result);
    }

    @Test
    void convertFromStringParsesTimestamp() {
        // ISO‑8601 format is accepted by the converter (it delegates to java.time parsing)
        String iso = "2023-07-21T10:15:30.250";
        LocalDateTime ldt = LocalDateTime.parse(iso);
        ZoneId zone = ZoneId.systemDefault();
        long expectedMillis = ldt.atZone(zone).toInstant().toEpochMilli();
        Timestamp result = Converter.convertToTimestamp(iso);
        assertEquals(expectedMillis, result.getTime());
        assertEquals(250, result.getNanos() / 1_000_000);
    }

    @Test
    void convertFromNull_returnsNull() {
        assertNull(Converter.convertToTimestamp(null), "Null input should result in null output");
    }

    @ParameterizedTest(name = "[{index}] convertToTimestamp({0})")
    @MethodSource("successfulConversionProvider")
    void convertToTimestamp_successful(Object source, Timestamp expected) {
        Timestamp result = Converter.convertToTimestamp(source);
        if (source == null) {
            assertNull(result, "Null input should produce null");
            return;
        }
        // Special handling for the Timestamp‑instance case – the contract is to
        // return the same object, not merely an equal one.
        if (source instanceof Timestamp) {
            assertSame(source, result, "When source is already a Timestamp the same instance must be returned");
            return;
        }
        // For all other cases we compare the instant (millis + nanos) for equality.
        assertNotNull(result, "Result should not be null for non‑null source");
        assertEquals(expected.getTime(), result.getTime(), "Epoch milliseconds should match");
        assertEquals(expected.getNanos(), result.getNanos(), "Nanosecond fraction should match");
    }

    @ParameterizedTest(name = "[{index}] convertToTimestamp({0}) throws IllegalArgumentException")
    @MethodSource("exceptionProvider")
    void convertToTimestamp_throwsIllegalArgumentException(Object source, String description) {
        assertThrows(IllegalArgumentException.class,
                () -> Converter.convertToTimestamp(source),
                () -> "Expected IllegalArgumentException for: " + description);
    }
}