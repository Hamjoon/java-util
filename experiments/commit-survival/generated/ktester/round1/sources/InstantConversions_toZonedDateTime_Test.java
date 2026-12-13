package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.time.*;
import java.util.Date;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class InstantConversions_toZonedDateTime_Test {

    /**
     * Mocked {@link Converter} used in all tests.
     */
    private Converter mockConverter;

    /**
     * Mocked {@link ConverterOptions} returned by {@link Converter#getOptions()}.
     */
    private ConverterOptions mockOptions;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise fresh mocks for each test.
        mockConverter = mock(Converter.class);
        mockOptions = mock(ConverterOptions.class);
        // Use lenient stubbing because many tests create their own converters
        // and do not use these mocks. Lenient stubbing prevents UnnecessaryStubbingException.
        lenient().when(mockConverter.getOptions()).thenReturn(mockOptions);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to avoid cross‑test contamination.
        clearInvocations(mockConverter, mockOptions);
    }

    /**
     * Creates a mock {@link Converter} that returns a {@link ConverterOptions}
     * whose {@link ConverterOptions#getZoneId()} yields the supplied {@code zoneId}.
     *
     * @param zoneId the zone identifier; may be {@code null}
     * @return a mock {@link Converter}
     */
    private static Converter converterWithZoneId(String zoneId) {
        Converter converter = mock(Converter.class);
        ConverterOptions options = mock(ConverterOptions.class);
        // Use lenient stubbing here because some tests (e.g., the invalid‑source test)
        // never actually invoke these methods, and strict stubbing would raise
        // UnnecessaryStubbingException.
        lenient().when(converter.getOptions()).thenReturn(options);
        ZoneId zid = zoneId != null ? ZoneId.of(zoneId) : null;
        lenient().when(options.getZoneId()).thenReturn(zid);
        return converter;
    }

    /**
     * Creates a mock {@link Converter} that returns {@code null} for {@link Converter#getOptions()}.
     *
     * @return a mock {@link Converter} with null options
     */
    private static Converter converterWithNullOptions() {
        Converter converter = mock(Converter.class);
        when(converter.getOptions()).thenReturn(null);
        return converter;
    }

    private static Stream<Arguments> normalConversionProvider() {
        return Stream.of(Arguments.of("UTC zone conversion", Instant.parse("2023-01-01T12:34:56Z"), "UTC", ZonedDateTime.of(2023, 1, 1, 12, 34, 56, 0, ZoneId.of("UTC"))), Arguments.of("America/New_York standard‑time conversion (offset -05:00)", Instant.parse("2023-01-01T12:34:56Z"), "America/New_York", ZonedDateTime.of(2023, 1, 1, 7, 34, 56, 0, ZoneId.of("America/New_York"))), Arguments.of("Epoch instant in UTC", Instant.ofEpochSecond(0), "UTC", ZonedDateTime.of(1970, 1, 1, 0, 0, 0, 0, ZoneId.of("UTC"))), Arguments.of("Far‑future instant in UTC", Instant.parse("9999-12-31T23:59:59Z"), "UTC", ZonedDateTime.of(9999, 12, 31, 23, 59, 59, 0, ZoneId.of("UTC"))), Arguments.of("Instant with nanosecond precision in UTC", Instant.parse("2023-01-01T12:34:56.123456789Z"), "UTC", ZonedDateTime.of(2023, 1, 1, 12, 34, 56, 123_456_789, ZoneId.of("UTC"))), Arguments.of("Fixed offset zone UTC+02:00", Instant.parse("2023-01-01T12:34:56Z"), "UTC+02:00", ZonedDateTime.of(2023, 1, 1, 14, 34, 56, 0, ZoneId.of("UTC+02:00"))), Arguments.of("Europe/Paris during DST transition (spring forward)", Instant.parse("2023-03-26T01:30:00Z"), "Europe/Paris", // 2023‑03‑26 03:30:00+02:00 (Paris switches to +02 at 02:00)
        ZonedDateTime.of(2023, 3, 26, 3, 30, 0, 0, ZoneId.of("Europe/Paris"))));
    }

    private static Stream<Arguments> invalidSourceProvider() {
        return Stream.of(Arguments.of("String representation of an instant", "2023-01-01T12:34:56Z"), Arguments.of("java.util.Date instance", new Date()));
    }

    @Test
    void toZonedDateTime_WithUtcZone_ReturnsCorrectZonedDateTime() {
        // GIVEN
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        ZoneId utc = ZoneId.of("UTC");
        when(mockOptions.getZoneId()).thenReturn(utc);
        // WHEN
        ZonedDateTime result = InstantConversions.toZonedDateTime(instant, mockConverter);
        // THEN
        ZonedDateTime expected = ZonedDateTime.ofInstant(instant, utc);
        assertEquals(expected, result);
        verify(mockOptions).getZoneId();
    }

    @Test
    void toZonedDateTime_WithNewYorkZone_ReturnsCorrectZonedDateTime() {
        // GIVEN
        Instant instant = Instant.parse("2023-06-15T08:00:00Z");
        ZoneId newYork = ZoneId.of("America/New_York");
        when(mockOptions.getZoneId()).thenReturn(newYork);
        // WHEN
        ZonedDateTime result = InstantConversions.toZonedDateTime(instant, mockConverter);
        // THEN
        ZonedDateTime expected = ZonedDateTime.ofInstant(instant, newYork);
        assertEquals(expected, result);
        verify(mockOptions).getZoneId();
    }

    @Test
    void toZonedDateTime_NullInstant_ThrowsNullPointerException() {
        // GIVEN
        Converter converter = converterWithZoneId("UTC");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> InstantConversions.toZonedDateTime(null, converter), "Expected NPE when 'from' is null");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("normalConversionProvider")
    void toZonedDateTime_NormalConversions(String description, Instant instant, String zoneId, ZonedDateTime expected) {
        // GIVEN
        Converter converter = converterWithZoneId(zoneId);
        // WHEN
        ZonedDateTime result = InstantConversions.toZonedDateTime(instant, converter);
        // THEN
        assertEquals(expected, result, "ZonedDateTime does not match expected value");
    }

    @Test
    void toZonedDateTime_NullConverter_ThrowsNullPointerException() {
        // GIVEN
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> InstantConversions.toZonedDateTime(instant, null), "Expected NPE when 'converter' is null");
    }

    @Test
    void toZonedDateTime_NullOptions_ThrowsNullPointerException() {
        // GIVEN
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        Converter converter = converterWithNullOptions();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> InstantConversions.toZonedDateTime(instant, converter), "Expected NPE when converter.getOptions() returns null");
    }

    @Test
    void toZonedDateTime_NullZoneId_ThrowsNullPointerException() {
        // GIVEN
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        // options.getZoneId() == null
        Converter converter = converterWithZoneId(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> InstantConversions.toZonedDateTime(instant, converter), "Expected NPE when options.getZoneId() returns null");
    }

    @ParameterizedTest(name = "[{index}] Invalid source type: {0}")
    @MethodSource("invalidSourceProvider")
    void toZonedDateTime_InvalidSourceType(String description, Object invalidSource) {
        // GIVEN
        Converter converter = converterWithZoneId("UTC");
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> InstantConversions.toZonedDateTime(invalidSource, converter), "Expected ClassCastException for source: " + description);
    }

    @Test
    void toZonedDateTime_NullInstant_ThrowsNullPointerException_Existing() {
        // GIVEN
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> InstantConversions.toZonedDateTime(null, mockConverter));
    }
}
