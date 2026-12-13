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

@ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toZonedDateTime_Test {

    @Mock
    private Converter mockConverter;

    @Mock
    private ConverterOptions mockOptions;

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock hierarchy: Converter -> ConverterOptions -> ZoneId
        when(mockConverter.getOptions()).thenReturn(mockOptions);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid interaction leakage.
        reset(mockConverter, mockOptions);
    }

    private static Stream<Arguments> positiveConversionProvider() {
        return Stream.of(Arguments.of("UTC conversion", LocalDateTime.of(2023, 5, 10, 15, 30, 45), ZoneId.of("UTC"), ZonedDateTime.of(LocalDateTime.of(2023, 5, 10, 15, 30, 45), ZoneId.of("UTC"))), Arguments.of("America/New_York winter (standard offset -05:00)", LocalDateTime.of(2023, 1, 1, 12, 0, 0), ZoneId.of("America/New_York"), ZonedDateTime.of(LocalDateTime.of(2023, 1, 1, 12, 0, 0), ZoneId.of("America/New_York"))), Arguments.of("America/New_York summer (DST offset -04:00)", LocalDateTime.of(2023, 7, 1, 12, 0, 0), ZoneId.of("America/New_York"), ZonedDateTime.of(LocalDateTime.of(2023, 7, 1, 12, 0, 0), ZoneId.of("America/New_York"))), Arguments.of("Fixed offset ZoneOffset +02:30 with nanoseconds", LocalDateTime.of(2023, 5, 10, 15, 30, 45, 123_456_789), ZoneOffset.ofHoursMinutes(2, 30), ZonedDateTime.of(LocalDateTime.of(2023, 5, 10, 15, 30, 45, 123_456_789), ZoneOffset.ofHoursMinutes(2, 30))), Arguments.of("Custom GMT+05:45 fixed offset", LocalDateTime.of(2023, 3, 15, 8, 0, 0), ZoneId.of("GMT+05:45"), ZonedDateTime.of(LocalDateTime.of(2023, 3, 15, 8, 0, 0), ZoneId.of("GMT+05:45"))), Arguments.of("Edge case: LocalDateTime.MIN with UTC", LocalDateTime.MIN, ZoneId.of("UTC"), ZonedDateTime.of(LocalDateTime.MIN, ZoneId.of("UTC"))), Arguments.of("Edge case: LocalDateTime.MAX with UTC", LocalDateTime.MAX, ZoneId.of("UTC"), ZonedDateTime.of(LocalDateTime.MAX, ZoneId.of("UTC"))));
    }

    @Test
    void toZonedDateTime_convertsLocalDateTimeUsingConverterZone() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2023, Month.MAY, 10, 12, 30, 45);
        ZoneId expectedZone = ZoneId.of("America/New_York");
        when(mockOptions.getZoneId()).thenReturn(expectedZone);
        // WHEN
        ZonedDateTime result = LocalDateTimeConversions.toZonedDateTime(ldt, mockConverter);
        // THEN
        assertNotNull(result, "Resulting ZonedDateTime should not be null");
        assertEquals(expectedZone, result.getZone(), "ZoneId should match the one provided by ConverterOptions");
        assertEquals(ldt, result.toLocalDateTime(), "The LocalDateTime part of the result must be identical to the source LocalDateTime");
    }

    /**
     * Parameterised positive test covering a variety of zones, including
     * UTC, America/New_York (winter & summer), a fixed offset and a custom GMT offset.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("positiveConversionProvider")
    void toZonedDateTime_positiveScenarios(String description, LocalDateTime input, ZoneId zoneId, ZonedDateTime expected) {
        // GIVEN
        when(mockOptions.getZoneId()).thenReturn(zoneId);
        // WHEN
        ZonedDateTime result = LocalDateTimeConversions.toZonedDateTime(input, mockConverter);
        // THEN
        assertEquals(expected, result, description);
    }

    @Test
    void toZonedDateTime_nullFromThrowsNPE() {
        // GIVEN
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toZonedDateTime(null, mockConverter), "Passing a null `from` should result in NullPointerException");
    }

    @Test
    void toZonedDateTime_wrongTypeThrowsClassCastException() {
        // GIVEN
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        String wrongObject = "2023-01-01T00:00";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> LocalDateTimeConversions.toZonedDateTime(wrongObject, mockConverter), "Providing a non‑LocalDateTime object should trigger ClassCastException");
    }

    @Test
    void toZonedDateTime_nullConverterThrowsNPE() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 10, 15, 30, 45);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toZonedDateTime(ldt, null), "Passing a null Converter should cause NullPointerException");
    }

    @Test
    void toZonedDateTime_nullZoneIdThrowsNPE() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2021, 1, 1, 0, 0);
        // zoneId is null
        when(mockOptions.getZoneId()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toZonedDateTime(ldt, mockConverter), "When ConverterOptions#getZoneId() returns null, ZonedDateTime.of should throw NPE");
    }

    @Test
    void toZonedDateTime_nullOptionsThrowsNPE() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2023, 3, 12, 2, 30);
        // options is null
        when(mockConverter.getOptions()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toZonedDateTime(ldt, mockConverter), "When Converter#getOptions() returns null, a NullPointerException is expected");
    }

    @Test
    void toZonedDateTime_dstGapThrowsDateTimeException() {
        // GIVEN
        // 2023‑03‑12 02:30 does not exist in America/New_York (spring forward gap)
        LocalDateTime ldt = LocalDateTime.of(2023, 3, 12, 2, 30);
        ZoneId nyZone = ZoneId.of("America/New_York");
        when(mockOptions.getZoneId()).thenReturn(nyZone);
        // WHEN / THEN
        assertThrows(DateTimeException.class, () -> LocalDateTimeConversions.toZonedDateTime(ldt, mockConverter), "LocalDateTime falling into the DST spring gap should cause DateTimeException");
    }
}