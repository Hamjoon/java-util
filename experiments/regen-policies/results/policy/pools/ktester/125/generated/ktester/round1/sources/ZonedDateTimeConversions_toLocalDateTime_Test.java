package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toLocalDateTime_Test {

    private static Converter converter;

    private static ConverterOptions options;

    /* --------------------------------------------------------------------- */
    private static Converter defaultConverter;

    private static ConverterOptions defaultOptions;

    @BeforeAll
    static void setupBeforeAll() {
        // defaultConverter targets America/New_York
        defaultConverter = mock(Converter.class);
        ConverterOptions defaultOpts = mock(ConverterOptions.class);
        when(defaultOpts.getZoneId()).thenReturn(ZoneId.of("America/New_York"));
        when(defaultConverter.getOptions()).thenReturn(defaultOpts);
    }

    @AfterAll
    static void teardownAfterAll() {
        defaultConverter = null;
    }

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// 1. Same zone – Europe/Paris → Europe/Paris
        Arguments.of("Source already in target zone (Europe/Paris)", ZonedDateTime.parse("2023-03-15T12:30:45+02:00[Europe/Paris]"), ZoneId.of("Europe/Paris"), LocalDateTime.of(2023, 3, 15, 12, 30, 45)), // 2. Paris → New York (different offset)
        Arguments.of("Paris (+02) to New York (-04) on 2023‑03‑15", ZonedDateTime.parse("2023-03-15T12:30:45+02:00[Europe/Paris]"), ZoneId.of("America/New_York"), LocalDateTime.of(2023, 3, 15, 6, 30, 45)), // 3. UTC midnight → Tokyo (+09) crossing date line
        Arguments.of("UTC 2022‑12‑31T23:00 → Tokyo (+09) results in next day", ZonedDateTime.of(LocalDateTime.of(2022, 12, 31, 23, 0), ZoneId.of("UTC")), ZoneId.of("Asia/Tokyo"), LocalDateTime.of(2023, 1, 1, 8, 0)), // 4. DST spring‑forward New York → London
        Arguments.of("Spring‑forward NY 2023‑03‑12T01:30 → London (UTC)", ZonedDateTime.of(LocalDateTime.of(2023, 3, 12, 1, 30), ZoneId.of("America/New_York")), ZoneId.of("Europe/London"), LocalDateTime.of(2023, 3, 12, 6, 30)), // 5. DST fall‑back New York → UTC
        Arguments.of("Fall‑back NY 2023‑11‑05T01:30 (first occurrence) → UTC", ZonedDateTime.of(LocalDateTime.of(2023, 11, 5, 1, 30), ZoneId.of("America/New_York")), ZoneId.of("UTC"), LocalDateTime.of(2023, 11, 5, 5, 30)), // 6. Extreme offset Kiritimati (+14) → UTC
        Arguments.of("Kiritimati (+14) midnight → UTC previous day 10:00", ZonedDateTime.of(LocalDateTime.of(2023, 1, 1, 0, 0), ZoneId.of("Pacific/Kiritimati")), ZoneId.of("UTC"), LocalDateTime.of(2022, 12, 31, 10, 0)), // 7. Extreme offset Etc/GMT+12 (UTC‑12) → UTC
        Arguments.of("Etc/GMT+12 (UTC‑12) midnight → UTC same day 12:00", ZonedDateTime.of(LocalDateTime.of(2023, 1, 1, 0, 0), ZoneId.of("Etc/GMT+12")), ZoneId.of("UTC"), LocalDateTime.of(2023, 1, 1, 12, 0)), // 8. Nanosecond precision Paris (+02) → UTC
        Arguments.of("Nanosecond precision Paris → UTC", ZonedDateTime.of(LocalDateTime.of(2023, 6, 1, 12, 34, 56, 123_456_789), ZoneId.of("Europe/Paris")), ZoneId.of("UTC"), LocalDateTime.of(2023, 6, 1, 10, 34, 56, 123_456_789)), // 9. Same instant different zones Berlin (+01) → Moscow (+03)
        Arguments.of("Berlin (+01) to Moscow (+03) same instant", ZonedDateTime.of(LocalDateTime.of(2023, 8, 1, 12, 0), ZoneId.of("Europe/Berlin")), ZoneId.of("Europe/Moscow"), LocalDateTime.of(2023, 8, 1, 14, 0)));
    }

    @Test
    void toLocalDateTime_convertsInstantToTargetZone() {
        // GIVEN: a ZonedDateTime in UTC
        ZonedDateTime source = ZonedDateTime.of(2022, 1, 1, 12, 0, 0, 0, ZoneId.of("UTC"));
        // WHEN: converting using the utility method
        LocalDateTime result = ZonedDateTimeConversions.toLocalDateTime(source, defaultConverter);
        // THEN: the instant is kept, but the zone is changed to America/New_York,
        //       resulting in a LocalDateTime of 2022‑01‑01T07:00
        LocalDateTime expected = LocalDateTime.of(2022, 1, 1, 7, 0);
        assertEquals(expected, result);
    }

    @Test
    void toLocalDateTime_sameZoneReturnsIdenticalLocalDateTime() {
        // GIVEN: a ZonedDateTime already in the converter's target zone
        ZonedDateTime source = ZonedDateTime.of(2023, 5, 15, 9, 30, 0, 0, ZoneId.of("America/New_York"));
        // WHEN: converting
        LocalDateTime result = ZonedDateTimeConversions.toLocalDateTime(source, defaultConverter);
        // THEN: the LocalDateTime should be identical to the source's local part
        LocalDateTime expected = source.toLocalDateTime();
        assertEquals(expected, result);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionProvider")
    void toLocalDateTime_validScenarios(String description, ZonedDateTime source, ZoneId targetZone, LocalDateTime expected) {
        // Build a mock Converter that targets the required zone for this case
        Converter conv = mock(Converter.class);
        ConverterOptions opts = mock(ConverterOptions.class);
        when(opts.getZoneId()).thenReturn(targetZone);
        when(conv.getOptions()).thenReturn(opts);
        LocalDateTime actual = ZonedDateTimeConversions.toLocalDateTime(source, conv);
        assertEquals(expected, actual, description);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void toLocalDateTime_nullSource_throwsNPE() {
        // GIVEN a valid converter targeting UTC
        Converter conv = mock(Converter.class);
        ConverterOptions opts = mock(ConverterOptions.class);
        when(opts.getZoneId()).thenReturn(ZoneId.of("UTC"));
        when(conv.getOptions()).thenReturn(opts);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toLocalDateTime(null, conv), "Passing a null source should throw NullPointerException");
    }

    @Test
    void toLocalDateTime_wrongSourceType_throwsClassCastException() {
        // GIVEN a Converter targeting UTC
        Converter conv = mock(Converter.class);
        ConverterOptions opts = mock(ConverterOptions.class);
        when(opts.getZoneId()).thenReturn(ZoneId.of("UTC"));
        when(conv.getOptions()).thenReturn(opts);
        Object wrongType = LocalDateTime.of(2023, 1, 1, 0, 0);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> ZonedDateTimeConversions.toLocalDateTime(wrongType, conv), "Providing a non‑ZonedDateTime should result in ClassCastException");
    }

    @Test
    void toLocalDateTime_converterWithNullZoneId_throwsNPE() {
        // GIVEN a source ZonedDateTime and a converter whose options have a null zoneId
        Converter conv = mock(Converter.class);
        ConverterOptions opts = mock(ConverterOptions.class);
        when(opts.getZoneId()).thenReturn(null);
        when(conv.getOptions()).thenReturn(opts);
        ZonedDateTime source = ZonedDateTime.parse("2023-03-15T12:30:45+02:00[Europe/Paris]");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toLocalDateTime(source, conv), "Null zoneId inside options should cause NullPointerException");
    }

    @Test
    void toLocalDateTime_nullConverter_throwsNPE() {
        // GIVEN a valid source
        ZonedDateTime source = ZonedDateTime.now();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toLocalDateTime(source, null), "Passing a null Converter should throw NullPointerException");
    }

    @Test
    void toLocalDateTime_converterWithNullOptions_throwsNPE() {
        // GIVEN a source ZonedDateTime and a mock Converter that returns null options
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.getOptions()).thenReturn(null);
        ZonedDateTime source = ZonedDateTime.parse("2023-03-15T12:30:45+02:00[Europe/Paris]");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toLocalDateTime(source, mockConverter), "Converter returning null Options should cause NullPointerException");
    }
}
