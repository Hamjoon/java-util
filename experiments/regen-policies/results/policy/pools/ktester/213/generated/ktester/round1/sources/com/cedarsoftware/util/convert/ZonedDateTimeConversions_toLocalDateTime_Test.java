package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ZonedDateTimeConversions_toLocalDateTime_Test {

    private Converter converter;

    //     @BeforeEach
    void setupBeforeEach() {
        // By default we use a converter whose target zone is UTC so that the
        // simple tests have a predictable expectation.
        converter = createMockConverter(ZoneId.of("UTC"));
    }

    /**
     * Creates a mock {@link Converter} whose {@link Converter#getOptions()}
     * returns a mock {@link ConverterOptions} that supplies the given {@link ZoneId}.
     *
     * @param zone the zone to be returned by {@code getOptions().getZoneId()}
     * @return a mocked {@code Converter}
     */
    private static Converter createMockConverter(ZoneId zone) {
        Converter mockConverter = mock(Converter.class);
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockOptions.getZoneId()).thenReturn(zone);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        return mockConverter;
    }

    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(// Identical zones – no shift
        Arguments.of("Identical zones (Europe/Paris → Europe/Paris)", ZonedDateTime.parse("2023-03-25T10:15:30+02:00[Europe/Paris]"), ZoneId.of("Europe/Paris"), LocalDateTime.of(2023, 3, 25, 10, 15, 30)), // Paris → UTC (2‑hour shift backwards)
        Arguments.of("Paris to UTC (2‑hour shift backwards)", ZonedDateTime.parse("2023-03-25T10:15:30+02:00[Europe/Paris]"), ZoneId.of("UTC"), LocalDateTime.of(2023, 3, 25, 8, 15, 30)), // New York → Tokyo (cross‑date forward)
        Arguments.of("New York to Tokyo (cross‑date forward)", ZonedDateTime.parse("2022-12-31T23:30:00-05:00[America/New_York]"), ZoneId.of("Asia/Tokyo"), LocalDateTime.of(2023, 1, 1, 13, 30, 0)));
    }

    private static Stream<Arguments> errorHandlingProvider() {
        Converter utcConverter = createMockConverter(ZoneId.of("UTC"));
        // Converter whose getOptions() returns null
        Converter converterWithNullOptions = mock(Converter.class);
        when(converterWithNullOptions.getOptions()).thenReturn(null);
        // Converter whose options contain a null zoneId
        Converter converterWithNullZone = createMockConverter(null);
        return Stream.of(Arguments.of("Null source object", null, utcConverter, NullPointerException.class), Arguments.of("Null converter argument", ZonedDateTime.now(), null, NullPointerException.class), Arguments.of("Wrong source type (String)", "2023-03-25T10:15:30", utcConverter, ClassCastException.class), Arguments.of("Converter with null zoneId", ZonedDateTime.now(), converterWithNullZone, NullPointerException.class), Arguments.of("Converter whose options are null", ZonedDateTime.now(), converterWithNullOptions, NullPointerException.class));
    }

    private static Stream<Arguments> dstTransitionProvider() {
        return Stream.of(// Before spring forward in Paris, London still UTC
        Arguments.of("Paris 01:30 (+01) → London (UTC) before DST change", ZonedDateTime.parse("2021-03-28T01:30:00+01:00[Europe/Paris]"), ZoneId.of("Europe/London"), LocalDateTime.of(2021, 3, 27, 23, 30, 0)), // During fall back in Paris, London already back to UTC
        Arguments.of("Paris 02:30 (+02) → London (UTC) after DST fall‑back", ZonedDateTime.parse("2021-10-31T02:30:00+02:00[Europe/Paris]"), ZoneId.of("Europe/London"), LocalDateTime.of(2021, 10, 31, 1, 30, 0)));
    }

    private static Stream<Arguments> extremeOffsetProvider() {
        return Stream.of(// +14 → -12 (26‑hour shift backwards)
        Arguments.of("Etc/GMT-14 → Etc/GMT+12 (cross International Date Line)", ZonedDateTime.of(2023, 1, 1, 12, 0, 0, 0, ZoneId.of("Etc/GMT-14")), ZoneId.of("Etc/GMT+12"), LocalDateTime.of(2022, 12, 31, 10, 0, 0)), // Kiritimati (+14) → Honolulu (-10) – 24‑hour forward shift
        Arguments.of("Pacific/Kiritimati → Pacific/Honolulu (24‑hour shift)", ZonedDateTime.of(2023, 6, 15, 23, 45, 0, 0, ZoneId.of("Pacific/Kiritimati")), ZoneId.of("Pacific/Honolulu"), LocalDateTime.of(2023, 6, 15, 2, 45, 0)));
    }

    private static Stream<Arguments> identicalOffsetProvider() {
        return Stream.of(// UTC and Etc/GMT are the same offset
        Arguments.of("UTC → Etc/GMT (same offset)", ZonedDateTime.parse("2023-07-01T12:00:00+00:00[UTC]"), ZoneId.of("Etc/GMT"), LocalDateTime.of(2023, 7, 1, 12, 0, 0)), // Paris (standard) and Algiers share +01 at this date
        Arguments.of("Europe/Paris → Africa/Algiers (same offset on 2023‑12‑01)", ZonedDateTime.parse("2023-12-01T08:30:00+01:00[Europe/Paris]"), ZoneId.of("Africa/Algiers"), LocalDateTime.of(2023, 12, 1, 8, 30, 0)));
    }

    @Test
    void convertsZonedDateTimeWithDifferentZone() {
        // GIVEN: a ZonedDateTime in Europe/Paris (+01:00 standard time)
        ZonedDateTime source = ZonedDateTime.of(2023, 1, 1, 10, 30, 0, 0, ZoneId.of("Europe/Paris"));
        // WHEN: converting using the method under test (converter defaults to UTC)
        LocalDateTime result = ZonedDateTimeConversions.toLocalDateTime(source, converter);
        // THEN: the result should be the same instant expressed in UTC
        LocalDateTime expected = source.withZoneSameInstant(ZoneId.of("UTC")).toLocalDateTime();
        assertEquals(expected, result, "The LocalDateTime should be adjusted to the Converter's UTC zone");
    }

    @Test
    void convertsZonedDateTimeWhenZonesAreIdentical() {
        // GIVEN: a ZonedDateTime already in UTC
        ZonedDateTime source = ZonedDateTime.of(2023, 5, 15, 14, 45, 0, 0, ZoneId.of("UTC"));
        // WHEN: converting (converter also uses UTC)
        LocalDateTime result = ZonedDateTimeConversions.toLocalDateTime(source, converter);
        // THEN: the LocalDateTime should be unchanged
        LocalDateTime expected = source.toLocalDateTime();
        assertEquals(expected, result, "When the source zone matches the Converter's zone, the LocalDateTime should be unchanged");
    }

    @Test
    void throwsClassCastExceptionWhenInputIsNotZonedDateTime() {
        // GIVEN: an object that is not a ZonedDateTime
        Object notZdt = "2023-01-01T00:00Z";
        // WHEN / THEN: a ClassCastException is expected because the method casts directly
        assertThrows(ClassCastException.class, () -> ZonedDateTimeConversions.toLocalDateTime(notZdt, converter));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("successfulConversionProvider")
    void successfulConversions(String description, ZonedDateTime source, ZoneId targetZone, LocalDateTime expected) {
        Converter conv = createMockConverter(targetZone);
        LocalDateTime result = ZonedDateTimeConversions.toLocalDateTime(source, conv);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("errorHandlingProvider")
    void errorHandling(String description, Object from, Converter conv, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> ZonedDateTimeConversions.toLocalDateTime(from, conv), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("dstTransitionProvider")
    void dstTransitions(String description, ZonedDateTime source, ZoneId targetZone, LocalDateTime expected) {
        Converter conv = createMockConverter(targetZone);
        LocalDateTime result = ZonedDateTimeConversions.toLocalDateTime(source, conv);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("extremeOffsetProvider")
    void extremeZoneOffsets(String description, ZonedDateTime source, ZoneId targetZone, LocalDateTime expected) {
        Converter conv = createMockConverter(targetZone);
        LocalDateTime result = ZonedDateTimeConversions.toLocalDateTime(source, conv);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("identicalOffsetProvider")
    void identicalOffsetZones(String description, ZonedDateTime source, ZoneId targetZone, LocalDateTime expected) {
        Converter conv = createMockConverter(targetZone);
        LocalDateTime result = ZonedDateTimeConversions.toLocalDateTime(source, conv);
        assertEquals(expected, result, description);
    }
}
