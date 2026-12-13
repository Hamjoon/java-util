package com.cedarsoftware.util.convert;

import java.util.Calendar;
import java.util.TimeZone;
import java.util.Date;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.stream.Stream;

class CalendarConversions_toLocalDateTime_Test {

    private Converter converter;

    // UTC+9
    private static final TimeZone TOKYO = TimeZone.getTimeZone("Asia/Tokyo");

    // UTC+1/+2
    private static final TimeZone PARIS = TimeZone.getTimeZone("Europe/Paris");

    // UTC‑5/‑4
    private static final TimeZone NEW_YORK = TimeZone.getTimeZone("America/New_York");

    @BeforeEach
    void setupBeforeEach() {
        // The Converter is the only dependency we need; DefaultConverterOptions gives us the
        // standard built‑in conversion table.
        converter = new Converter(new DefaultConverterOptions());
    }

    /**
     * Helper that creates a Calendar with the supplied fields (month is 1‑based for callers).
     */
    private Calendar createCalendar(int year, int month, int day, int hour, int minute, int second, int millis, TimeZone tz) {
        Calendar cal = Calendar.getInstance(tz);
        cal.clear();
        // month is 0‑based in Calendar
        cal.set(year, month - 1, day, hour, minute, second);
        cal.set(Calendar.MILLISECOND, millis);
        return cal;
    }

