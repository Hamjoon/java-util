package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class OffsetDateTimeConversions_toZonedDateTime_Test {

    @Mock
    private Converter // the Converter used by the method
    converter;

    @Mock
    private ConverterOptions // the options returned by converter.getOptions()
    options;

    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (required when not using @InjectMocks)
        mocks = MockitoAnnotations.openMocks(this);
        // Default behaviour: any call to converter.getOptions() returns the mocked options
        when(converter.getOptions()).thenReturn(options);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Close the Mockito session to release mocks
        mocks.close();
    }

    static Stream<Arguments> validConversionProvider() {
        return Stream.of(Arguments.of("Converts a non‑null OffsetDateTime to a ZonedDateTime using UTC as the target zone.", OffsetDateTime.of(2023, 1, 1, 12, 34, 56, 0, ZoneOffset.ofHours(2)), ZoneId.of("UTC"), ZonedDateTime.ofInstant(Instant.parse("2023-01-01T10:34:56Z"), ZoneId.of("UTC"))), Arguments.of("Ensures the method respects a non‑UTC ZoneId (America/New_York).", OffsetDateTime.of(2022, 12, 31, 23, 0, 0, 0, ZoneOffset.ofHours(-5)), ZoneId.of("America/New_York"), ZonedDateTime.ofInstant(Instant.parse("2023-01-01T04:00:00Z"), ZoneId.of("America/New_York"))));
    }

    @Test
    void testToZonedDateTime_ConvertsCorrectly() {
        // GIVEN
        OffsetDateTime offsetDateTime = OffsetDateTime.parse("2023-01-02T10:15:30+02:00");
        ZoneId targetZone = ZoneId.of("America/New_York");
        when(options.getZoneId()).thenReturn(targetZone);
        // WHEN
        ZonedDateTime result = OffsetDateTimeConversions.toZonedDateTime(offsetDateTime, converter);
        // THEN
        ZonedDateTime expected = offsetDateTime.toInstant().atZone(targetZone);
        assertEquals(expected, result, "The ZonedDateTime should be created from the OffsetDateTime instant using the Converter's ZoneId");
    }

    @Test
    void testToZonedDateTime_WithSystemDefaultZone() {
        // GIVEN
        OffsetDateTime offsetDateTime = OffsetDateTime.parse("2021-06-15T08:30:00+05:00");
        ZoneId systemZone = ZoneId.systemDefault();
        when(options.getZoneId()).thenReturn(systemZone);
        // WHEN
        ZonedDateTime result = OffsetDateTimeConversions.toZonedDateTime(offsetDateTime, converter);
        // THEN
        ZonedDateTime expected = offsetDateTime.toInstant().atZone(systemZone);
        assertEquals(expected, result);
    }

    @Test
    void testToZonedDateTime_InvalidSourceThrowsClassCastException() {
        // GIVEN
        String notAnOffsetDateTime = "just a string";
        ZoneId anyZone = ZoneId.of("UTC");
        when(options.getZoneId()).thenReturn(anyZone);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> OffsetDateTimeConversions.toZonedDateTime(notAnOffsetDateTime, converter), "Passing a non‑OffsetDateTime object should result in a ClassCastException");
    }

    @Test
    void testToZonedDateTime_NullSourceThrowsNullPointerException() {
        // GIVEN
        ZoneId anyZone = ZoneId.of("UTC");
        when(options.getZoneId()).thenReturn(anyZone);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toZonedDateTime(null, converter), "Passing null as the source should result in a NullPointerException");
    }

    /**
     * Valid conversions with different target zones.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("validConversionProvider")
    void testToZonedDateTime_ValidConversions(String description, OffsetDateTime source, ZoneId targetZone, ZonedDateTime expected) {
        // GIVEN
        when(options.getZoneId()).thenReturn(targetZone);
        // WHEN
        ZonedDateTime result = OffsetDateTimeConversions.toZonedDateTime(source, converter);
        // THEN
        assertEquals(expected, result, description);
    }

    @Test
    void testToZonedDateTime_MaxPositiveOffset() {
        // GIVEN
        OffsetDateTime source = OffsetDateTime.of(2024, 2, 29, 23, 59, 59, 0, // UTC+14
        ZoneOffset.ofHoursMinutes(14, 0));
        ZoneId targetZone = ZoneId.of("Pacific/Kiritimati");
        when(options.getZoneId()).thenReturn(targetZone);
        // WHEN
        ZonedDateTime result = OffsetDateTimeConversions.toZonedDateTime(source, converter);
        // THEN
        ZonedDateTime expected = ZonedDateTime.ofInstant(Instant.parse("2024-02-29T09:59:59Z"), targetZone);
        assertEquals(expected, result);
    }

    @Test
    void testToZonedDateTime_MaxNegativeOffset() {
        // GIVEN
        OffsetDateTime source = OffsetDateTime.of(2024, 1, 1, 0, 0, 0, 0, ZoneOffset.ofHours(-12));
        ZoneId targetZone = ZoneId.of("Etc/GMT+12");
        when(options.getZoneId()).thenReturn(targetZone);
        // WHEN
        ZonedDateTime result = OffsetDateTimeConversions.toZonedDateTime(source, converter);
        // THEN
        ZonedDateTime expected = ZonedDateTime.ofInstant(Instant.parse("2024-01-01T12:00:00Z"), targetZone);
        assertEquals(expected, result);
    }

    @Test
    void testToZonedDateTime_EpochInstant() {
        // GIVEN
        OffsetDateTime source = OffsetDateTime.ofInstant(Instant.EPOCH, ZoneOffset.UTC);
        ZoneId targetZone = ZoneId.of("Europe/Paris");
        when(options.getZoneId()).thenReturn(targetZone);
        // WHEN
        ZonedDateTime result = OffsetDateTimeConversions.toZonedDateTime(source, converter);
        // THEN
        ZonedDateTime expected = ZonedDateTime.ofInstant(Instant.EPOCH, targetZone);
        assertEquals(expected, result);
    }

    @Test
    void testToZonedDateTime_DstSpringForward() {
        // GIVEN
        // 2021-03-14 02:30-05:00 (US DST spring forward)
        OffsetDateTime source = OffsetDateTime.of(2021, 3, 14, 2, 30, 0, 0, ZoneOffset.ofHours(-5));
        ZoneId targetZone = ZoneId.of("America/New_York");
        when(options.getZoneId()).thenReturn(targetZone);
        // WHEN
        ZonedDateTime result = OffsetDateTimeConversions.toZonedDateTime(source, converter);
        // THEN
        ZonedDateTime expected = ZonedDateTime.ofInstant(Instant.parse("2021-03-14T07:30:00Z"), targetZone);
        assertEquals(expected, result);
    }

    @Test
    void testToZonedDateTime_NullConverterThrowsNPE() {
        // GIVEN
        OffsetDateTime source = OffsetDateTime.of(2023, 1, 1, 12, 0, 0, 0, ZoneOffset.ofHours(2));
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toZonedDateTime(source, null), "Calling with a null Converter should throw NullPointerException");
    }

    @Test
    void testToZonedDateTime_ConverterReturnsNullZoneId() {
        // GIVEN
        OffsetDateTime source = OffsetDateTime.of(2023, 5, 15, 9, 30, 0, 0, ZoneOffset.ofHours(-3));
        // simulate null ZoneId
        when(options.getZoneId()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toZonedDateTime(source, converter), "A null ZoneId from ConverterOptions should cause NullPointerException");
    }

    @Test
    void testToZonedDateTime_ConverterReturnsNullOptions() {
        // GIVEN
        OffsetDateTime source = OffsetDateTime.of(2023, 3, 15, 10, 0, 0, 0, ZoneOffset.UTC);
        // Override default behaviour for this test
        when(converter.getOptions()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toZonedDateTime(source, converter), "Null options from Converter should cause NullPointerException");
    }

    @Test
    void testToZonedDateTime_ConverterThrowsOnGetOptions() {
        // GIVEN
        OffsetDateTime source = OffsetDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneOffset.ofHours(-5));
        when(converter.getOptions()).thenThrow(new IllegalStateException("options unavailable"));
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> OffsetDateTimeConversions.toZonedDateTime(source, converter));
        assertEquals("options unavailable", ex.getMessage());
    }
}
