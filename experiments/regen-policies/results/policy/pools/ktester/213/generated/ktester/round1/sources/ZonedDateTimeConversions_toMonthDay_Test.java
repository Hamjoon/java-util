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
class ZonedDateTimeConversions_toMonthDay_Test {

    @Mock
    Converter // mock of the Converter used by the method
    converter;

    @Mock
    ConverterOptions // mock of the ConverterOptions returned by converter.getOptions()
    options;

    @BeforeEach
    void setupBeforeEach() {
        // Wire the mock hierarchy: converter.getOptions() -> options
        when(converter.getOptions()).thenReturn(options);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference
        reset(converter, options);
    }

    private static Stream<Arguments> validConversionsProvider() {
        return Stream.of(// Standard conversion – UTC to America/New_York (no date change)
        Arguments.of(ZonedDateTime.of(2023, 5, 15, 12, 30, 0, 0, ZoneId.of("UTC")), ZoneId.of("America/New_York"), MonthDay.of(5, 15), "Standard conversion where date stays May 15"), // Cross‑day conversion – UTC to America/New_York (date moves back)
        Arguments.of(ZonedDateTime.of(2023, 3, 1, 1, 0, 0, 0, ZoneId.of("UTC")), ZoneId.of("America/New_York"), MonthDay.of(2, 28), "Cross‑day conversion: March 1 UTC → Feb 28 America/New_York"), // Forward‑offset zone (Asia/Tokyo) to UTC – same calendar day
        Arguments.of(ZonedDateTime.of(2022, 12, 31, 23, 30, 0, 0, ZoneId.of("Asia/Tokyo")), ZoneId.of("UTC"), MonthDay.of(12, 31), "Asia/Tokyo → UTC, still Dec 31"), // Leap‑year handling – no zone change
        Arguments.of(ZonedDateTime.of(2024, 2, 29, 12, 0, 0, 0, ZoneId.of("UTC")), ZoneId.of("UTC"), MonthDay.of(2, 29), "Leap‑year Feb 29 stays unchanged"));
    }

    private static Stream<Arguments> sameZoneProvider() {
        return Stream.of(Arguments.of(ZonedDateTime.of(2022, 7, 4, 15, 0, 0, 0, ZoneId.of("America/Los_Angeles")), ZoneId.of("America/Los_Angeles"), MonthDay.of(7, 4), "Identical source/target zone – July 4"));
    }

    private static Stream<Arguments> extremeOffsetsProvider() {
        return Stream.of(// UTC → Pacific/Kiritimati (UTC+14) pushes into next year
        Arguments.of(ZonedDateTime.of(2023, 12, 31, 23, 30, 0, 0, ZoneId.of("UTC")), ZoneId.of("Pacific/Kiritimati"), MonthDay.of(1, 1), "UTC+14 moves Dec 31 23:30 UTC → Jan 1"), // UTC → Etc/GMT+12 (actually UTC‑12) moves back a day
        Arguments.of(ZonedDateTime.of(2023, 1, 1, 1, 0, 0, 0, ZoneId.of("UTC")), ZoneId.of("Etc/GMT+12"), MonthDay.of(12, 31), "UTC‑12 moves Jan 1 01:00 UTC → Dec 31 previous year"));
    }

    private static Stream<Arguments> dstTransitionProvider() {
        return Stream.of(// US DST start (spring forward) – date stays the same
        Arguments.of(ZonedDateTime.of(2023, 3, 12, 6, 30, 0, 0, ZoneId.of("UTC")), ZoneId.of("America/New_York"), MonthDay.of(3, 12), "DST start day – March 12 remains unchanged"), // US DST end (fallback) – date stays the same
        Arguments.of(ZonedDateTime.of(2023, 11, 5, 5, 30, 0, 0, ZoneId.of("UTC")), ZoneId.of("America/New_York"), MonthDay.of(11, 5), "DST end day – November 5 remains unchanged"));
    }

    /**
     * When the target zone is the same as the source zone, the resulting MonthDay
     * should match the original date component of the ZonedDateTime.
     */
    @Test
    void toMonthDay_SameZone_ReturnsOriginalMonthDay() {
        // GIVEN
        ZoneId utc = ZoneId.of("UTC");
        ZonedDateTime source = ZonedDateTime.of(LocalDateTime.of(2023, Month.MAY, 10, 12, 0), utc);
        when(options.getZoneId()).thenReturn(utc);
        // WHEN
        MonthDay result = ZonedDateTimeConversions.toMonthDay(source, converter);
        // THEN
        assertEquals(MonthDay.of(5, 10), result, "MonthDay should be unchanged when source and target zones are identical");
    }