    // ----------------------------------------------------------------------
    private static Stream<org.junit.jupiter.params.provider.Arguments> longEpochProvider() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(0L, LocalDateTime.of(1970, 1, 1, 0, 0, 0)), org.junit.jupiter.params.provider.Arguments.of(1_640_995_200_000L, LocalDateTime.of(2022, 1, 1, 0, 0, 0)));
    }

    // ----------------------------------------------------------------------
    private static Stream<org.junit.jupiter.params.provider.Arguments> dateProvider() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(new Date(0L), LocalDateTime.of(1970, 1, 1, 0, 0, 0)), org.junit.jupiter.params.provider.Arguments.of(new Date(1_640_995_200_000L), LocalDateTime.of(2022, 1, 1, 0, 0, 0)));
    }

    @Test
    void testCalendarToLocalDateTime_Tokyo() {
        Calendar cal = createCalendar(2023, 6, 15, 12, 30, 45, 123, TOKYO);
        // Build the expected LocalDateTime using the same zone as the Calendar
        ZonedDateTime zdt = ZonedDateTime.of(2023, 6, 15, 12, 30, 45, 123_000_000, ZoneId.of("Asia/Tokyo"));
        LocalDateTime expected = zdt.toLocalDateTime();
        LocalDateTime actual = CalendarConversions.toLocalDateTime(cal, converter);
        assertEquals(expected, actual);
    }

    @Test
    void testCalendarToLocalDateTime_Paris() {
        Calendar cal = createCalendar(1888, 1, 2, 9, 15, 30, 333, PARIS);
        ZonedDateTime zdt = ZonedDateTime.of(1888, 1, 2, 9, 15, 30, 333_000_000, ZoneId.of("Europe/Paris"));
        LocalDateTime expected = zdt.toLocalDateTime();
        LocalDateTime actual = CalendarConversions.toLocalDateTime(cal, converter);
        assertEquals(expected, actual);
    }

    @Test
    void testDateToLocalDateTime() {
        // Date represents an instant in UTC; conversion uses the system default zone.
        // To make the test deterministic we use the default zone explicitly.
        ZoneId defaultZone = ZoneId.systemDefault();
        // 2022‑12‑31T23:59:59.999Z  (epoch milli = 1672531199999)
        Date date = new Date(1672531199999L);
        ZonedDateTime zdt = ZonedDateTime.ofInstant(date.toInstant(), defaultZone);
        LocalDateTime expected = zdt.toLocalDateTime();
        LocalDateTime actual = CalendarConversions.toLocalDateTime(date, converter);
        assertEquals(expected, actual);
    }

    @Test
    void testLongEpochMilliToLocalDateTime() {
        // 2022‑01‑01T12:45:23.456Z
        long epochMilli = 1_640_995_123_456L;
        ZoneId defaultZone = ZoneId.systemDefault();
        ZonedDateTime zdt = ZonedDateTime.ofInstant(java.time.Instant.ofEpochMilli(epochMilli), defaultZone);
        LocalDateTime expected = zdt.toLocalDateTime();
        LocalDateTime actual = CalendarConversions.toLocalDateTime(epochMilli, converter);
        assertEquals(expected, actual);
    }

    @Test
    void testStringIsoToLocalDateTime() {
        // ISO‑8601 string – the converter recognises it and treats it as an instant in the
        // system default zone unless a zone offset is supplied.
        String iso = "2023-03-10T14:20:30.250";
        ZoneId defaultZone = ZoneId.systemDefault();
        LocalDateTime expected = LocalDateTime.parse(iso);
        // The conversion path: String → ZonedDateTime (default zone) → LocalDateTime.
        // When the string lacks a zone offset, the converter assumes the default zone,
        // then discards the zone information.
        LocalDateTime actual = CalendarConversions.toLocalDateTime(iso, converter);
        assertEquals(expected, actual);
    }

    /**
     * LocalDateTime input should be returned unchanged (value equality).
     */
    @Test
    void testLocalDateTimeInput_ReturnsSameValue() {
        LocalDateTime src = LocalDateTime.of(2023, 8, 15, 12, 34, 56);
        LocalDateTime result = CalendarConversions.toLocalDateTime(src, null);
        assertEquals(src, result);
    }

    /**
     * ZonedDateTime (UTC) should be converted to its LocalDateTime component.
     */
    @Test
    void testZonedDateTimeUtcInput() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 8, 15, 12, 34, 56, 0, ZoneId.of("UTC"));
        LocalDateTime expected = LocalDateTime.of(2023, 8, 15, 12, 34, 56);
        LocalDateTime actual = CalendarConversions.toLocalDateTime(zdt, null);
        assertEquals(expected, actual);
    }

    /**
     * ZonedDateTime with a non‑UTC zone must keep the local fields unchanged.
     */
    @Test
    void testZonedDateTimeNonUtcInput() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 12, 31, 23, 0, 0, 0, ZoneId.of("America/New_York"));
        LocalDateTime expected = LocalDateTime.of(2023, 12, 31, 23, 0, 0);
        LocalDateTime actual = CalendarConversions.toLocalDateTime(zdt, null);
        assertEquals(expected, actual);
    }

    /**
     * java.sql.Timestamp should be converted, dropping nanosecond fraction.
     */
    @Test
    void testTimestampInput() {
        Timestamp ts = Timestamp.valueOf("2023-08-15 12:34:56.123");
        LocalDateTime expected = LocalDateTime.of(2023, 8, 15, 12, 34, 56);
        LocalDateTime actual = CalendarConversions.toLocalDateTime(ts, null);
        assertEquals(expected, actual);
    }

    /**
     * ISO_LOCAL_DATE_TIME string should be parsed directly.
     */
    @Test
    void testStringIsoLocalDateTimeInput() {
        String src = "2023-08-15T12:34:56";
        LocalDateTime expected = LocalDateTime.of(2023, 8, 15, 12, 34, 56);
        LocalDateTime actual = CalendarConversions.toLocalDateTime(src, null);
        assertEquals(expected, actual);
    }

    /**
     * Custom pattern string should be parsed when a proper Converter is supplied.
     */
    @Test
    void testStringCustomPatternInput() {
        String src = "2023/08/15 12:34:56";
        LocalDateTime expected = LocalDateTime.of(2023, 8, 15, 12, 34, 56);
        // The default Converter knows the custom pattern "yyyy/MM/dd HH:mm:ss"
        LocalDateTime actual = CalendarConversions.toLocalDateTime(src, converter);
        assertEquals(expected, actual);
    }

    /**
     * Null source should result in null output (no exception).
     */
    @Test
    void testNullInputReturnsNull() {
        assertNull(CalendarConversions.toLocalDateTime(null, null));
    }

    /**
     * Unsupported source type should raise IllegalArgumentException.
     */
    @Test
    void testUnsupportedTypeThrows() {
        Object unsupported = new Object();
        assertThrows(IllegalArgumentException.class, () -> CalendarConversions.toLocalDateTime(unsupported, null));
    }

    /**
     * Malformed ISO‑8601 string should cause DateTimeParseException.
     */
    @Test
    void testInvalidStringFormatThrows() {
        String bad = "2023-13-40T25:61:61";
        assertThrows(DateTimeParseException.class, () -> CalendarConversions.toLocalDateTime(bad, null));
    }

    /**
     * Epoch millisecond value out of Instant range should raise DateTimeException.
     */
    @Test
    void testEpochMilliOutOfRangeThrows() {
        // far beyond Instant.MAX
        long outOfRange = Long.MAX_VALUE;
        assertThrows(DateTimeException.class, () -> CalendarConversions.toLocalDateTime(outOfRange, null));
    }

    /**
     * Non‑Long numeric input should cause IllegalArgumentException.
     */
    @Test
    void testNonLongNumberInputThrows() {
        Double notALong = 123.456;
        assertThrows(IllegalArgumentException.class, () -> CalendarConversions.toLocalDateTime(notALong, null));
    }

    /**
     * Null converter with a custom‑pattern string should trigger IllegalArgumentException.
     */
    @Test
    void testCustomPatternStringWithNullConverterThrows() {
        String src = "2023/08/15 12:34:56";
        assertThrows(IllegalArgumentException.class, () -> CalendarConversions.toLocalDateTime(src, null));
    }

    /**
     * java.util.Calendar set to a known UTC instant should be converted correctly.
     */
    @Test
    void testCalendarUtcInstantInput() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        // 2022‑01‑01T00:00:00Z
        cal.setTimeInMillis(1_640_995_200_000L);
        LocalDateTime expected = LocalDateTime.of(2022, 1, 1, 0, 0, 0);
        LocalDateTime actual = CalendarConversions.toLocalDateTime(cal, null);
        assertEquals(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("longEpochProvider")
    void testLongEpochMillisInputs(Long epochMilli, LocalDateTime expected) {
        // Use UTC as the default zone for deterministic expectations
        ZoneId utc = ZoneId.of("UTC");
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(epochMilli), utc);
        LocalDateTime expectedFromZdt = zdt.toLocalDateTime();
        // The expected value supplied by the provider already matches the UTC conversion
        assertEquals(expected, expectedFromZdt);
        LocalDateTime actual = CalendarConversions.toLocalDateTime(epochMilli, null);
        assertEquals(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("dateProvider")
    void testDateInputs(Date date, LocalDateTime expected) {
        // The method uses the system default zone; we assume UTC for deterministic tests.
        ZoneId utc = ZoneId.of("UTC");
        ZonedDateTime zdt = ZonedDateTime.ofInstant(date.toInstant(), utc);
        LocalDateTime expectedFromZdt = zdt.toLocalDateTime();
        assertEquals(expected, expectedFromZdt);
        LocalDateTime actual = CalendarConversions.toLocalDateTime(date, null);
        assertEquals(expected, actual);
    }
}
