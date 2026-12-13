package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toLocalDateTime_Test {

    @Mock
    private Converter // mock of the Converter passed to the method
    converter;

    @Mock
    private ConverterOptions // mock of the ConverterOptions returned by converter.getOptions()
    options;

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock hierarchy: converter -> options
        when(converter.getOptions()).thenReturn(options);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference
        reset(converter, options);
    }

    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(// Convert a ZonedDateTime in Europe/Paris (+01:00) to UTC.
        // Expected shift back by 1 hour.
        Arguments.of(ZonedDateTime.of(LocalDateTime.of(2023, 1, 1, 10, 15, 30), ZoneId.of("Europe/Paris")), ZoneId.of("UTC"), LocalDateTime.of(2023, 1, 1, 9, 15, 30), "Europe/Paris → UTC"), // Identical source and target zones (America/New_York)
        Arguments.of(ZonedDateTime.of(LocalDateTime.of(2022, 12, 31, 23, 45, 0), ZoneId.of("America/New_York")), ZoneId.of("America/New_York"), LocalDateTime.of(2022, 12, 31, 23, 45, 0), "Same zone (America/New_York) – no change"), // Los Angeles (UTC‑07) → Tokyo (UTC+09) – forward shift of 16 hours
        Arguments.of(ZonedDateTime.of(LocalDateTime.of(2021, 6, 15, 12, 0, 0), ZoneId.of("America/Los_Angeles")), ZoneId.of("Asia/Tokyo"), LocalDateTime.of(2021, 6, 16, 4, 0, 0), "America/Los_Angeles → Asia/Tokyo (+16h)"));
    }

    @Test
    void toLocalDateTime_convertsAndAdjustsZoneCorrectly() {
        // GIVEN
        ZonedDateTime sourceZdt = ZonedDateTime.of(LocalDateTime.of(2023, Month.MARCH, 15, 12, 30, 45), // original zone: UTC
        ZoneId.of("UTC"));
        // target zone for conversion
        ZoneId targetZone = ZoneId.of("America/New_York");
        when(options.getZoneId()).thenReturn(targetZone);
        // WHEN
        LocalDateTime result = ZonedDateTimeConversions.toLocalDateTime(sourceZdt, converter);
        // THEN
        // The expected LocalDateTime is the same instant expressed in the target zone
        ZonedDateTime expectedZdt = sourceZdt.withZoneSameInstant(targetZone);
        LocalDateTime expectedLdt = expectedZdt.toLocalDateTime();
        assertEquals(expectedLdt, result, "The LocalDateTime should reflect the source instant adjusted to the converter's zone");
    }

    @Test
    void toLocalDateTime_returnsSameLocalDateTimeWhenZonesMatch() {
        // GIVEN
        ZoneId zone = ZoneId.of("Europe/Paris");
        ZonedDateTime sourceZdt = ZonedDateTime.of(LocalDateTime.of(2022, Month.DECEMBER, 1, 9, 15, 0), zone);
        // same zone as source
        when(options.getZoneId()).thenReturn(zone);
        // WHEN
        LocalDateTime result = ZonedDateTimeConversions.toLocalDateTime(sourceZdt, converter);
        // THEN
        assertEquals(sourceZdt.toLocalDateTime(), result, "When the converter's zone matches the source zone, the LocalDateTime should be unchanged");
    }

    /* -------------------------------------------------------------
     *  Successful conversion test cases (parameterized)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("successfulConversionProvider")
    void toLocalDateTime_successfulConversions(ZonedDateTime source, ZoneId targetZone, LocalDateTime expected, String description) {
        // GIVEN
        when(options.getZoneId()).thenReturn(targetZone);
        // WHEN
        LocalDateTime result = ZonedDateTimeConversions.toLocalDateTime(source, converter);
        // THEN
        assertEquals(expected, result, description);
    }

    /* -------------------------------------------------------------
     *  Null handling test cases
     * ------------------------------------------------------------- */
    @Test
    void toLocalDateTime_nullFrom_throwsNullPointerException() {
        // GIVEN
        when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toLocalDateTime(null, converter), "Method should throw NPE when 'from' argument is null");
    }

    @Test
    void toLocalDateTime_nullConverter_throwsNullPointerException() {
        // GIVEN
        ZonedDateTime source = ZonedDateTime.of(LocalDateTime.of(2023, 1, 1, 12, 0, 0), ZoneId.of("UTC"));
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toLocalDateTime(source, null), "Method should throw NPE when 'converter' argument is null");
    }

    @Test
    void toLocalDateTime_converterOptionsWithNullZoneId_throwsNullPointerException() {
        // GIVEN
        ZonedDateTime source = ZonedDateTime.of(LocalDateTime.of(2023, 1, 1, 12, 0, 0), ZoneId.of("UTC"));
        // simulate null ZoneId in options
        when(options.getZoneId()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toLocalDateTime(source, converter), "Method should throw NPE when converter's options contain a null ZoneId");
    }

    @Test
    void toLocalDateTime_converterReturnsNullOptions_throwsNullPointerException() {
        // GIVEN
        ZonedDateTime source = ZonedDateTime.of(LocalDateTime.of(2023, 1, 1, 12, 0, 0), ZoneId.of("UTC"));
        // simulate getOptions() returning null
        when(converter.getOptions()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toLocalDateTime(source, converter), "Method should throw NPE when converter.getOptions() returns null");
    }

    /* -------------------------------------------------------------
     *  Invalid argument type test case
     * ------------------------------------------------------------- */
    @Test
    void toLocalDateTime_invalidFromType_throwsClassCastException() {
        // GIVEN
        LocalDateTime invalidFrom = LocalDateTime.of(2023, 1, 1, 12, 0, 0);
        when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> ZonedDateTimeConversions.toLocalDateTime(invalidFrom, converter), "Method should throw ClassCastException when 'from' is not a ZonedDateTime");
    }
}
