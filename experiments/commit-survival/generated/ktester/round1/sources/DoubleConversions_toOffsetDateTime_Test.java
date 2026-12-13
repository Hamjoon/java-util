package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;
import java.util.TimeZone;
import java.sql.Timestamp;

@ExtendWith(MockitoExtension.class)
class DoubleConversions_toOffsetDateTime_Test {

    // shared for all tests
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    /**
     * Helper to create a mock {@link Converter} that returns the supplied {@link ZoneId}.
     */
    private static Converter mockConverterWithZone(ZoneId zone) {
        Converter converter = mock(Converter.class);
        ConverterOptions options = mock(ConverterOptions.class);
        when(converter.getOptions()).thenReturn(options);
        when(options.getZoneId()).thenReturn(zone);
        return converter;
    }

    /* --------------------------------------------------------------
     *  Valid conversions – a parameterized test covering many source types
     * -------------------------------------------------------------- */
    private static Stream<Arguments> validConversionProvider() {
        ZoneId utc = ZoneId.of("UTC");
        ZoneId tokyo = ZoneId.of("Asia/Tokyo");
        return Stream.of(// Instant → UTC
        Arguments.of(Instant.ofEpochMilli(1609459200000L), mockConverterWithZone(utc), OffsetDateTime.parse("2021-01-01T00:00Z"), "Instant → UTC"), // java.util.Date → UTC
        Arguments.of(new Date(1609459200000L), mockConverterWithZone(utc), OffsetDateTime.parse("2021-01-01T00:00Z"), "java.util.Date → UTC"), // Long epoch millis → UTC
        Arguments.of(Long.valueOf(1609459200000L), mockConverterWithZone(utc), OffsetDateTime.parse("2021-01-01T00:00Z"), "Long epoch millis → UTC"), // ZonedDateTime (America/New_York) → UTC
        Arguments.of(ZonedDateTime.of(2021, 1, 1, 12, 30, 0, 0, ZoneId.of("America/New_York")), mockConverterWithZone(utc), OffsetDateTime.parse("2021-01-01T17:30Z"), "ZonedDateTime America/New_York → UTC"), // LocalDateTime → UTC (interpreted at UTC)
        Arguments.of(LocalDateTime.of(2021, 1, 1, 12, 0, 0), mockConverterWithZone(utc), OffsetDateTime.parse("2021-01-01T12:00Z"), "LocalDateTime → UTC"), // LocalDate → UTC (midnight)
        Arguments.of(LocalDate.of(2021, 1, 1), mockConverterWithZone(utc), OffsetDateTime.parse("2021-01-01T00:00Z"), "LocalDate → UTC"), // Calendar (GMT+02:00) → UTC
        Arguments.of(calendarAt(2021, 1, 1, 2, 0, 0, "GMT+02:00"), mockConverterWithZone(utc), OffsetDateTime.parse("2021-01-01T00:00Z"), "Calendar GMT+02:00 → UTC"), // Timestamp → UTC
        Arguments.of(new Timestamp(1609459200000L), mockConverterWithZone(utc), OffsetDateTime.parse("2021-01-01T00:00Z"), "Timestamp → UTC"), // ZonedDateTime already UTC → UTC
        Arguments.of(ZonedDateTime.of(2021, 1, 1, 12, 30, 0, 0, ZoneId.of("UTC")), mockConverterWithZone(utc), OffsetDateTime.parse("2021-01-01T12:30Z"), "ZonedDateTime UTC → UTC"), // Instant → Asia/Tokyo
        Arguments.of(Instant.ofEpochMilli(1609459200000L), mockConverterWithZone(tokyo), OffsetDateTime.parse("2021-01-01T09:00+09:00"), "Instant → Asia/Tokyo"));
    }

