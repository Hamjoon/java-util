package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import java.time.format.DateTimeParseException;
import java.util.stream.Stream;
import java.sql.Timestamp;
import java.lang.reflect.Constructor;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class LocalDateTimeConversions_toLocalDateTime_Test {

    /**
     * Converter used for all test cases.
     */
    private static Converter converter;

    /**
     * Default converter used for most test cases.
     */
    private static Converter defaultConverter;

    /**
     * Simple holder used only for the custom‑converter test.
     */
    static class CustomDateHolder {

        private final LocalDate date;

        private final LocalTime time;

        CustomDateHolder(LocalDate date, LocalTime time) {
            this.date = date;
            this.time = time;
        }

        LocalDate getDate() {
            return date;
        }

        LocalTime getTime() {
            return time;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Create converters via reflection; now we pass a real ConverterOptions instance.
        converter = createConverter();
        defaultConverter = createConverter();
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
        defaultConverter = null;
    }

    /**
     * Supplies all positive conversion cases.
     */
    private static Stream<Arguments> validConversionProvider() {
        ZoneId system = ZoneId.systemDefault();
        Calendar utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utcCal.setTime(Date.from(Instant.parse("2023-08-15T13:45:30Z")));
        utcCal.set(Calendar.MILLISECOND, 0);
        Calendar nyCal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
        nyCal.set(2023, Calendar.AUGUST, 15, 13, 45, 30);
        nyCal.set(Calendar.MILLISECOND, 0);
        Calendar kolkataCal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata"));
        kolkataCal.set(2023, Calendar.JANUARY, 1, 0, 0, 0);
        kolkataCal.set(Calendar.MILLISECOND, 0);
        long epochMillis = 1690047320000L;
        Map<String, Object> mapWithTime = new LinkedHashMap<>();
        mapWithTime.put("time", epochMillis);
        return Stream.of(// LocalDateTime – identity
        Arguments.of(LocalDateTime.of(2023, 8, 15, 13, 45, 30), LocalDateTime.of(2023, 8, 15, 13, 45, 30), "Identity conversion for LocalDateTime"), // ZonedDateTime – drop zone
        Arguments.of(ZonedDateTime.of(2023, 8, 15, 13, 45, 30, 0, ZoneId.of("Europe/Paris")), LocalDateTime.of(2023, 8, 15, 13, 45, 30), "ZonedDateTime to LocalDateTime (zone discarded)"), // java.util.Date (UTC instant)
        Arguments.of(Date.from(Instant.parse("2023-08-15T13:45:30Z")), LocalDateTime.ofInstant(Instant.parse("2023-08-15T13:45:30Z"), system), "Date (UTC instant) to LocalDateTime using system default zone"), // java.sql.Timestamp
        Arguments.of(Timestamp.valueOf("2023-08-15 13:45:30"), Timestamp.valueOf("2023-08-15 13:45:30").toLocalDateTime(), "Timestamp to LocalDateTime"), // Instant – interpreted as UTC
        Arguments.of(Instant.parse("2023-08-15T13:45:30Z"), LocalDateTime.ofInstant(Instant.parse("2023-08-15T13:45:30Z"), ZoneOffset.UTC), "Instant (UTC) to LocalDateTime"), // ISO‑8601 string (no offset)
        Arguments.of("2023-08-15T13:45:30", LocalDateTime.of(2023, 8, 15, 13, 45, 30), "ISO‑8601 string without offset"), // OffsetDateTime – offset discarded
        Arguments.of(OffsetDateTime.parse("2023-08-15T13:45:30+02:00"), LocalDateTime.of(2023, 8, 15, 13, 45, 30), "OffsetDateTime to LocalDateTime (offset ignored)"), // LocalDate – start of day
        Arguments.of(LocalDate.of(2023, 8, 15), LocalDate.of(2023, 8, 15).atStartOfDay(), "LocalDate to start‑of‑day LocalDateTime"), // Calendar in UTC
        Arguments.of(utcCal, LocalDateTime.ofInstant(utcCal.toInstant(), system), "UTC Calendar to LocalDateTime"), // Calendar in America/New_York (wall‑clock preserved)
        Arguments.of(nyCal, LocalDateTime.of(2023, 8, 15, 13, 45, 30), "Non‑UTC Calendar (New York) yields same wall‑clock fields"), // Calendar in Asia/Kolkata (wall‑clock preserved)
        Arguments.of(kolkataCal, LocalDateTime.of(2023, 1, 1, 0, 0, 0), "Non‑UTC Calendar (Kolkata) yields same wall‑clock fields"), // YearMonth – first day at start of day
        Arguments.of(YearMonth.of(2023, 7), YearMonth.of(2023, 7).atDay(1).atStartOfDay(), "YearMonth to LocalDateTime at start of month"), // Map with "time" entry (epoch millis)
        Arguments.of(mapWithTime, LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), system), "Map containing epoch‑millis \"time\" entry"));
    }

    private static Stream<Arguments> invalidStringProvider() {
        return Stream.of(Arguments.of("", "Empty string cannot be parsed"), Arguments.of("2023-13-01T00:00:00", "Invalid month (13) causes parsing exception"));
    }

    private static Stream<Arguments> unsupportedTypesProvider() {
        return Stream.of(Arguments.of(LocalTime.of(13, 45, 30)), Arguments.of(YearMonth.of(2023, 8)), Arguments.of(MonthDay.of(8, 15)));
    }

    private static Stream<Arguments> stringFormatProvider() {
        return Stream.of(// Space‑separated format (non‑ISO)
        Arguments.of("2023-08-15 13:45:30", LocalDateTime.of(2023, 8, 15, 13, 45, 30), "Space‑separated date‑time string"), // ISO‑8601 with offset – offset ignored
        Arguments.of("2023-08-15T13:45:30+02:00", LocalDateTime.of(2023, 8, 15, 13, 45, 30), "ISO‑8601 string containing offset"), // Fractional seconds (nanosecond precision)
        Arguments.of("2023-08-15T13:45:30.123", LocalDateTime.of(2023, 8, 15, 13, 45, 30, 123_000_000), "String with milliseconds fraction"));
    }

    /**
     * Helper that creates a {@link Converter} instance via reflection (passes {@code null} for options).
     */
