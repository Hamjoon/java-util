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
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TimestampConversions_toOffsetDateTime_Test {

    @Mock
    private Converter // mock of the Converter used by the method
    converter;

    @Mock
    private ConverterOptions // mock of the ConverterOptions returned by the Converter
    options;

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock hierarchy: converter.getOptions() → options.
        // Use lenient stubbing so that tests which do not need this interaction
        // (e.g., those that expect an early exception) do not trigger
        // UnnecessaryStubbingException under Mockito's strict stubs policy.
        lenient().when(converter.getOptions()).thenReturn(options);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions to keep each test isolated.
        clearInvocations(converter, options);
    }

    /**
     * Supplies the arguments for {@link #testToOffsetDateTime_ValidConversions}.
     */
    private static Stream<Arguments> validConversionProvider() {
        return // UTC zone with nanoseconds
        Stream.// UTC zone with nanoseconds
        of(Arguments.of(Timestamp.valueOf("2023-01-01 12:34:56.789"), ZoneId.of("UTC"), OffsetDateTime.parse("2023-01-01T12:34:56.789Z")), // America/New_York during DST (UTC‑04)
        Arguments.of(Timestamp.from(Instant.parse("2023-07-01T16:00:00Z")), ZoneId.of("America/New_York"), OffsetDateTime.parse("2023-07-01T12:00:00-04:00")), // Asia/Kolkata (+05:30)
        Arguments.of(Timestamp.from(Instant.parse("2023-03-15T06:30:00Z")), ZoneId.of("Asia/Kolkata"), OffsetDateTime.parse("2023-03-15T12:00:00+05:30")), // Epoch (1970‑01‑01T00:00:00Z)
        Arguments.of(Timestamp.from(Instant.EPOCH), ZoneId.of("UTC"), OffsetDateTime.parse("1970-01-01T00:00:00Z")), // Pre‑epoch (one day before epoch)
        Arguments.of(Timestamp.from(Instant.ofEpochSecond(-86_400)), ZoneId.of("UTC"), OffsetDateTime.parse("1969-12-31T00:00:00Z")));
    }

    @Test
    @DisplayName("toOffsetDateTime converts a UTC Timestamp to the same instant with UTC offset")
    void testToOffsetDateTime_UtcZone() {
        // GIVEN
        ZoneId utc = ZoneId.of("UTC");
        when(options.getZoneId()).thenReturn(utc);
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        Timestamp ts = Timestamp.from(instant);
        // WHEN
        OffsetDateTime result = TimestampConversions.toOffsetDateTime(ts, converter);
        // THEN
        OffsetDateTime expected = OffsetDateTime.ofInstant(instant, utc);
        assertEquals(expected, result, "The OffsetDateTime should match the UTC instant and offset");
    }

    @Test
    @DisplayName("toOffsetDateTime converts a Timestamp to the same instant with a non‑UTC zone")
    void testToOffsetDateTime_NonUtcZone() {
        // GIVEN
        ZoneId newYork = ZoneId.of("America/New_York");
        when(options.getZoneId()).thenReturn(newYork);
        // Choose a moment that is definitely in standard time (no DST)
        Instant instant = Instant.parse("2023-01-01T12:00:00Z");
        Timestamp ts = Timestamp.from(instant);
        // WHEN
        OffsetDateTime result = TimestampConversions.toOffsetDateTime(ts, converter);
        // THEN
        OffsetDateTime expected = OffsetDateTime.ofInstant(instant, newYork);
        assertEquals(expected, result, "The OffsetDateTime should reflect the New York offset");
        assertEquals(ZoneOffset.ofHours(-5), result.getOffset(), "Offset should be -05:00 for America/New_York on 2023‑01‑01");
    }

    @Test
    @DisplayName("toOffsetDateTime throws ClassCastException when the source object is not a Timestamp")
    void testToOffsetDateTime_WrongSourceType() {
        // GIVEN
        // No need to stub options.getZoneId() because the method will fail before
        // accessing the ConverterOptions.
        Object notATimestamp = new java.util.Date();
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> TimestampConversions.toOffsetDateTime(notATimestamp, converter), "A non‑Timestamp source should cause a ClassCastException");
    }

    @Test
    @DisplayName("toOffsetDateTime throws NullPointerException when the source Timestamp is null")
    void testToOffsetDateTime_NullTimestamp() {
        // GIVEN
        // No need to stub options.getZoneId() because the method will fail before
        // accessing the ConverterOptions.
        Timestamp nullTs = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> TimestampConversions.toOffsetDateTime(nullTs, converter), "A null Timestamp should cause a NullPointerException");
    }

    /* -------------------------------------------------------------
     *  Parameterized tests for the valid conversion scenarios
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => zone={1}, expected={2}")
    @MethodSource("validConversionProvider")
    @DisplayName("Valid conversion of Timestamp to OffsetDateTime for various zones")
    void testToOffsetDateTime_ValidConversions(Timestamp from, ZoneId zone, OffsetDateTime expected) {
        // GIVEN
        when(options.getZoneId()).thenReturn(zone);
        // WHEN
        OffsetDateTime result = TimestampConversions.toOffsetDateTime(from, converter);
        // THEN
        assertEquals(expected, result, () -> "OffsetDateTime should match expected value for zone " + zone);
    }

    @Test
    @DisplayName("toOffsetDateTime throws NullPointerException when Converter returns null ZoneId")
    void testToOffsetDateTime_NullZoneId() {
        // GIVEN
        when(options.getZoneId()).thenReturn(null);
        Timestamp ts = Timestamp.from(Instant.EPOCH);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> TimestampConversions.toOffsetDateTime(ts, converter), "A null ZoneId should cause a NullPointerException inside ZonedDateTime.ofInstant");
    }

    @Test
    @DisplayName("toOffsetDateTime throws NullPointerException when Converter argument itself is null")
    void testToOffsetDateTime_NullConverter() {
        // GIVEN
        Timestamp ts = Timestamp.from(Instant.EPOCH);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> TimestampConversions.toOffsetDateTime(ts, null), "Passing a null Converter should cause a NullPointerException");
    }

    @Test
    @DisplayName("toOffsetDateTime throws NullPointerException when Converter.getOptions() returns null")
    void testToOffsetDateTime_NullOptions() {
        // GIVEN
        Converter converterWithNullOptions = mock(Converter.class);
        when(converterWithNullOptions.getOptions()).thenReturn(null);
        Timestamp ts = Timestamp.from(Instant.EPOCH);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> TimestampConversions.toOffsetDateTime(ts, converterWithNullOptions), "A null Options object should cause a NullPointerException");
    }
}
