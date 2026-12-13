package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
// allow stubs that are not used in every test
@MockitoSettings(strictness = Strictness.LENIENT)
class ZonedDateTimeConversions_toYear_Test {

    /**
     * Mocked {@link Converter} used for all tests.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Mocked {@link ConverterOptions} returned by the mocked {@link Converter}.
     */
    @Mock
    private ConverterOptions mockOptions;

    @BeforeEach
    void setupBeforeEach() {
        // The conversion logic uses converter.getOptions().getZoneId().
        // We configure the mocks so that the target zone is UTC by default.
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
    }

    private static Stream<Arguments> provideNormalConversionCases() {
        return Stream.of(// Standard conversion – source already near UTC, year stays 2022.
        Arguments.of("Standard conversion where the source ZonedDateTime is already in a zone close to UTC.", ZonedDateTime.parse("2022-06-15T10:30+02:00"), ZoneId.of("UTC"), Year.of(2022), null), // Crossing year boundary – 2022‑12‑31 23:30‑02:00 becomes 2023‑01‑01 UTC.
        Arguments.of("Source is 2 hours behind UTC on the last day of 2022; conversion to UTC moves to 2023.", ZonedDateTime.parse("2022-12-31T23:30-02:00"), ZoneId.of("UTC"), Year.of(2023), null), // Extreme +14:00 offset – shifts back to previous calendar year.
        Arguments.of("Extreme +14:00 offset shifts the instant back to the previous year.", ZonedDateTime.parse("2021-01-01T00:30+14:00"), ZoneId.of("UTC"), Year.of(2020), null), // Leap‑day with target zone Asia/Tokyo – year remains 2020.
        Arguments.of("Leap‑day instant in UTC; converting to Asia/Tokyo keeps the same year.", ZonedDateTime.parse("2020-02-29T12:00Z"), ZoneId.of("Asia/Tokyo"), Year.of(2020), null));
    }

    private static Stream<Arguments> provideDifferentTargetZoneCases() {
        return Stream.of(// Same zone – no change.
        Arguments.of("Source zone is -04:00 (EDT). Converting to the same zone does not change the year.", ZonedDateTime.parse("2023-03-27T01:30-04:00"), ZoneId.of("America/New_York"), Year.of(2023), null), // Pacific/Kiritimati (+14) – instant moves forward but stays same year.
        Arguments.of("Pacific/Kiritimati is +14:00. The instant moves forward by 18 hours but stays in 2023.", ZonedDateTime.parse("2023-03-27T01:30-04:00"), ZoneId.of("Pacific/Kiritimati"), Year.of(2023), null), // Pacific/Honolulu (-10) – instant moves earlier but stays same year.
        Arguments.of("Conversion to a far‑west zone (-10:00) moves the instant earlier, still within 2023.", ZonedDateTime.parse("2023-12-31T23:00-02:00"), ZoneId.of("Pacific/Honolulu"), Year.of(2023), null));
    }

    private static Stream<Arguments> provideEdgeCasesAndExceptions() {
        return Stream.of(// Null source object → NPE.
        Arguments.of("Passing a null source object should result in NullPointerException.", null, ZoneId.of("UTC"), null, NullPointerException.class), // Wrong type (LocalDate) → ClassCastException.
        Arguments.of("Providing a non‑ZonedDateTime object (LocalDate) should cause ClassCastException.", LocalDate.of(2022, 5, 10), ZoneId.of("UTC"), null, ClassCastException.class), // Converter options return null ZoneId → NPE from withZoneSameInstant(null).
        Arguments.of("If the Converter's options return a null ZoneId, withZoneSameInstant(null) throws NullPointerException.", ZonedDateTime.parse("2022-05-10T12:00Z"), null, null, NullPointerException.class), // Minimum supported year (1).
        Arguments.of("Minimum supported year (ISO‑8601 year 1).", ZonedDateTime.parse("0001-01-01T00:00Z"), ZoneId.of("UTC"), Year.of(1), null), // Maximum typical year (9999).
        Arguments.of("Maximum typical ISO year supported by java.time.Year.", ZonedDateTime.parse("9999-12-31T23:59:59Z"), ZoneId.of("UTC"), Year.of(9999), null));
    }

