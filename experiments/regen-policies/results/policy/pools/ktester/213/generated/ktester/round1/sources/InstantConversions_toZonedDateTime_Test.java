package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class InstantConversions_toZonedDateTime_Test {

    /* --------------------------------------------------------------------- */
    private static Converter mockConverterWithZone(ZoneId zoneId) {
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockOptions.getZoneId()).thenReturn(zoneId);
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        return mockConverter;
    }

    /**
     * Provides a stream of arguments for the valid conversion test.
     */
    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// UTC – the ZonedDateTime should have the same instant representation
        Arguments.of(Instant.parse("2023-01-01T12:00:00Z"), ZoneId.of("UTC"), ZonedDateTime.ofInstant(Instant.parse("2023-01-01T12:00:00Z"), ZoneId.of("UTC"))), // America/New_York – standard time (offset -05:00) on 2023‑01‑01
        Arguments.of(Instant.parse("2023-01-01T12:00:00Z"), ZoneId.of("America/New_York"), ZonedDateTime.ofInstant(Instant.parse("2023-01-01T12:00:00Z"), ZoneId.of("America/New_York"))), // Fixed instant with the system default zone – deterministic for testing
        Arguments.of(Instant.parse("2023-06-15T10:20:30Z"), ZoneId.systemDefault(), ZonedDateTime.ofInstant(Instant.parse("2023-06-15T10:20:30Z"), ZoneId.systemDefault())));
    }

    @Test
    void toZonedDateTime_convertsInstantUsingConverterZone() {
        // GIVEN
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        ZoneId zoneId = ZoneId.of("Europe/Paris");
        // Mock the ConverterOptions to return the desired ZoneId
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockOptions.getZoneId()).thenReturn(zoneId);
        // Mock the Converter to return the mocked options
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        // WHEN
        ZonedDateTime result = InstantConversions.toZonedDateTime(instant, mockConverter);
        // THEN
        assertEquals(instant.atZone(zoneId), result, "The ZonedDateTime should be the Instant at the Converter's ZoneId");
    }

    @Test
    void toZonedDateTime_invalidSource_throwsClassCastException() {
        // GIVEN
        Object notAnInstant = "2023-01-01T12:34:56Z";
        // Minimal mock – the method never reaches the options when the cast fails,
        // so we do not need any stubbing.
        Converter mockConverter = mock(Converter.class);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> InstantConversions.toZonedDateTime(notAnInstant, mockConverter), "A non‑Instant source should cause a ClassCastException");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] Instant {0} with zone {1}")
    @MethodSource("validConversionProvider")
    void toZonedDateTime_convertsInstantUsingProvidedZone(Instant instant, ZoneId zoneId, ZonedDateTime expected) {
        // GIVEN
        Converter mockConverter = mockConverterWithZone(zoneId);
        // WHEN
        ZonedDateTime result = InstantConversions.toZonedDateTime(instant, mockConverter);
        // THEN
        assertEquals(expected, result, () -> "Expected ZonedDateTime " + expected + " but got " + result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void toZonedDateTime_nullSource_throwsNullPointerException() {
        // GIVEN
        Instant from = null;
        Converter mockConverter = mockConverterWithZone(ZoneId.of("UTC"));
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> InstantConversions.toZonedDateTime(from, mockConverter), "Passing null as the source should throw NullPointerException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void toZonedDateTime_nullConverter_throwsNullPointerException() {
        // GIVEN
        Instant instant = Instant.parse("2023-01-01T12:00:00Z");
        Converter nullConverter = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> InstantConversions.toZonedDateTime(instant, nullConverter), "Passing null as the converter should throw NullPointerException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void toZonedDateTime_converterWithNullOptions_throwsNullPointerException() {
        // GIVEN
        Instant instant = Instant.parse("2023-01-01T12:00:00Z");
        Converter mockConverter = mock(Converter.class);
        // options are null
        when(mockConverter.getOptions()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> InstantConversions.toZonedDateTime(instant, mockConverter), "If converter.getOptions() returns null, a NullPointerException is expected");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void toZonedDateTime_optionsWithNullZoneId_throwsNullPointerException() {
        // GIVEN
        Instant instant = Instant.parse("2023-01-01T12:00:00Z");
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        // ZoneId is null
        when(mockOptions.getZoneId()).thenReturn(null);
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> InstantConversions.toZonedDateTime(instant, mockConverter), "If options.getZoneId() returns null, atZone(null) should throw NullPointerException");
    }
}