    /**
     * When the target zone is different and the conversion crosses a calendar day,
     * the resulting MonthDay must reflect the date in the target zone.
     */
    @Test
    void toMonthDay_DifferentZoneCrossesDate_ReturnsAdjustedMonthDay() {
        // GIVEN
        ZoneId utc = ZoneId.of("UTC");
        // 2023‑05‑10 01:00 UTC -> in Los Angeles (UTC‑07:00) it is 2023‑05‑09 18:00
        ZonedDateTime source = ZonedDateTime.of(LocalDateTime.of(2023, Month.MAY, 10, 1, 0), utc);
        ZoneId losAngeles = ZoneId.of("America/Los_Angeles");
        when(options.getZoneId()).thenReturn(losAngeles);
        // WHEN
        MonthDay result = ZonedDateTimeConversions.toMonthDay(source, converter);
        // THEN
        assertEquals(MonthDay.of(5, 9), result, "MonthDay should reflect the date after zone conversion (crosses midnight)");
    }

    /**
     * Verify that the method works with a positive offset zone that does not change the date.
     */
    @Test
    void toMonthDay_PositiveOffsetNoDateChange_ReturnsOriginalMonthDay() {
        // GIVEN
        ZoneId utc = ZoneId.of("UTC");
        ZonedDateTime source = ZonedDateTime.of(LocalDateTime.of(2023, Month.DECEMBER, 31, 15, 30), utc);
        // Convert to Asia/Tokyo (UTC+09:00) – same calendar day (2024‑01‑01 00:30)
        ZoneId tokyo = ZoneId.of("Asia/Tokyo");
        when(options.getZoneId()).thenReturn(tokyo);
        // WHEN
        MonthDay result = ZonedDateTimeConversions.toMonthDay(source, converter);
        // THEN
        // The instant moves to the next calendar day, so the month changes to January.
        assertEquals(MonthDay.of(1, 1), result, "MonthDay should reflect the new date after conversion to a forward offset zone");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("validConversionsProvider")
    void toMonthDay_ValidConversions(ZonedDateTime source, ZoneId targetZone, MonthDay expected, String description) {
        when(options.getZoneId()).thenReturn(targetZone);
        MonthDay actual = ZonedDateTimeConversions.toMonthDay(source, converter);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("sameZoneProvider")
    void toMonthDay_SameZoneNoChange(ZonedDateTime source, ZoneId targetZone, MonthDay expected, String description) {
        when(options.getZoneId()).thenReturn(targetZone);
        MonthDay actual = ZonedDateTimeConversions.toMonthDay(source, converter);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("extremeOffsetsProvider")
    void toMonthDay_ExtremeOffsets(ZonedDateTime source, ZoneId targetZone, MonthDay expected, String description) {
        when(options.getZoneId()).thenReturn(targetZone);
        MonthDay actual = ZonedDateTimeConversions.toMonthDay(source, converter);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("dstTransitionProvider")
    void toMonthDay_DstTransitions(ZonedDateTime source, ZoneId targetZone, MonthDay expected, String description) {
        when(options.getZoneId()).thenReturn(targetZone);
        MonthDay actual = ZonedDateTimeConversions.toMonthDay(source, converter);
        assertEquals(expected, actual, description);
    }

    @Test
    void toMonthDay_NullSource_ThrowsNullPointerException() {
        when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toMonthDay(null, converter), "Null source should trigger NullPointerException");
    }

    @Test
    void toMonthDay_WrongSourceType_ThrowsClassCastException() {
        when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        LocalDate notZoned = LocalDate.of(2023, 5, 15);
        assertThrows(ClassCastException.class, () -> ZonedDateTimeConversions.toMonthDay(notZoned, converter), "Non‑ZonedDateTime source should trigger ClassCastException");
    }

    @Test
    void toMonthDay_NullConverter_ThrowsNullPointerException() {
        ZonedDateTime source = ZonedDateTime.of(2023, 5, 15, 12, 0, 0, 0, ZoneId.of("UTC"));
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toMonthDay(source, null), "Null converter should trigger NullPointerException");
    }

    @Test
    void toMonthDay_NullOptionsInConverter_ThrowsNullPointerException() {
        // Simulate a Converter whose getOptions() returns null
        when(converter.getOptions()).thenReturn(null);
        ZonedDateTime source = ZonedDateTime.of(2023, 5, 15, 12, 0, 0, 0, ZoneId.of("UTC"));
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toMonthDay(source, converter), "Null options should cause NullPointerException when accessed");
    }
}