    /* --------------------------------------------------------------
     *  Helper to build a Calendar set to a given date‑time and zone
     * -------------------------------------------------------------- */
    private static Calendar calendarAt(int year, int month, int day, int hour, int minute, int second, String tzId) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone(tzId));
        cal.setLenient(false);
        cal.set(year, month - 1, day, hour, minute, second);
        cal.set(Calendar.MILLISECOND, 0);
        return cal;
    }

    @Test
    void toOffsetDateTime_fromInstant_returnsCorrectOffsetDateTime() {
        // GIVEN
        Instant now = Instant.now();
        // WHEN
        OffsetDateTime actual = DoubleConversions.toOffsetDateTime(now, converter);
        // THEN
        OffsetDateTime expected = now.atZone(converter.getOptions().getZoneId()).toOffsetDateTime();
        assertEquals(expected, actual, "OffsetDateTime conversion from Instant should match expected value");
    }

    @Test
    void toOffsetDateTime_fromDate_returnsCorrectOffsetDateTime() {
        // GIVEN
        java.util.Date date = new java.util.Date();
        Instant instantFromDate = date.toInstant();
        // WHEN
        OffsetDateTime actual = DoubleConversions.toOffsetDateTime(date, converter);
        // THEN
        OffsetDateTime expected = instantFromDate.atZone(converter.getOptions().getZoneId()).toOffsetDateTime();
        assertEquals(expected, actual, "OffsetDateTime conversion from java.util.Date should match expected value");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("validConversionProvider")
    void toOffsetDateTime_validConversions(Object from, Converter converter, OffsetDateTime expected, String description) {
        // WHEN
        OffsetDateTime actual = DoubleConversions.toOffsetDateTime(from, converter);
        // THEN
        assertEquals(expected, actual, () -> "Conversion failed for case: " + description);
    }

    /* --------------------------------------------------------------
     *  Null argument handling
     * -------------------------------------------------------------- */
    @Test
    void toOffsetDateTime_nullSource_throwsNPE() {
        Converter converter = mockConverterWithZone(ZoneId.of("UTC"));
        assertThrows(NullPointerException.class, () -> DoubleConversions.toOffsetDateTime(null, converter), "Expected NPE when source object is null");
    }

    @Test
    void toOffsetDateTime_nullConverter_throwsNPE() {
        Instant instant = Instant.now();
        assertThrows(NullPointerException.class, () -> DoubleConversions.toOffsetDateTime(instant, null), "Expected NPE when converter argument is null");
    }

    /* --------------------------------------------------------------
     *  Invalid converter configuration
     * -------------------------------------------------------------- */
    @Test
    void toOffsetDateTime_converterWithNullOptions_throwsNPE() {
        Converter converter = mock(Converter.class);
        // options == null
        when(converter.getOptions()).thenReturn(null);
        Instant instant = Instant.now();
        assertThrows(NullPointerException.class, () -> DoubleConversions.toOffsetDateTime(instant, converter), "Expected NPE when converter.getOptions() returns null");
    }

    @Test
    void toOffsetDateTime_converterWithNullZoneId_throwsNPE() {
        Converter converter = mock(Converter.class);
        ConverterOptions options = mock(ConverterOptions.class);
        when(converter.getOptions()).thenReturn(options);
        // zoneId == null
        when(options.getZoneId()).thenReturn(null);
        Instant instant = Instant.now();
        assertThrows(NullPointerException.class, () -> DoubleConversions.toOffsetDateTime(instant, converter), "Expected NPE when converter's zoneId is null");
    }

    /* --------------------------------------------------------------
     *  Unsupported source types
     * -------------------------------------------------------------- */
    @Test
    void toOffsetDateTime_unsupportedString_throwsIAE() {
        Converter converter = mockConverterWithZone(ZoneId.of("UTC"));
        assertThrows(IllegalArgumentException.class, () -> DoubleConversions.toOffsetDateTime("2021-01-01T00:00Z", converter), "String source should not be convertible to OffsetDateTime");
    }

    @Test
    void toOffsetDateTime_unsupportedBoolean_throwsIAE() {
        Converter converter = mockConverterWithZone(ZoneId.of("UTC"));
        assertThrows(IllegalArgumentException.class, () -> DoubleConversions.toOffsetDateTime(Boolean.TRUE, converter), "Boolean source should not be convertible to OffsetDateTime");
    }

    /* --------------------------------------------------------------
     *  Source type lacking date component (LocalTime)
     * -------------------------------------------------------------- */
    @Test
    void toOffsetDateTime_localTimeWithoutDate_throwsIAE() {
        Converter converter = mockConverterWithZone(ZoneId.of("UTC"));
        LocalTime time = LocalTime.of(12, 34, 56);
        assertThrows(IllegalArgumentException.class, () -> DoubleConversions.toOffsetDateTime(time, converter), "LocalTime lacks date component and should cause IAE");
    }

    /* --------------------------------------------------------------
     *  Epoch milliseconds out of Instant range
     * -------------------------------------------------------------- */
    @Test
    void toOffsetDateTime_longBeyondInstantRange_throwsDateTimeException() {
        Converter converter = mockConverterWithZone(ZoneId.of("UTC"));
        // far beyond Instant.MAX
        Long tooBig = Long.MAX_VALUE;
        assertThrows(DateTimeException.class, () -> DoubleConversions.toOffsetDateTime(tooBig, converter), "Epoch millis outside Instant range should throw DateTimeException");
    }
}