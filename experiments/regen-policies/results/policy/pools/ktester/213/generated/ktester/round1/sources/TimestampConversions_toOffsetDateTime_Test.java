package com.cedarsoftware.util.convert;

import java.sql.Timestamp;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class TimestampConversions_toOffsetDateTime_Test {

    private Converter converter;

    private DefaultConverterOptions options;

    @BeforeEach
    void setupBeforeEach() {
        // Use a fresh options instance for each test so we can control the ZoneId
        options = new DefaultConverterOptions();
        // The default ZoneId is the system default; we will override it in each test as needed
        converter = new Converter(options);
    }

    /**
     * Helper that creates a {@link Timestamp} from the supplied date‑time components
     * using the supplied {@link ZoneId}. The resulting {@code Timestamp} represents
     * the same instant that would be produced by the conversion logic under test.
     */
    private static Timestamp createTimestamp(String date, int hour, int minute, int second, int nano, ZoneId zone) {
        LocalDateTime ldt = LocalDateTime.of(// year
        Integer.parseInt(date.substring(0, 4)), // month
        Integer.parseInt(date.substring(5, 7)), // day
        Integer.parseInt(date.substring(8, 10)), hour, minute, second, nano);
        ZonedDateTime zdt = ZonedDateTime.of(ldt, zone);
        return Timestamp.from(zdt.toInstant());
    }

    /**
     * Creates a {@link Timestamp} from a ISO‑8601 date‑time string (no zone information).
     * The string is interpreted as a local date‑time in UTC, matching the way the
     * test data is expressed.
     */
    private static Timestamp ts(String isoDateTime) {
        return Timestamp.valueOf(isoDateTime);
    }

    /**
     * Supplies all valid conversion scenarios from the JSON specification.
     */
    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// UTC – simple case
        Arguments.of(ts("2023-03-25 12:34:56.123456789"), ZoneId.of("UTC"), "2023-03-25T12:34:56.123456789Z"), // America/New_York – summer (DST, offset -04:00)
        Arguments.of(ts("2023-07-01 15:00:00.000000000"), ZoneId.of("America/New_York"), "2023-07-01T11:00:00-04:00"), // America/New_York – winter (standard time, offset -05:00)
        Arguments.of(ts("2023-01-15 10:00:00.000000000"), ZoneId.of("America/New_York"), "2023-01-15T05:00:00-05:00"), // Asia/Kathmandu – non‑hour offset +05:45
        Arguments.of(ts("2023-03-25 12:34:56.123456789"), ZoneId.of("Asia/Kathmandu"), "2023-03-25T18:19:56.123456789+05:45"), // Fixed offset +02:30
        Arguments.of(ts("2023-03-25 12:34:56.123456789"), ZoneOffset.ofHoursMinutes(2, 30), "2023-03-25T15:04:56.123456789+02:30"), // Boundary – epoch
        Arguments.of(Timestamp.from(Instant.EPOCH), ZoneId.of("UTC"), "1970-01-01T00:00:00Z"), // Boundary – just before epoch
        Arguments.of(Timestamp.valueOf("1969-12-31 23:59:59.999"), ZoneId.of("UTC"), "1969-12-31T23:59:59.999Z"), // Far future – year 3000
        Arguments.of(ts("3000-01-01 00:00:00.000000000"), ZoneId.of("UTC"), "3000-01-01T00:00:00Z"), // Far past – year 1900
        Arguments.of(ts("1900-01-01 00:00:00.000000000"), ZoneId.of("UTC"), "1900-01-01T00:00:00Z"));
    }

    /**
     * Utility method to set the ZoneId on DefaultConverterOptions via reflection.
     * This is required because DefaultConverterOptions does not expose a public
     * setter for the ZoneId.
     */
    private static void setOptionsZoneId(DefaultConverterOptions opts, ZoneId zone) {
        try {
            Field f = opts.getClass().getDeclaredField("zoneId");
            f.setAccessible(true);
            f.set(opts, zone);
        } catch (Exception e) {
            throw new RuntimeException("Unable to set zoneId via reflection", e);
        }
    }

    @Test
    void testToOffsetDateTime_usesConverterZoneId_Utc() {
        // Arrange – force the converter to use UTC
        setOptionsZoneId(options, ZoneId.of("UTC"));
        Timestamp ts = createTimestamp("2023-06-15", 12, 34, 56, 123_456_789, ZoneId.of("UTC"));
        // Act
        OffsetDateTime result = TimestampConversions.toOffsetDateTime(ts, converter);
        // Expected value – the same instant expressed in UTC
        OffsetDateTime expected = ZonedDateTime.ofInstant(ts.toInstant(), ZoneId.of("UTC")).toOffsetDateTime();
        // Assert
        assertEquals(expected, result, "OffsetDateTime should be calculated using the Converter's UTC ZoneId");
    }

    @Test
    void testToOffsetDateTime_usesConverterZoneId_NonUtc() {
        // Arrange – use a non‑UTC zone (America/New_York, which is UTC‑05:00 or UTC‑04:00 depending on DST)
        ZoneId testZone = ZoneId.of("America/New_York");
        setOptionsZoneId(options, testZone);
        // timestamp created from UTC
        Timestamp ts = createTimestamp("2022-12-01", 8, 15, 30, 0, ZoneId.of("UTC"));
        // Act
        OffsetDateTime result = TimestampConversions.toOffsetDateTime(ts, converter);
        // Expected – the same instant expressed in the New York zone
        OffsetDateTime expected = ZonedDateTime.ofInstant(ts.toInstant(), testZone).toOffsetDateTime();
        // Assert
        assertEquals(expected, result, "OffsetDateTime should reflect the ZoneId configured in the Converter");
    }

    @Test
    void testToOffsetDateTime_nullTimestamp_throwsNpe() {
        // Arrange
        Timestamp nullTs = null;
        // Act & Assert
        assertThrows(NullPointerException.class, () -> TimestampConversions.toOffsetDateTime(nullTs, converter), "Passing a null Timestamp should result in a NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] zone={1} expected={2}")
    @MethodSource("validConversionProvider")
    void testToOffsetDateTime_validConversions(Timestamp input, ZoneId zone, String expectedIso) {
        // Arrange
        setOptionsZoneId(options, zone);
        // Act
        OffsetDateTime result = TimestampConversions.toOffsetDateTime(input, converter);
        // Assert
        OffsetDateTime expected = OffsetDateTime.parse(expectedIso);
        assertEquals(expected, result, () -> "Expected OffsetDateTime " + expected + " for zone " + zone);
        // Also verify that the instant is unchanged
        assertEquals(input.toInstant(), result.toInstant(), "The instant of the result must equal the instant of the source Timestamp");
    }

    /* --------------------------------------------------------------
     *  Instant‑consistency check (zone does not affect the underlying instant)
     * -------------------------------------------------------------- */
    @Test
    void testToOffsetDateTime_instantConsistency() {
        Timestamp ts = ts("2022-02-02 02:02:02.222000000");
        setOptionsZoneId(options, ZoneId.of("America/Los_Angeles"));
        OffsetDateTime result = TimestampConversions.toOffsetDateTime(ts, converter);
        assertEquals(ts.toInstant(), result.toInstant(), "Resulting OffsetDateTime must represent the same instant as the source Timestamp");
    }

    @Test
    void testToOffsetDateTime_nullTimestamp_throwsNPE() {
        assertThrows(NullPointerException.class, () -> TimestampConversions.toOffsetDateTime(null, converter), "Passing a null Timestamp should throw NullPointerException");
    }

    @Test
    void testToOffsetDateTime_invalidSourceType_throwsClassCastException() {
        // any non‑Timestamp object
        Object notATimestamp = new java.util.Date();
        assertThrows(ClassCastException.class, () -> TimestampConversions.toOffsetDateTime(notATimestamp, converter), "Providing a non‑Timestamp source must cause a ClassCastException");
    }

    @Test
    void testToOffsetDateTime_nullConverter_throwsNPE() {
        Timestamp ts = ts("2023-03-25 12:34:56.000000000");
        assertThrows(NullPointerException.class, () -> TimestampConversions.toOffsetDateTime(ts, null), "A null Converter should cause NullPointerException when accessed");
    }

    @Test
    void testToOffsetDateTime_converterWithNullOptions_throwsNPE() {
        // Mock a Converter whose getOptions() returns null
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.getOptions()).thenReturn(null);
        Timestamp ts = ts("2023-03-25 12:34:56.000000000");
        assertThrows(NullPointerException.class, () -> TimestampConversions.toOffsetDateTime(ts, mockConverter), "Converter with null Options should throw NPE when getZoneId() is invoked");
    }

    @Test
    void testToOffsetDateTime_optionsWithNullZoneId_throwsNPE() {
        // Mock Options to return null ZoneId
        DefaultConverterOptions mockOptions = mock(DefaultConverterOptions.class);
        when(mockOptions.getZoneId()).thenReturn(null);
        // Mock Converter to return the mocked Options
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        Timestamp ts = ts("2023-03-25 12:34:56.000000000");
        assertThrows(NullPointerException.class, () -> TimestampConversions.toOffsetDateTime(ts, mockConverter), "Null ZoneId in Options should cause NullPointerException in ZonedDateTime.ofInstant");
    }

    @Test
    void testToOffsetDateTime_instantMax_throwsDateTimeException() {
        Timestamp ts = Timestamp.from(Instant.MAX);
        setOptionsZoneId(options, ZoneId.of("UTC"));
        assertThrows(DateTimeException.class, () -> TimestampConversions.toOffsetDateTime(ts, converter), "Instant.MAX is outside the supported range of ZonedDateTime and should throw DateTimeException");
    }

    @Test
    void testToOffsetDateTime_instantMin_throwsDateTimeException() {
        Timestamp ts = Timestamp.from(Instant.MIN);
        setOptionsZoneId(options, ZoneId.of("UTC"));
        assertThrows(DateTimeException.class, () -> TimestampConversions.toOffsetDateTime(ts, converter), "Instant.MIN is outside the supported range of ZonedDateTime and should throw DateTimeException");
    }
}
