package com.cedarsoftware.util.convert;

import java.time.MonthDay;
import java.time.ZoneId;
import java.time.LocalDateTime;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.ZoneOffset;
import java.util.Date;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toMonthDay_Test {

    @Mock
    private Converter mockConverter;

    @Mock
    private ConverterOptions mockOptions;

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock hierarchy: converter -> options -> zoneId
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid interference between tests.
        Mockito.reset(mockConverter, mockOptions);
    }

    private static Object[] invalidSourceProvider() {
        return new Object[] { // String
        "2023-05-15T10:20:30", // java.util.Date
        new Date() };
    }

    private static Object[][] leapDayProvider() {
        return new Object[][] { { LocalDateTime.of(2020, 2, 29, 23, 59, 59), MonthDay.of(2, 29) }, { LocalDateTime.of(2019, 2, 28, 12, 0), MonthDay.of(2, 28) } };
    }

    private static Object[][] extremeZoneProvider() {
        return new Object[][] { { ZoneOffset.ofHoursMinutes(14, 0), LocalDateTime.of(2023, 12, 31, 23, 0), MonthDay.of(12, 31) }, { ZoneOffset.ofHours(-12), LocalDateTime.of(2023, 1, 1, 1, 0), MonthDay.of(1, 1) } };
    }

    @Test
    void toMonthDay_convertsLocalDateTimeUsingConverterZone() {
        // GIVEN
        LocalDateTime source = LocalDateTime.of(2023, 3, 15, 10, 30, 45);
        // month and day from the source
        MonthDay expected = MonthDay.of(3, 15);
        // WHEN
        MonthDay result = LocalDateTimeConversions.toMonthDay(source, mockConverter);
        // THEN
        assertEquals(expected, result, "The MonthDay should reflect the month and day of the supplied LocalDateTime");
    }

    @Test
    void toMonthDay_withDifferentZoneStillReturnsSameMonthDay() {
        // GIVEN
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("America/New_York"));
        // Dec 31st
        LocalDateTime source = LocalDateTime.of(2022, 12, 31, 23, 0);
        MonthDay expected = MonthDay.of(12, 31);
        // WHEN
        MonthDay result = LocalDateTimeConversions.toMonthDay(source, mockConverter);
        // THEN
        assertEquals(expected, result, "MonthDay should be based on the LocalDate part, independent of the zone used");
    }

    /* ---------- Null handling ---------- */
    @Test
    void toMonthDay_nullFromThrowsNPE() {
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toMonthDay(null, mockConverter), "Passing a null 'from' should result in NullPointerException");
    }

    @Test
    void toMonthDay_nullConverterThrowsNPE() {
        LocalDateTime source = LocalDateTime.of(2023, 1, 1, 0, 0);
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toMonthDay(source, null), "Passing a null Converter should result in NullPointerException");
    }

    @Test
    void toMonthDay_nullBothParametersThrowsNPE() {
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toMonthDay(null, null), "Both parameters null should trigger NullPointerException");
    }

    /* ---------- Invalid source type ---------- */
    @ParameterizedTest(name = "{index}: from={0}")
    @MethodSource("invalidSourceProvider")
    void toMonthDay_invalidSourceTypes(Object invalidSource) {
        assertThrows(ClassCastException.class, () -> LocalDateTimeConversions.toMonthDay(invalidSource, mockConverter), "Invalid source type should cause ClassCastException");
    }

    /* ---------- Leap day handling ---------- */
    @ParameterizedTest(name = "{index}: {0} -> {1}")
    @MethodSource("leapDayProvider")
    void toMonthDay_leapDayHandling(LocalDateTime source, MonthDay expected) {
        MonthDay result = LocalDateTimeConversions.toMonthDay(source, mockConverter);
        assertEquals(expected, result, () -> "Expected MonthDay " + expected + " for source " + source);
    }

    /* ---------- Extreme zone offsets (no effect on month‑day) ---------- */
    @ParameterizedTest(name = "{index}: zone={0}")
    @MethodSource("extremeZoneProvider")
    void toMonthDay_extremeZoneOffsets(ZoneId zone, LocalDateTime source, MonthDay expected) {
        when(mockOptions.getZoneId()).thenReturn(zone);
        MonthDay result = LocalDateTimeConversions.toMonthDay(source, mockConverter);
        assertEquals(expected, result, () -> "With zone " + zone + " the MonthDay should remain " + expected);
    }

    /* ---------- Converter with null ZoneId ---------- */
    @Test
    void toMonthDay_converterWithNullZoneIdThrowsNPE() {
        when(mockOptions.getZoneId()).thenReturn(null);
        LocalDateTime source = LocalDateTime.of(2023, 6, 15, 12, 0);
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toMonthDay(source, mockConverter), "A null ZoneId from ConverterOptions should cause NullPointerException");
    }

    /* ---------- Converter options null ---------- */
    @Test
    void toMonthDay_converterWithNullOptionsThrowsNPE() {
        when(mockConverter.getOptions()).thenReturn(null);
        LocalDateTime source = LocalDateTime.of(2023, 5, 15, 10, 0);
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toMonthDay(source, mockConverter), "Null options from Converter should cause NullPointerException");
    }
}
