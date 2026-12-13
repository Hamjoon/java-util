package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OffsetDateTimeConversions_toCalendar_Test {

    private static final TimeZone UTC = TimeZone.getTimeZone("UTC");

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // Mock a ConverterOptions that returns UTC as its time‑zone.
        ConverterOptions options = mock(ConverterOptions.class);
        when(options.getTimeZone()).thenReturn(UTC);
        converter = new Converter(options);
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    private static Stream<Arguments> validConversionProvider() {
        long epoch2021 = 1609459200000L;
        TimeZone utc = UTC;
        TimeZone ny = TimeZone.getTimeZone("America/New_York");
        TimeZone gmtPlus2 = TimeZone.getTimeZone("GMT+02:00");
        return Stream.of(
                // plain Long
                Arguments.of(1609459200000L, utc, epoch2021, "Long epoch‑millis with UTC converter"),
                // java.util.Date with New York zone
                Arguments.of(new Date(1609459200000L), ny, epoch2021, "java.util.Date with America/New_York converter"),
                // java.sql.Timestamp with GMT+02:00
                Arguments.of(Timestamp.valueOf("2021-01-01 00:00:00"), gmtPlus2, epoch2021, "java.sql.Timestamp with GMT+02:00 converter"),
                // String containing numeric epoch‑millis with UTC converter
                Arguments.of("1609459200000", utc, epoch2021, "String containing numeric epoch‑millis with UTC converter"),
                // BigDecimal input with UTC converter
                Arguments.of(BigDecimal.valueOf(1609459200000L), utc, epoch2021, "BigDecimal input with UTC converter"),
                // AtomicLong input with UTC converter
                Arguments.of(new AtomicLong(1609459200000L), utc, epoch2021, "AtomicLong input with UTC converter"),
                // BigInteger input with UTC converter
                Arguments.of(new BigInteger("1609459200000"), utc, epoch2021, "BigInteger input with UTC converter"),
                // Instant input with UTC converter
                Arguments.of(Instant.ofEpochMilli(1609459200000L), utc, epoch2021, "Instant input with UTC converter"),
                // LocalDateTime interpreted in America/New_York
                Arguments.of(
                        LocalDateTime.of(2021, 1, 1, 0, 0),
                        ny,
                        ZonedDateTime.of(LocalDateTime.of(2021, 1, 1, 0, 0), ZoneId.of("America/New_York")).toInstant().toEpochMilli(),
                        "LocalDateTime interpreted in America/New_York"
                ),
                // LocalDate interpreted in UTC
                Arguments.of(
                        LocalDate.of(2021, 1, 1),
                        utc,
                        ZonedDateTime.of(LocalDate.of(2021, 1, 1), LocalTime.MIDNIGHT, ZoneOffset.UTC).toInstant().toEpochMilli(),
                        "LocalDate interpreted in UTC"
                ),
                // LocalTime interpreted as 1970‑01‑01 12:30 UTC
                Arguments.of(
                        LocalTime.of(12, 30, 0),
                        utc,
                        LocalTime.of(12, 30, 0).toSecondOfDay() * 1000L,
                        "LocalTime interpreted as 1970‑01‑01 12:30 UTC"
                ),
                // OffsetDateTime UTC with UTC converter
                Arguments.of(
                        OffsetDateTime.of(2021, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC),
                        utc,
                        epoch2021,
                        "OffsetDateTime UTC with UTC converter"
                ),
                // OffsetTime +02 interpreted as 1970‑01‑01 12:30+02
                Arguments.of(
                        OffsetTime.of(12, 30, 0, 0, ZoneOffset.ofHours(2)),
                        utc,
                        45_000_000L,
                        "OffsetTime +02 interpreted as 1970‑01‑01 12:30+02"
                ),
                // ZonedDateTime America/New_York with UTC converter
                Arguments.of(
                        ZonedDateTime.of(2021, 1, 1, 0, 0, 0, 0, ZoneId.of("America/New_York")),
                        utc,
                        ZonedDateTime.of(2021, 1, 1, 0, 0, 0, 0, ZoneId.of("America/New_York")).toInstant().toEpochMilli(),
                        "ZonedDateTime America/New_York with UTC converter"
                ),
                // Long epoch‑millis with converter that has null time‑zone (defaults to system zone)
                Arguments.of(1609459200000L, null, epoch2021, "Long epoch‑millis with converter that has null time‑zone (defaults to system zone)")
        );
    }

    private static Stream<Arguments> boundaryProvider() {
        return Stream.of(
                Arguments.of(0L, UTC, 0L, "Epoch start (1970‑01‑01T00:00:00Z)"),
                Arguments.of(-1L, UTC, -1L, "One millisecond before the epoch"),
                Arguments.of(Long.MAX_VALUE, UTC, Long.MAX_VALUE, "Maximum long value")
        );
    }

    /**
     * Creates a real {@link Converter} that uses the supplied {@link TimeZone}.
     * If {@code tz} is {@code null}, the ConverterOptions will have a null zone,
     * which mimics the "null time‑zone" test scenario.
     */
    private static Converter createRealConverter(TimeZone tz) {
        ConverterOptions opts = mock(ConverterOptions.class);
        when(opts.getTimeZone()).thenReturn(tz);
        return new Converter(opts);
    }

    @Test
    void testToCalendarFromLong() {
        long epochMillis = 1609459200000L;
        Calendar calendar = OffsetDateTimeConversions.toCalendar(epochMillis, converter);
        assertEquals(epochMillis, calendar.getTimeInMillis(), "Calendar should contain the exact epoch milliseconds supplied");
        assertEquals(UTC, calendar.getTimeZone(), "Calendar should use the time‑zone from ConverterOptions (UTC)");
    }

    @Test
    void testToCalendarFromOffsetDateTime() {
        long epochMillis = 1609459200000L;
        OffsetDateTime odt = OffsetDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), ZoneOffset.UTC);
        Calendar calendar = OffsetDateTimeConversions.toCalendar(odt, converter);
        assertEquals(epochMillis, calendar.getTimeInMillis(), "Calendar should correctly convert an OffsetDateTime to epoch milliseconds");
        assertEquals(UTC, calendar.getTimeZone(), "Calendar should use the time‑zone from ConverterOptions (UTC)");
    }

    /* --------------------------------------------------------------
     *  Parameterised tests – valid conversions
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validConversionProvider")
    void testValidConversions(Object from, TimeZone tz, long expectedMillis, String description) {
        Converter conv = createRealConverter(tz);
        Calendar cal = OffsetDateTimeConversions.toCalendar(from, conv);
        assertEquals(expectedMillis, cal.getTimeInMillis(), "Incorrect epoch millis for case: " + description);
        // When tz is null the Calendar should fall back to the JVM default zone.
        TimeZone expectedZone = (tz != null) ? tz : TimeZone.getDefault();
        assertEquals(expectedZone, cal.getTimeZone(), "Incorrect time‑zone for case: " + description);
    }

    /* --------------------------------------------------------------
     *  Parameterised tests – boundary epoch values
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("boundaryProvider")
    void testBoundaryValues(Object from, TimeZone tz, long expectedMillis, String description) {
        Converter conv = createRealConverter(tz);
        Calendar cal = OffsetDateTimeConversions.toCalendar(from, conv);
        assertEquals(expectedMillis, cal.getTimeInMillis(), "Boundary test failed: " + description);
        assertEquals(tz, cal.getTimeZone(), "Time‑zone mismatch in boundary test: " + description);
    }

    /* --------------------------------------------------------------
     *  Exception handling tests
     * -------------------------------------------------------------- */
    @Test
    void testNullSourceThrowsNPE() {
        assertThrows(NullPointerException.class,
                () -> OffsetDateTimeConversions.toCalendar(null, converter),
                "Null source should trigger NullPointerException");
    }

    @Test
    void testNullConverterThrowsNPE() {
        assertThrows(NullPointerException.class,
                () -> OffsetDateTimeConversions.toCalendar(1609459200000L, null),
                "Null converter should trigger NullPointerException");
    }

    @Test
    void testBothNullParametersThrowNPE() {
        assertThrows(NullPointerException.class,
                () -> OffsetDateTimeConversions.toCalendar(null, null),
                "Both parameters null should result in NullPointerException");
    }

    @Test
    void testInvalidStringThrowsNumberFormatException() {
        assertThrows(NumberFormatException.class,
                () -> OffsetDateTimeConversions.toCalendar("not-a-number", converter),
                "Non‑numeric string must cause NumberFormatException");
    }

    @Test
    void testConverterWithNullOptionsThrowsNPE() {
        // Mock a Converter whose getOptions() returns null
        Converter mock = mock(Converter.class);
        when(mock.getOptions()).thenReturn(null);
        assertThrows(NullPointerException.class,
                () -> OffsetDateTimeConversions.toCalendar(1609459200000L, mock),
                "Converter with null options should cause NPE");
    }

    @Test
    void testConverterOptionsWithNullTimeZoneThrowsNPE() {
        // Mock options that return null for getTimeZone()
        ConverterOptions opts = mock(ConverterOptions.class);
        when(opts.getTimeZone()).thenReturn(null);
        Converter conv = new Converter(opts);
        assertThrows(NullPointerException.class,
                () -> OffsetDateTimeConversions.toCalendar(1609459200000L, conv),
                "Converter whose Options.timeZone is null should cause NPE");
    }
}