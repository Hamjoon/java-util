package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Date;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TimestampConversions_toLocalDateTime_Test {

    @Mock
    private Converter converter;

    @Mock
    private ConverterOptions options;

    @BeforeEach
    void setupBeforeEach() {
        // By default the converter returns the mocked options object.
        when(converter.getOptions()).thenReturn(options);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference
        reset(converter, options);
    }

    // -------------------------------------------------------------------------
    private static Stream<Arguments> invalidFromProvider() {
        return Stream.of(// a String
        Arguments.of("2023-05-15T10:30:45"), // a java.util.Date
        Arguments.of(Date.from(Instant.now())));
    }

    @Test
    void toLocalDateTime_WithUtcZone_ReturnsSameLocalDateTime() {
        // GIVEN
        // Timestamp representing 2023‑03‑15T10:20:30.123456789Z
        Timestamp ts = Timestamp.valueOf("2023-03-15 10:20:30.123456789");
        when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        // WHEN
        LocalDateTime result = TimestampConversions.toLocalDateTime(ts, converter);
        // THEN
        // In UTC the LocalDateTime should be identical to the timestamp's instant representation
        LocalDateTime expected = ts.toInstant().atZone(ZoneId.of("UTC")).toLocalDateTime();
        assertEquals(expected, result);
    }

    @Test
    void toLocalDateTime_WithNonUtcZone_ReturnsAdjustedLocalDateTime() {
        // GIVEN
        // Timestamp representing 2023‑01‑01T12:00:00Z
        Timestamp ts = Timestamp.valueOf("2023-01-01 12:00:00.0");
        // Use a zone that is behind UTC (e.g., America/New_York, which is UTC‑05:00 in winter)
        ZoneId zone = ZoneId.of("America/New_York");
        when(options.getZoneId()).thenReturn(zone);
        // WHEN
        LocalDateTime result = TimestampConversions.toLocalDateTime(ts, converter);
        // THEN
        // Convert the instant to the target zone and compare
        LocalDateTime expected = ts.toInstant().atZone(zone).toLocalDateTime();
        assertEquals(expected, result);
    }

    @Test
    void toLocalDateTime_NullTimestamp_ThrowsClassCastException() {
        // GIVEN
        Object notATimestamp = "not a timestamp";
        when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> TimestampConversions.toLocalDateTime(notATimestamp, converter));
    }

    // -------------------------------------------------------------------------
    @Test
    void toLocalDateTime_ValidConversion_UtcZone_ReturnsSameLocalDateTime() {
        // GIVEN
        Timestamp ts = Timestamp.valueOf("2023-05-15 10:30:45");
        when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        // WHEN
        LocalDateTime result = TimestampConversions.toLocalDateTime(ts, converter);
        // THEN
        LocalDateTime expected = LocalDateTime.of(2023, 5, 15, 10, 30, 45);
        assertEquals(expected, result, "When the converter's zone is UTC the LocalDateTime should be identical to the timestamp's fields.");
    }

    // -------------------------------------------------------------------------
    @Test
    void toLocalDateTime_ValidConversion_NonUtcZone_ReturnsAdjustedLocalDateTime() {
        // GIVEN
        Timestamp ts = Timestamp.valueOf("2023-05-15 10:30:45");
        ZoneId newYork = ZoneId.of("America/New_York");
        when(options.getZoneId()).thenReturn(newYork);
        // WHEN
        LocalDateTime result = TimestampConversions.toLocalDateTime(ts, converter);
        // THEN
        // Compute the expected value using the same conversion logic that the
        // implementation relies on (this also validates that the zone is honoured).
        LocalDateTime expected = ts.toInstant().atZone(newYork).toLocalDateTime();
        assertEquals(expected, result, "The LocalDateTime must be shifted according to the supplied non‑UTC zone.");
    }

    // -------------------------------------------------------------------------
    @Test
    void toLocalDateTime_NullFrom_ThrowsNullPointerException() {
        // GIVEN
        when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> TimestampConversions.toLocalDateTime(null, converter), "Passing null as the 'from' argument should result in a NullPointerException.");
    }

    @ParameterizedTest(name = "Invalid from type: {0}")
    @MethodSource("invalidFromProvider")
    void toLocalDateTime_InvalidFromType_ThrowsClassCastException(Object invalidFrom) {
        // GIVEN
        when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> TimestampConversions.toLocalDateTime(invalidFrom, converter), "A non‑Timestamp 'from' argument must cause a ClassCastException.");
    }

    // -------------------------------------------------------------------------
    @Test
    void toLocalDateTime_NullConverter_ThrowsNullPointerException() {
        // GIVEN
        Timestamp ts = Timestamp.valueOf("2023-05-15 10:30:45");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> TimestampConversions.toLocalDateTime(ts, null), "Passing a null Converter should result in a NullPointerException.");
    }

    // -------------------------------------------------------------------------
    @Test
    void toLocalDateTime_ConverterReturnsNullOptions_ThrowsNullPointerException() {
        // GIVEN
        Timestamp ts = Timestamp.valueOf("2023-05-15 10:30:45");
        // simulate a badly configured converter
        when(converter.getOptions()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> TimestampConversions.toLocalDateTime(ts, converter), "If Converter#getOptions() returns null, a NullPointerException is expected.");
    }

    // -------------------------------------------------------------------------
    @Test
    void toLocalDateTime_OptionsReturnNullZoneId_ThrowsNullPointerException() {
        // GIVEN
        Timestamp ts = Timestamp.valueOf("2023-05-15 10:30:45");
        // zone id is missing
        when(options.getZoneId()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> TimestampConversions.toLocalDateTime(ts, converter), "A null ZoneId inside Options should cause a NullPointerException.");
    }
}