//     private static Converter createConverter() {
//         try {
//             Constructor<Converter> ctor = Converter.class.getDeclaredConstructor(ConverterOptions.class);
//             ctor.setAccessible(true);
//             // Pass an empty ConverterOptions instance – this satisfies the constructor
//             // without altering any conversion behaviour required for the tests.
//             return ctor.newInstance(new ConverterOptions());
//         } catch (Exception e) {
//             throw new RuntimeException(e);
//         }
//     }

    @Test
    void shouldReturnSameLocalDateTimeWhenSourceIsLocalDateTime() {
        LocalDateTime now = LocalDateTime.now().withNano(0);
        LocalDateTime result = LocalDateTimeConversions.toLocalDateTime(now, converter);
        assertEquals(now, result, "Conversion from LocalDateTime should return the same value");
    }

    @Test
    void shouldConvertIsoStringToLocalDateTime() {
        String iso = "2023-07-21T14:35:20";
        LocalDateTime expected = LocalDateTime.parse(iso);
        LocalDateTime result = LocalDateTimeConversions.toLocalDateTime(iso, converter);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertDateToLocalDateTime() {
        Date date = Date.from(Instant.parse("2023-07-21T14:35:20Z"));
        LocalDateTime expected = LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
        LocalDateTime result = LocalDateTimeConversions.toLocalDateTime(date, converter);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertCalendarToLocalDateTime() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTime(Date.from(Instant.parse("2023-07-21T14:35:20Z")));
        LocalDateTime expected = LocalDateTime.ofInstant(cal.toInstant(), ZoneId.systemDefault());
        LocalDateTime result = LocalDateTimeConversions.toLocalDateTime(cal, converter);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertTimestampToLocalDateTime() {
        Timestamp ts = Timestamp.valueOf("2023-07-21 14:35:20");
        LocalDateTime expected = ts.toLocalDateTime();
        LocalDateTime result = LocalDateTimeConversions.toLocalDateTime(ts, converter);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertMapWithTimeKeyToLocalDateTime() {
        long epochMillis = 1690047320000L;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("time", epochMillis);
        LocalDateTime expected = LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), ZoneId.systemDefault());
        LocalDateTime result = LocalDateTimeConversions.toLocalDateTime(map, converter);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertYearMonthToLocalDateTimeAtStartOfMonth() {
        YearMonth ym = YearMonth.of(2023, 7);
        LocalDateTime expected = ym.atDay(1).atStartOfDay();
        LocalDateTime result = LocalDateTimeConversions.toLocalDateTime(ym, converter);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertLocalDateToLocalDateTimeAtStartOfDay() {
        LocalDate ld = LocalDate.of(2023, 7, 21);
        LocalDateTime expected = ld.atStartOfDay();
        LocalDateTime result = LocalDateTimeConversions.toLocalDateTime(ld, converter);
        assertEquals(expected, result);
    }

    @Test
    void shouldReturnNullWhenSourceIsNull() {
        assertNull(LocalDateTimeConversions.toLocalDateTime(null, converter));
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validConversionProvider")
    void shouldConvertVariousSourcesToLocalDateTime(Object source, LocalDateTime expected, String description) {
        LocalDateTime result = LocalDateTimeConversions.toLocalDateTime(source, defaultConverter);
        assertEquals(expected, result, description);
    }

    @Test
    void shouldThrowNpeWhenSourceIsNull() {
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toLocalDateTime(null, defaultConverter), "Null source should trigger NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("invalidStringProvider")
    void shouldThrowDateTimeParseExceptionForInvalidStrings(String input, String description) {
        assertThrows(DateTimeParseException.class, () -> LocalDateTimeConversions.toLocalDateTime(input, defaultConverter), description);
    }

    @Test
    void shouldThrowIllegalArgumentExceptionForUnsupportedObject() {
        Object unsupported = new Object();
        assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toLocalDateTime(unsupported, defaultConverter), "Unsupported type should cause IllegalArgumentException");
    }

    @Test
    void shouldHandleLocalDateTimeMin() {
        LocalDateTime min = LocalDateTime.MIN;
        LocalDateTime result = LocalDateTimeConversions.toLocalDateTime(min, defaultConverter);
        assertEquals(min, result, "MIN value should be returned unchanged");
    }

    @Test
    void shouldHandleLocalDateTimeMax() {
        LocalDateTime max = LocalDateTime.MAX;
        LocalDateTime result = LocalDateTimeConversions.toLocalDateTime(max, defaultConverter);
        assertEquals(max, result, "MAX value should be returned unchanged");
    }

    @Test
    void shouldConvertInstantMinUsingUtc() {
        Instant min = Instant.MIN;
        LocalDateTime expected = LocalDateTime.ofInstant(min, ZoneOffset.UTC);
        LocalDateTime result = LocalDateTimeConversions.toLocalDateTime(min, defaultConverter);
        assertEquals(expected, result, "Instant.MIN should be converted using UTC");
    }

    @Test
    void shouldConvertInstantMaxUsingUtc() {
        Instant max = Instant.MAX;
        LocalDateTime expected = LocalDateTime.ofInstant(max, ZoneOffset.UTC);
        LocalDateTime result = LocalDateTimeConversions.toLocalDateTime(max, defaultConverter);
        assertEquals(expected, result, "Instant.MAX should be converted using UTC");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unsupportedTypesProvider")
    void shouldRejectUnsupportedSourceTypes(Object unsupported) {
        assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toLocalDateTime(unsupported, defaultConverter), "Unsupported type should cause IllegalArgumentException");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("stringFormatProvider")
    void shouldParseVariousStringFormats(String input, LocalDateTime expected, String description) {
        LocalDateTime result = LocalDateTimeConversions.toLocalDateTime(input, defaultConverter);
        assertEquals(expected, result, description);
    }

    @Test
    void shouldRejectCustomDomainObjectWithoutConverter() {
        CustomDateHolder holder = new CustomDateHolder(LocalDate.of(2023, 8, 15), LocalTime.of(13, 45, 30));
        assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toLocalDateTime(holder, defaultConverter), "Unsupported type should cause IllegalArgumentException");
    }
}