    private static Stream<Arguments> provideNullConverterCases() {
        return Stream.of(Arguments.of("Passing a null Converter should cause NullPointerException when the method tries to invoke converter.getOptions().", ZonedDateTime.parse("2022-06-15T10:30+02:00"), NullPointerException.class));
    }

    /**
     * Verify that a normal ZonedDateTime is converted to the correct {@link Year}
     * after the zone is adjusted to the converter's target zone.
     */
    @Test
    void testToYearStandardCase() {
        // Input date‑time in America/New_York (UTC‑05:00)
        ZonedDateTime source = ZonedDateTime.of(2023, 3, 15, 10, 0, 0, 0, ZoneId.of("America/New_York"));
        Year expected = Year.of(2023);
        Year actual = ZonedDateTimeConversions.toYear(source, mockConverter);
        assertEquals(expected, actual, "Year conversion did not match expected value");
    }

    /**
     * Verify that a date that crosses a year boundary when the zone is changed
     * is handled correctly.
     */
    @Test
    void testToYearCrossesYearBoundary() {
        // 2022‑12‑31 23:00 in New York (UTC‑05:00) => 2023‑01‑01 04:00 UTC
        ZonedDateTime source = ZonedDateTime.of(2022, 12, 31, 23, 0, 0, 0, ZoneId.of("America/New_York"));
        Year expected = Year.of(2023);
        Year actual = ZonedDateTimeConversions.toYear(source, mockConverter);
        assertEquals(expected, actual, "Year conversion across year boundary failed");
    }

    /**
     * The method casts the input to {@link ZonedDateTime} without a null‑check,
     * so a {@code null} argument should result in a {@link NullPointerException}.
     */
    @Test
    void testToYearWithNullInput() {
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toYear(null, mockConverter), "Expected NullPointerException when source is null");
    }

    /* -------------------------------------------------------------
     *  Group 1 – Normal conversion where the source ZonedDateTime is
     *           already close to the target zone (UTC).
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideNormalConversionCases")
    void testToYear_NormalConversion(String description, Object from, ZoneId targetZone, Year expectedYear, Class<? extends Throwable> expectedException) {
        if (expectedException != null) {
            assertThrows(expectedException, () -> ZonedDateTimeConversions.toYear(from, mockConverter), description);
            return;
        }
        when(mockOptions.getZoneId()).thenReturn(targetZone);
        Year actual = ZonedDateTimeConversions.toYear(from, mockConverter);
        assertEquals(expectedYear, actual, description);
    }

    /* -------------------------------------------------------------
     *  Group 2 – Different target zones (including far‑west / far‑east).
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideDifferentTargetZoneCases")
    void testToYear_DifferentTargetZones(String description, Object from, ZoneId targetZone, Year expectedYear, Class<? extends Throwable> expectedException) {
        if (expectedException != null) {
            assertThrows(expectedException, () -> ZonedDateTimeConversions.toYear(from, mockConverter), description);
            return;
        }
        when(mockOptions.getZoneId()).thenReturn(targetZone);
        Year actual = ZonedDateTimeConversions.toYear(from, mockConverter);
        assertEquals(expectedYear, actual, description);
    }

    /* -------------------------------------------------------------
     *  Group 3 – Edge cases and exceptional situations.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideEdgeCasesAndExceptions")
    void testToYear_EdgeCasesAndExceptions(String description, Object from, ZoneId targetZone, Year expectedYear, Class<? extends Throwable> expectedException) {
        if (expectedException != null) {
            if (targetZone == null) {
                // Simulate the converter returning a null ZoneId.
                when(mockOptions.getZoneId()).thenReturn(null);
            }
            assertThrows(expectedException, () -> ZonedDateTimeConversions.toYear(from, mockConverter), description);
            return;
        }
        when(mockOptions.getZoneId()).thenReturn(targetZone);
        Year actual = ZonedDateTimeConversions.toYear(from, mockConverter);
        assertEquals(expectedYear, actual, description);
    }

    /* -------------------------------------------------------------
     *  Group 4 – Null Converter argument.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideNullConverterCases")
    void testToYear_NullConverter(String description, Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> ZonedDateTimeConversions.toYear(from, null), description);
    }
}
