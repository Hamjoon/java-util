package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
// allow stubs that are not exercised in some tests
@MockitoSettings(strictness = Strictness.LENIENT)
class OffsetDateTimeConversions_toZonedDateTime_Test {

    /**
     * Mocked {@link Converter} used in all test cases.
     */
    @Mock
    Converter mockConverter;

    /**
     * Mocked {@link ConverterOptions} returned by the mock {@link Converter}.
     */
    @Mock
    ConverterOptions mockOptions;

    @BeforeEach
    void setupBeforeEach() {
        // By default configure the mock hierarchy: converter -> options.
        when(mockConverter.getOptions()).thenReturn(mockOptions);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        clearInvocations(mockConverter, mockOptions);
    }

    /**
     * Configures the mock converter to return the supplied {@code zoneId}.
     */
    private void configureMockConverterWithZone(ZoneId zoneId) {
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(zoneId);
    }

    /**
     * Supplies the arguments for {@link #toZonedDateTime_validConversions}.
     */
    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(Arguments.of(OffsetDateTime.of(2023, 5, 10, 14, 30, 0, 0, ZoneOffset.UTC), ZoneId.of("America/New_York"), "UTC OffsetDateTime -> America/New_York"), Arguments.of(OffsetDateTime.of(2022, 12, 31, 23, 0, 0, 0, ZoneOffset.ofHours(-5)), ZoneId.of("Europe/Paris"), "Offset -05:00 -> Europe/Paris"));
    }

    @Test
    void toZonedDateTime_usesConverterZoneId() {
        // GIVEN
        OffsetDateTime offsetDateTime = OffsetDateTime.of(// instant = 2023‑03‑15T10:30:45.123456789Z
        2023, // instant = 2023‑03‑15T10:30:45.123456789Z
        3, // instant = 2023‑03‑15T10:30:45.123456789Z
        15, // instant = 2023‑03‑15T10:30:45.123456789Z
        10, // instant = 2023‑03‑15T10:30:45.123456789Z
        30, // instant = 2023‑03‑15T10:30:45.123456789Z
        45, // instant = 2023‑03‑15T10:30:45.123456789Z
        123_456_789, ZoneOffset.UTC);
        ZoneId targetZone = ZoneId.of("America/New_York");
        when(mockOptions.getZoneId()).thenReturn(targetZone);
        // WHEN
        ZonedDateTime result = OffsetDateTimeConversions.toZonedDateTime(offsetDateTime, mockConverter);
        // THEN
        ZonedDateTime expected = offsetDateTime.toInstant().atZone(targetZone);
        assertEquals(expected, result, "The ZonedDateTime should be created from the OffsetDateTime's instant using the Converter's ZoneId");
        // Verify that the converter's options were queried exactly once.
        verify(mockConverter, times(1)).getOptions();
        verify(mockOptions, times(1)).getZoneId();
    }

    @Test
    void toZonedDateTime_throwsClassCastException_whenInputIsNotOffsetDateTime() {
        // GIVEN
        LocalDateTime notOffset = LocalDateTime.of(2023, 3, 15, 10, 30);
        // The zone is irrelevant because the method will fail before it is accessed.
        when(mockOptions.getZoneId()).thenReturn(ZoneId.systemDefault());
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> OffsetDateTimeConversions.toZonedDateTime(notOffset, mockConverter), "A ClassCastException should be thrown when the source object is not an OffsetDateTime");
    }

    @Test
    void toZonedDateTime_returnsSameInstantForDifferentZones() {
        // GIVEN
        OffsetDateTime offsetDateTime = OffsetDateTime.ofInstant(Instant.parse("2022-12-01T08:15:30.000Z"), ZoneOffset.UTC);
        ZoneId zoneA = ZoneId.of("Europe/Paris");
        ZoneId zoneB = ZoneId.of("Asia/Tokyo");
        // Test with first zone
        when(mockOptions.getZoneId()).thenReturn(zoneA);
        ZonedDateTime resultA = OffsetDateTimeConversions.toZonedDateTime(offsetDateTime, mockConverter);
        ZonedDateTime expectedA = offsetDateTime.toInstant().atZone(zoneA);
        assertEquals(expectedA, resultA, "Conversion with zoneA should match expected ZonedDateTime");
        // Test with second zone (reset mock to return a different zone)
        when(mockOptions.getZoneId()).thenReturn(zoneB);
        ZonedDateTime resultB = OffsetDateTimeConversions.toZonedDateTime(offsetDateTime, mockConverter);
        ZonedDateTime expectedB = offsetDateTime.toInstant().atZone(zoneB);
        assertEquals(expectedB, resultB, "Conversion with zoneB should match expected ZonedDateTime");
    }

    /**
     * Valid conversion scenarios with different source offsets and target zones.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("validConversionProvider")
    void toZonedDateTime_validConversions(OffsetDateTime source, ZoneId targetZone, String description) {
        // GIVEN
        configureMockConverterWithZone(targetZone);
        // WHEN
        ZonedDateTime result = OffsetDateTimeConversions.toZonedDateTime(source, mockConverter);
        // THEN
        ZonedDateTime expected = source.toInstant().atZone(targetZone);
        assertEquals(expected, result, () -> "Conversion should produce the expected ZonedDateTime for: " + description);
        verify(mockConverter, times(1)).getOptions();
        verify(mockOptions, times(1)).getZoneId();
    }

    @Test
    void toZonedDateTime_throwsNullPointerException_whenFromIsNull() {
        // GIVEN
        configureMockConverterWithZone(ZoneId.of("UTC"));
        Object nullFrom = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toZonedDateTime(nullFrom, mockConverter), "Passing a null 'from' argument should result in a NullPointerException");
    }

    @Test
    void toZonedDateTime_throwsClassCastException_whenFromIsNotOffsetDateTime() {
        // GIVEN
        configureMockConverterWithZone(ZoneId.of("UTC"));
        String notOffset = "2023-01-01T12:00:00";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> OffsetDateTimeConversions.toZonedDateTime(notOffset, mockConverter), "A ClassCastException should be thrown when the source object is not an OffsetDateTime");
    }

    @Test
    void toZonedDateTime_throwsNullPointerException_whenConverterIsNull() {
        // GIVEN
        OffsetDateTime source = OffsetDateTime.now();
        Converter nullConverter = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toZonedDateTime(source, nullConverter), "Passing a null Converter should cause a NullPointerException");
    }

    @Test
    void toZonedDateTime_throwsNullPointerException_whenConverterReturnsNullOptions() {
        // GIVEN
        OffsetDateTime source = OffsetDateTime.now();
        // simulate null Options
        when(mockConverter.getOptions()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toZonedDateTime(source, mockConverter), "If Converter#getOptions() returns null, a NullPointerException is expected");
    }

    @Test
    void toZonedDateTime_throwsNullPointerException_whenOptionsReturnNullZoneId() {
        // GIVEN
        OffsetDateTime source = OffsetDateTime.now();
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        // null ZoneId
        when(mockOptions.getZoneId()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toZonedDateTime(source, mockConverter), "A NullPointerException should be thrown when the Options' ZoneId is null");
    }
}
