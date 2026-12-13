package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.sql.Timestamp;
import java.util.Calendar;
import java.util.TimeZone;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DateConversions_toLocalTime_Test {

    /**
     * A mock {@link Converter} used for all test cases.
     */
    @Mock
    private Converter mockConverter;

    /**
     * A mock {@link ConverterOptions} returned by {@code mockConverter.getOptions()}.
     */
    @Mock
    private ConverterOptions mockOptions;

    /**
     * Fixed zone used for deterministic results.
     */
    private static final ZoneId ZONE_UTC = ZoneId.of("UTC");

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock hierarchy so that DateConversions can obtain a ZoneId.
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(ZONE_UTC);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions to keep each test independent.
        clearInvocations(mockConverter, mockOptions);
    }

    /**
     * Provides a stream of arguments for successful conversions.
     * Each argument consists of:
     *   - the source object (Date, Timestamp, Long, Instant, Calendar)
     *   - the expected {@link LocalTime} after conversion
     */
    static Stream<Arguments> validConversionProvider() {
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        // java.util.Date
        Date date = Date.from(instant);
        // java.sql.Timestamp (nanoseconds are truncated when converting to LocalTime)
        Timestamp timestamp = Timestamp.from(instant);
        // Long epoch milliseconds
        Long epochMillis = instant.toEpochMilli();
        // Calendar in UTC (same instant as above)
        Calendar calUtc = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        calUtc.setTimeInMillis(instant.toEpochMilli());
        // Calendar in Europe/Berlin (offset +01:00 at the given date)
        Calendar calBerlin = Calendar.getInstance(TimeZone.getTimeZone("Europe/Berlin"));
        calBerlin.setTimeInMillis(instant.toEpochMilli());
        // UTC time part
        LocalTime expected = LocalTime.of(12, 34, 56);
        return Stream.of(Arguments.of(date, expected), Arguments.of(timestamp, expected), Arguments.of(epochMillis, expected), Arguments.of(instant, expected), // Calendar with UTC zone – should yield the same time
        Arguments.of(calUtc, expected), // Calendar with Berlin zone – the instant is the same, conversion uses UTC zone (mocked)
        Arguments.of(calBerlin, expected));
    }

    /**
     * Verifies that an {@link Instant} is correctly converted to {@link LocalTime}
     * using the zone supplied by {@link ConverterOptions}.
     */
    @Test
    void toLocalTime_fromInstant_returnsExpectedLocalTime() {
        // GIVEN
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        // WHEN
        LocalTime actual = DateConversions.toLocalTime(instant, mockConverter);
        // THEN
        LocalTime expected = LocalDateTime.ofInstant(instant, ZONE_UTC).toLocalTime();
        assertEquals(expected, actual, "LocalTime derived from Instant should match the expected value for the configured zone");
    }

    /**
     * Verifies that a {@link java.util.Date} is correctly converted to {@link LocalTime}.
     */
    @Test
    void toLocalTime_fromDate_returnsExpectedLocalTime() {
        // GIVEN
        Instant instant = Instant.parse("2023-06-15T08:15:30Z");
        Date date = Date.from(instant);
        // WHEN
        LocalTime actual = DateConversions.toLocalTime(date, mockConverter);
        // THEN
        LocalTime expected = LocalDateTime.ofInstant(instant, ZONE_UTC).toLocalTime();
        assertEquals(expected, actual, "LocalTime derived from java.util.Date should match the expected value for the configured zone");
    }

    /**
     * Verifies that a {@link java.sql.Timestamp} is correctly converted to {@link LocalTime}.
     */
    @Test
    void toLocalTime_fromTimestamp_returnsExpectedLocalTime() {
        // GIVEN
        Instant instant = Instant.parse("2022-12-31T23:59:59Z");
        java.sql.Timestamp timestamp = java.sql.Timestamp.from(instant);
        // WHEN
        LocalTime actual = DateConversions.toLocalTime(timestamp, mockConverter);
        // THEN
        LocalTime expected = LocalDateTime.ofInstant(instant, ZONE_UTC).toLocalTime();
        assertEquals(expected, actual, "LocalTime derived from Timestamp should match the expected value for the configured zone");
    }

    @ParameterizedTest(name = "[{index}] Convert {0} to LocalTime")
    @MethodSource("validConversionProvider")
    void toLocalTime_validSources_returnsExpectedLocalTime(Object source, LocalTime expected) {
        // WHEN
        LocalTime actual = DateConversions.toLocalTime(source, mockConverter);
        // THEN
        assertEquals(expected, actual, () -> "Expected LocalTime " + expected + " for source " + source);
    }

    @Test
    void toLocalTime_nullSource_throwsNullPointerException() {
        // GIVEN
        Object source = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> DateConversions.toLocalTime(source, mockConverter), "Null source should cause NullPointerException");
    }

    @Test
    void toLocalTime_nullConverter_throwsNullPointerException() {
        // GIVEN
        Date date = new Date();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> DateConversions.toLocalTime(date, null), "Null converter should cause NullPointerException");
    }

    @Test
    void toLocalTime_converterWithNullOptions_throwsNullPointerException() {
        // GIVEN
        Date date = new Date();
        // options are null
        when(mockConverter.getOptions()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> DateConversions.toLocalTime(date, mockConverter), "Converter with null options should cause NullPointerException");
    }

    @Test
    void toLocalTime_converterWithNullZoneId_throwsNullPointerException() {
        // GIVEN
        Date date = new Date();
        // zoneId is null
        when(mockOptions.getZoneId()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> DateConversions.toLocalTime(date, mockConverter), "Converter with null zoneId should cause NullPointerException");
    }

    @Test
    void toLocalTime_unsupportedSourceType_throwsIllegalArgumentException() {
        // GIVEN
        Object unsupported = new Object();
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> DateConversions.toLocalTime(unsupported, mockConverter), "Unsupported source type should cause IllegalArgumentException");
    }

    @Test
    void toLocalTime_sourceConversionReturnsNull_throwsNullPointerException() {
        // GIVEN
        // According to the specification, LocalDate cannot be converted to Instant,
        // so toInstant will return null leading to NPE.
        LocalDate localDate = LocalDate.of(2023, 1, 1);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> DateConversions.toLocalTime(localDate, mockConverter), "Conversion returning null Instant should cause NullPointerException");
    }

    @Test
    void toLocalTime_invalidStringFormat_throwsIllegalArgumentException() {
        // GIVEN
        String badString = "not-a-date";
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> DateConversions.toLocalTime(badString, mockConverter), "Malformed date string should cause IllegalArgumentException");
    }

    @Test
    void toLocalTime_calendarWithDifferentZone_matchingConverterZone() {
        // Calendar set to 2023-01-01T12:34:56+02:00 (Europe/Berlin)
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("Europe/Berlin"));
        cal.set(Calendar.YEAR, 2023);
        cal.set(Calendar.MONTH, Calendar.JANUARY);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 12);
        cal.set(Calendar.MINUTE, 34);
        cal.set(Calendar.SECOND, 56);
        cal.set(Calendar.MILLISECOND, 0);
        // Converter's zone matches the calendar's zone
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("Europe/Berlin"));
        // WHEN
        LocalTime actual = DateConversions.toLocalTime(cal, mockConverter);
        // THEN
        assertEquals(LocalTime.of(12, 34, 56), actual, "When converter zone matches calendar zone, time part should be unchanged");
    }

    @Test
    void toLocalTime_calendarWithDifferentZone_converterZoneUtc() {
        // Calendar set to 2023-01-01T12:34:56+02:00 (Europe/Berlin)
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("Europe/Berlin"));
        cal.set(Calendar.YEAR, 2023);
        cal.set(Calendar.MONTH, Calendar.JANUARY);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 12);
        cal.set(Calendar.MINUTE, 34);
        cal.set(Calendar.SECOND, 56);
        cal.set(Calendar.MILLISECOND, 0);
        // Converter's zone is UTC (default from @BeforeEach)
        // Expected time = 10:34:56 (UTC is two hours behind Berlin)
        LocalTime expected = LocalTime.of(10, 34, 56);
        // WHEN
        LocalTime actual = DateConversions.toLocalTime(cal, mockConverter);
        // THEN
        assertEquals(expected, actual, "UTC conversion of a Berlin calendar should adjust the time by -2 hours");
    }
}
