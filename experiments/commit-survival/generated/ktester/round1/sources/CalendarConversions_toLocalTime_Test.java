package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import java.util.*;
import java.sql.Timestamp;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toLocalTime_Test {

    /**
     * Shared converter used by all test cases.
     */
    private static Converter converter;

    /**
     * Initialise the {@link Converter} before any test runs.
     */
    @BeforeAll
    static void setupBeforeAll() {
        // Ensure the default zone is UTC – the library uses the system default
        // when converting Instants, Dates, Numbers, etc.
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        // Initialise a plain Converter with default options.
        // The Converter class does not provide a no‑arg constructor; it requires
        // a ConverterOptions instance.  Using a freshly constructed
        // ConverterOptions gives the default behaviour expected by the tests.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly necessary but tidy.
        converter = null;
    }

    /**
     * Provides a stream of arguments for the {@code validConversion} test.
     *
     * <p>Each argument consists of:
     * <ol>
     *   <li>The source object to convert.</li>
     *   <li>The expected {@link LocalTime} result.</li>
     *   <liA description (used only for readability in the test name).</li>
     * </ol>
     */
    private static Stream<Arguments> validConversionProvider() {
        // Helper to create a Date/Calendar/Timestamp from the same epoch milli.
        // 2021‑01‑01T12:34:56Z
        long epochMilli = 1_609_502_096_000L;
        Date date = new Date(epochMilli);
        Timestamp timestamp = new Timestamp(epochMilli);
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        calendar.setTimeInMillis(epochMilli);
        // Expected LocalTime (UTC) – 12:34:56
        LocalTime expectedTime = LocalTime.of(12, 34, 56);
        return Stream.of(// java.util.Date
        Arguments.of(date, expectedTime, "Date should be converted using UTC zone"), // java.sql.Timestamp (nanoseconds are ignored for LocalTime)
        Arguments.of(timestamp, expectedTime, "Timestamp conversion should ignore nanos"), // java.time.LocalDateTime
        Arguments.of(LocalDateTime.of(2022, 5, 10, 8, 15, 30), LocalTime.of(8, 15, 30), "LocalDateTime conversion extracts the time component"), // java.time.ZonedDateTime (Europe/Paris – same local time part)
        Arguments.of(ZonedDateTime.of(2022, 5, 10, 8, 15, 30, 0, ZoneId.of("Europe/Paris")), LocalTime.of(8, 15, 30), "ZonedDateTime conversion keeps its local time"), // java.time.OffsetDateTime (offset +02:00)
        Arguments.of(OffsetDateTime.of(2022, 5, 10, 8, 15, 30, 0, ZoneOffset.ofHours(2)), LocalTime.of(8, 15, 30), "OffsetDateTime conversion returns the local time"), // java.time.Instant (epoch seconds correspond to 12:34:56 UTC)
        Arguments.of(Instant.ofEpochSecond(1_609_502_096L), expectedTime, "Instant conversion uses system default zone (UTC)"), // java.util.Calendar (UTC)
        Arguments.of(calendar, expectedTime, "Calendar conversion uses its epoch millis"), // ISO‑8601 String
        Arguments.of("2023-03-15T09:45:00Z", LocalTime.of(9, 45, 0), "String parsing should produce the correct LocalTime"));
    }

    @Test
    void toLocalTime_fromLocalTime_returnsSameInstance() {
        LocalTime source = LocalTime.of(12, 34, 56, 123_456_789);
        LocalTime result = CalendarConversions.toLocalTime(source, converter);
        assertEquals(source, result, "LocalTime should be returned unchanged");
    }

    @Test
    void toLocalTime_fromLocalDateTime_extractsTimeComponent() {
        LocalDateTime source = LocalDateTime.of(2023, Month.MAY, 10, 12, 34, 56, 0);
        LocalTime expected = source.toLocalTime();
        LocalTime result = CalendarConversions.toLocalTime(source, converter);
        assertEquals(expected, result, "LocalTime extracted from LocalDateTime is incorrect");
    }

    @Test
    void toLocalTime_fromZonedDateTime_respectsZone() {
        ZonedDateTime source = ZonedDateTime.of(LocalDateTime.of(2023, Month.JUNE, 1, 9, 15, 30), ZoneId.of("America/New_York"));
        LocalTime expected = source.toLocalTime();
        LocalTime result = CalendarConversions.toLocalTime(source, converter);
        assertEquals(expected, result, "LocalTime extracted from ZonedDateTime is incorrect");
    }

    @Test
    void toLocalTime_fromInstant_usesSystemDefaultZone() {
        // An instant that corresponds to 12:34:56 UTC on 2023‑01‑01
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        // CalendarConversions converts an Instant to a ZonedDateTime using the
        // system default zone, then extracts the time component.
        ZonedDateTime zdt = instant.atZone(ZoneId.systemDefault());
        LocalTime expected = zdt.toLocalTime();
        LocalTime result = CalendarConversions.toLocalTime(instant, converter);
        assertEquals(expected, result, "LocalTime derived from Instant is incorrect");
    }

    @Test
    void toLocalTime_fromDate_usesSystemDefaultZone() {
        // Date representing the same instant as above
        Date date = Date.from(Instant.parse("2023-01-01T12:34:56Z"));
        ZonedDateTime zdt = date.toInstant().atZone(ZoneId.systemDefault());
        LocalTime expected = zdt.toLocalTime();
        LocalTime result = CalendarConversions.toLocalTime(date, converter);
        assertEquals(expected, result, "LocalTime derived from java.util.Date is incorrect");
    }

    @Test
    void toLocalTime_fromSqlTimestamp_usesSystemDefaultZone() {
        Timestamp ts = Timestamp.from(Instant.parse("2023-01-01T12:34:56Z"));
        ZonedDateTime zdt = ts.toInstant().atZone(ZoneId.systemDefault());
        LocalTime expected = zdt.toLocalTime();
        LocalTime result = CalendarConversions.toLocalTime(ts, converter);
        assertEquals(expected, result, "LocalTime derived from java.sql.Timestamp is incorrect");
    }

    @Test
    void toLocalTime_fromCalendar_usesCalendarTimeAndZone() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("Europe/Paris"));
        cal.setTime(Date.from(Instant.parse("2023-01-01T12:34:56Z")));
        ZonedDateTime zdt = cal.toInstant().atZone(cal.getTimeZone().toZoneId());
        LocalTime expected = zdt.toLocalTime();
        LocalTime result = CalendarConversions.toLocalTime(cal, converter);
        assertEquals(expected, result, "LocalTime derived from Calendar is incorrect");
    }

    @Test
    void toLocalTime_fromOffsetDateTime_respectsOffset() {
        OffsetDateTime odt = OffsetDateTime.of(LocalDateTime.of(2023, Month.AUGUST, 15, 22, 45, 10), ZoneOffset.ofHours(-5));
        // Conversion path: OffsetDateTime -> ZonedDateTime (same instant, same offset)
        ZonedDateTime zdt = odt.toZonedDateTime();
        LocalTime expected = zdt.toLocalTime();
        LocalTime result = CalendarConversions.toLocalTime(odt, converter);
        assertEquals(expected, result, "LocalTime extracted from OffsetDateTime is incorrect");
    }

    @Test
    void toLocalTime_fromString_parsesTime() {
        // The conversion library can parse a time string.
        String source = "13:22:33";
        LocalTime expected = LocalTime.parse(source);
        LocalTime result = CalendarConversions.toLocalTime(source, converter);
        assertEquals(expected, result, "LocalTime parsed from String is incorrect");
    }

    @Test
    void toLocalTime_fromNumber_interpretedAsEpochMilli() {
        // A Long representing epoch milliseconds for 01:02:03 UTC on 1970‑01‑01
        // 00:00:01.233 UTC
        long epochMilli = 1_233_000L;
        Long source = epochMilli;
        ZonedDateTime zdt = Instant.ofEpochMilli(epochMilli).atZone(ZoneId.systemDefault());
        LocalTime expected = zdt.toLocalTime();
        LocalTime result = CalendarConversions.toLocalTime(source, converter);
        assertEquals(expected, result, "LocalTime derived from epoch‑millis Number is incorrect");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validConversionProvider")
    void validConversion(Object source, LocalTime expected, String description) {
        LocalTime result = CalendarConversions.toLocalTime(source, converter);
        assertEquals(expected, result, () -> "Conversion failed for source: " + source + " – " + description);
    }

    @Test
    void toLocalTime_nullSource_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> CalendarConversions.toLocalTime(null, converter), "Null source should result in NullPointerException");
    }

    @Test
    void toLocalTime_unsupportedSource_throwsIllegalArgumentException() {
        Integer unsupported = Integer.valueOf(12345);
        assertThrows(IllegalArgumentException.class, () -> CalendarConversions.toLocalTime(unsupported, converter), "Unsupported source type should cause IllegalArgumentException");
    }

    @Test
    void toLocalTime_nullConverter_throwsNullPointerException() {
        Date date = new Date(0L);
        assertThrows(NullPointerException.class, () -> CalendarConversions.toLocalTime(date, null), "Null converter should result in NullPointerException");
    }
}