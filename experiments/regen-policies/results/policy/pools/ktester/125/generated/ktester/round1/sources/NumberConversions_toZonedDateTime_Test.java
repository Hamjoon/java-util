package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Date;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.sql.Timestamp;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toZonedDateTime_Test {

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // Use a mock Converter that returns the system default zone.
        // This avoids the need to instantiate a real Converter (which requires a ConverterOptions instance).
        converter = converterWithZone(ZoneId.systemDefault());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference.
        converter = null;
    }

    /**
     * Creates a mock {@link Converter} whose {@link ConverterOptions#getZoneId()} returns the supplied {@code zone}.
     *
     * @param zone the zone that the mock should expose
     * @return a mocked {@link Converter}
     */
    private static Converter converterWithZone(ZoneId zone) {
        Converter mockConverter = mock(Converter.class);
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(zone);
        return mockConverter;
    }

    /**
     * Creates a mock {@link Converter} whose {@link Converter#getOptions()} returns {@code null}.
     * Used for the *null options* exception test.
     */
    private static Converter converterWithNullOptions() {
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.getOptions()).thenReturn(null);
        return mockConverter;
    }

    /**
     * Creates a mock {@link Converter} whose {@link ConverterOptions#getZoneId()} returns {@code null}.
     * Used for the *null zone* exception test.
     */
    private static Converter converterWithZoneNull() {
        Converter mockConverter = mock(Converter.class);
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(null);
        return mockConverter;
    }

    /**
     * Supplies the successful conversion test data.
     *
     * Each element is an array of three objects:
     * <ol>
     *   <li>The source object (the {@code from} argument)</li>
     *   <li>The {@link Converter} to use (pre‑configured with the expected zone)</li>
     *   <li>The expected {@link ZonedDateTime} result</li>
     * </ol>
     */
    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(// java.util.Date (epoch) → UTC
        Arguments.of(new Date(0L), converterWithZone(ZoneId.of("UTC")), ZonedDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneId.of("UTC"))), // Instant → America/New_York
        Arguments.of(Instant.parse("2023-01-15T12:34:56Z"), converterWithZone(ZoneId.of("America/New_York")), ZonedDateTime.ofInstant(Instant.parse("2023-01-15T12:34:56Z"), ZoneId.of("America/New_York"))), // LocalDateTime (no zone) → Asia/Tokyo (treated as if it were in that zone)
        Arguments.of(LocalDateTime.of(2022, 12, 31, 23, 59, 59), converterWithZone(ZoneId.of("Asia/Tokyo")), ZonedDateTime.of(LocalDateTime.of(2022, 12, 31, 23, 59, 59), ZoneId.of("Asia/Tokyo"))), // java.sql.Timestamp → Europe/Paris
        Arguments.of(Timestamp.valueOf("2021-07-04 08:15:30"), converterWithZone(ZoneId.of("Europe/Paris")), ZonedDateTime.ofInstant(Timestamp.valueOf("2021-07-04 08:15:30").toInstant(), ZoneId.of("Europe/Paris"))), // OffsetDateTime → Europe/Berlin (offset ignored, zone forced)
        Arguments.of(OffsetDateTime.parse("2020-05-20T10:20:30+02:00"), converterWithZone(ZoneId.of("Europe/Berlin")), ZonedDateTime.ofInstant(OffsetDateTime.parse("2020-05-20T10:20:30+02:00").toInstant(), ZoneId.of("Europe/Berlin"))), // ZonedDateTime (Sydney) → UTC (re‑zone)
        Arguments.of(ZonedDateTime.of(2022, 3, 10, 5, 0, 0, 0, ZoneId.of("Australia/Sydney")), converterWithZone(ZoneId.of("UTC")), ZonedDateTime.ofInstant(ZonedDateTime.of(2022, 3, 10, 5, 0, 0, 0, ZoneId.of("Australia/Sydney")).toInstant(), ZoneId.of("UTC"))));
    }

    @Test
    void testToZonedDateTimeFromDate() {
        // GIVEN
        Date now = new Date();
        ZoneId expectedZone = converter.getOptions().getZoneId();
        // WHEN
        ZonedDateTime result = NumberConversions.toZonedDateTime(now, converter);
        // THEN
        assertNotNull(result, "Resulting ZonedDateTime should not be null");
        assertEquals(expectedZone, result.getZone(), "Zone should match the converter's zone");
        assertEquals(now.toInstant(), result.toInstant(), "The instant represented by the ZonedDateTime must equal the Date's instant");
    }

    @Test
    void testToZonedDateTimeFromInstant() {
        // GIVEN
        Instant instant = Instant.now();
        Converter converter = converterWithZone(ZoneId.systemDefault());
        // WHEN
        ZonedDateTime result = NumberConversions.toZonedDateTime(instant, converter);
        // THEN
        assertNotNull(result);
        assertEquals(converter.getOptions().getZoneId(), result.getZone());
        assertEquals(instant, result.toInstant(), "ZonedDateTime should represent the same instant that was supplied");
    }

    @Test
    void testToZonedDateTimeFromString() {
        // GIVEN
        String iso = "2023-08-15T12:34:56Z";
        ZoneId expectedZone = converter.getOptions().getZoneId();
        // WHEN
        ZonedDateTime result = NumberConversions.toZonedDateTime(iso, converter);
        // THEN
        assertNotNull(result);
        assertEquals(expectedZone, result.getZone());
        assertEquals(java.time.Instant.parse(iso), result.toInstant(), "String should be converted to the correct instant");
    }

    @ParameterizedTest(name = "{index}: convert {0} with zone {1}")
    @MethodSource("successfulConversionProvider")
    void testToZonedDateTimeSuccessful(Object from, Converter converter, ZonedDateTime expected) {
        // WHEN
        ZonedDateTime actual = NumberConversions.toZonedDateTime(from, converter);
        // THEN
        assertNotNull(actual, "Result must not be null");
        assertEquals(expected, actual, () -> "Converted ZonedDateTime does not match expected value for source: " + from);
    }

    @Test
    void testToZonedDateTime_NullSourceThrowsNPE() {
        Converter converter = converterWithZone(ZoneId.of("UTC"));
        assertThrows(NullPointerException.class, () -> NumberConversions.toZonedDateTime(null, converter), "Passing a null source should raise NullPointerException");
    }

    @Test
    void testToZonedDateTime_NullConverterThrowsNPE() {
        Date date = new Date(0L);
        assertThrows(NullPointerException.class, () -> NumberConversions.toZonedDateTime(date, null), "Passing a null converter should raise NullPointerException");
    }

    @Test
    void testToZonedDateTime_NullOptionsThrowsNPE() {
        Date date = new Date(0L);
        Converter converter = converterWithNullOptions();
        assertThrows(NullPointerException.class, () -> NumberConversions.toZonedDateTime(date, converter), "Converter with null options should raise NullPointerException");
    }

    @Test
    void testToZonedDateTime_NullZoneIdThrowsNPE() {
        Date date = new Date(0L);
        Converter converter = converterWithZoneNull();
        assertThrows(NullPointerException.class, () -> NumberConversions.toZonedDateTime(date, converter), "Converter whose options contain a null ZoneId should raise NullPointerException");
    }

    @Test
    void testToZonedDateTime_UnsupportedSourceTypeThrowsIAE() {
        Object unsupported = new Object();
        Converter converter = converterWithZone(ZoneId.of("UTC"));
        assertThrows(IllegalArgumentException.class, () -> NumberConversions.toZonedDateTime(unsupported, converter), "Unsupported source type should raise IllegalArgumentException");
    }

    @Test
    void testToZonedDateTime_UnparsableStringThrowsIAE() {
        String badString = "not-a-date";
        Converter converter = converterWithZone(ZoneId.of("UTC"));
        assertThrows(IllegalArgumentException.class, () -> NumberConversions.toZonedDateTime(badString, converter), "Unparsable date‑time string should raise IllegalArgumentException");
    }

    @Test
    void testToZonedDateTime_NumericUnsupportedThrowsIAE() {
        java.math.BigDecimal bigDecimal = java.math.BigDecimal.valueOf(12345);
        Converter converter = converterWithZone(ZoneId.of("UTC"));
        assertThrows(IllegalArgumentException.class, () -> NumberConversions.toZonedDateTime(bigDecimal, converter), "Unsupported numeric type should raise IllegalArgumentException");
    }
}
