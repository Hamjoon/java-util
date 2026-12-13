package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Date;
import java.time.ZoneId;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.DateTimeException;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DoubleConversions_toSqlDate_Test {

    /* --------------------------------------------------------------------- */
    @Mock
    private Converter mockConverter;

    @Mock
    private ConverterOptions mockOptions;

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock hierarchy used by every test.
        when(mockConverter.getOptions()).thenReturn(mockOptions);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to avoid cross‑test contamination.
        reset(mockConverter, mockOptions);
    }

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// Zero seconds, UTC
        Arguments.of(0.0, "UTC", "1970-01-01", null, "Zero seconds since epoch with UTC zone should return the epoch date."), // One day after epoch, UTC
        Arguments.of(86400.0, "UTC", "1970-01-02", null, "One day (86,400 seconds) after epoch with UTC zone should return 1970-01-02."), // Negative one day, UTC
        Arguments.of(-86400.0, "UTC", "1969-12-31", null, "Negative seconds (one day before epoch) with UTC zone should return the previous day."), // Large positive value, UTC
        Arguments.of(1500000000.0, "UTC", "2017-07-14", null, "A large positive epoch value (1500000000 seconds) maps to 2017-07-14 in UTC."), // NaN -> 0, UTC
        Arguments.of(Double.NaN, "UTC", "1970-01-01", null, "NaN cast to long becomes 0, so the method should return the epoch date."), // Zero seconds, Los Angeles (UTC‑8 in winter)
        Arguments.of(0.0, "America/Los_Angeles", "1969-12-31", null, "Zero epoch seconds interpreted in America/Los_Angeles (UTC‑8) results in the previous calendar day."));
    }

    private static Stream<Arguments> fractionalSecondsProvider() {
        return Stream.of(Arguments.of(0.75, "UTC", "1970-01-01", null, "Fractional seconds less than 1 are truncated to 0, so the epoch date is returned in UTC."), Arguments.of(86400.9, "UTC", "1970-01-02", null, "Fractional part is discarded; 86400.9 becomes 86400 seconds, yielding the next day in UTC."));
    }

    private static Stream<Arguments> largeNegativeProvider() {
        return Stream.of(Arguments.of(-31536000.0, "UTC", "1969-01-01", null, "Exactly one non‑leap year before the epoch; verifies correct handling of large negative values."), Arguments.of(-63115200.0, "UTC", "1968-01-01", null, "Two years before the epoch; tests further negative range."));
    }

    private static Stream<Arguments> differentTimeZonesProvider() {
        return Stream.of(Arguments.of(0.0, "America/New_York", "1969-12-31", null, "Epoch instant in America/New_York (UTC‑5) falls on the previous calendar day."), Arguments.of(0.0, "Pacific/Honolulu", "1969-12-31", null, "Epoch instant in Pacific/Honolulu (UTC‑10) also maps to the prior day."));
    }

    private static Stream<Arguments> infiniteValuesProvider() {
        return Stream.of(Arguments.of(Double.POSITIVE_INFINITY, "UTC", null, DateTimeException.class, "Positive infinity casts to Long.MAX_VALUE, which is out of the supported Instant range, causing DateTimeException."), Arguments.of(Double.NEGATIVE_INFINITY, "UTC", null, DateTimeException.class, "Negative infinity casts to Long.MIN_VALUE, also out of range for Instant, resulting in DateTimeException."));
    }

    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(// String cannot be cast to Double
        Arguments.of("123", "UTC", null, ClassCastException.class, "A String cannot be cast to Double; the method should throw ClassCastException."), // Null 'from' leads to NPE
        Arguments.of(null, "UTC", null, NullPointerException.class, "Null 'from' leads to NPE when unboxing to Double."), // Null converter leads to NPE
        Arguments.of(0.0, "null", null, NullPointerException.class, "A null Converter causes NPE when accessing its options/ZoneId."));
    }

    private static Stream<Arguments> overflowValuesProvider() {
        return Stream.of(Arguments.of(Double.MAX_VALUE, "UTC", null, DateTimeException.class, "Casting Double.MAX_VALUE to long yields Long.MAX_VALUE; Instant.ofEpochSecond(Long.MAX_VALUE) exceeds the supported range and throws DateTimeException."), Arguments.of(-1.0E20, "UTC", null, DateTimeException.class, "A very large negative double casts to Long.MIN_VALUE; Instant.ofEpochSecond(Long.MIN_VALUE) is out of range, causing DateTimeException."));
    }

    @Test
    void toSqlDate_usesUtcZone_ReturnsExactDate() {
        // GIVEN
        // 2021‑06‑01T00:00:00Z
        double epochSeconds = 1622505600.0;
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        // WHEN
        Date result = DoubleConversions.toSqlDate(epochSeconds, mockConverter);
        // THEN
        assertEquals(Date.valueOf("2021-06-01"), result, "UTC conversion should produce the same calendar date as the epoch instant");
    }

    @Test
    void toSqlDate_usesLosAngelesZone_ReturnsPreviousDate() {
        // GIVEN
        // 2021‑06‑01T00:00:00Z
        double epochSeconds = 1622505600.0;
        // Los Angeles is UTC‑07:00 in June (Daylight Saving Time)
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("America/Los_Angeles"));
        // WHEN
        Date result = DoubleConversions.toSqlDate(epochSeconds, mockConverter);
        // THEN
        // 2021‑06‑01 00:00:00Z -> 2021‑05‑31 17:00:00‑07:00, thus the local date is 2021‑05‑31
        assertEquals(Date.valueOf("2021-05-31"), result, "Conversion should respect the supplied ZoneId and adjust the date accordingly");
    }

    @Test
    void toSqlDate_nonDoubleSource_throwsClassCastException() {
        // GIVEN
        String notADouble = "not a double";
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> DoubleConversions.toSqlDate(notADouble, mockConverter), "A source that is not a Double must result in a ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("validConversionProvider")
    void toSqlDate_validConversions(Object from, String zoneId, String expectedDate, Class<? extends Throwable> ignored, String description) {
        // Configure zone for this invocation
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of(zoneId));
        Date result = DoubleConversions.toSqlDate(from, mockConverter);
        assertEquals(Date.valueOf(expectedDate), result, () -> "Failed: " + description);
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("fractionalSecondsProvider")
    void toSqlDate_fractionalSeconds(Object from, String zoneId, String expectedDate, Class<? extends Throwable> ignored, String description) {
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of(zoneId));
        Date result = DoubleConversions.toSqlDate(from, mockConverter);
        assertEquals(Date.valueOf(expectedDate), result, () -> "Failed: " + description);
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("largeNegativeProvider")
    void toSqlDate_largeNegativeSeconds(Object from, String zoneId, String expectedDate, Class<? extends Throwable> ignored, String description) {
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of(zoneId));
        Date result = DoubleConversions.toSqlDate(from, mockConverter);
        assertEquals(Date.valueOf(expectedDate), result, () -> "Failed: " + description);
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("differentTimeZonesProvider")
    void toSqlDate_differentTimeZones(Object from, String zoneId, String expectedDate, Class<? extends Throwable> ignored, String description) {
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of(zoneId));
        Date result = DoubleConversions.toSqlDate(from, mockConverter);
        assertEquals(Date.valueOf(expectedDate), result, () -> "Failed: " + description);
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("infiniteValuesProvider")
    void toSqlDate_infiniteValues(Object from, String zoneId, String ignoredDate, Class<? extends Throwable> expectedException, String description) {
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of(zoneId));
        assertThrows(expectedException, () -> DoubleConversions.toSqlDate(from, mockConverter), () -> "Failed: " + description);
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("invalidInputProvider")
    void toSqlDate_invalidInputs(Object from, String zoneId, String ignoredDate, Class<? extends Throwable> expectedException, String description) {
        // For the null‑converter case we deliberately pass a null Converter.
        Converter converterToUse = "null".equals(zoneId) ? null : mockConverter;
        // Configure zone only when a real converter is used.
        if (converterToUse != null) {
            when(mockOptions.getZoneId()).thenReturn(ZoneId.of(zoneId));
        }
        assertThrows(expectedException, () -> DoubleConversions.toSqlDate(from, converterToUse), () -> "Failed: " + description);
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("overflowValuesProvider")
    void toSqlDate_overflowValues(Object from, String zoneId, String ignoredDate, Class<? extends Throwable> expectedException, String description) {
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of(zoneId));
        assertThrows(expectedException, () -> DoubleConversions.toSqlDate(from, mockConverter), () -> "Failed: " + description);
    }
}
