package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toMonthDay_Test {

    @Mock
    Converter mockConverter;

    @Mock
    ConverterOptions mockOptions;

    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise @Mock fields
        mocks = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Release mock resources
        mocks.close();
    }

    /**
     * Configures {@code mockConverter} to return a {@link ConverterOptions} that yields {@code zone}.
     */
    private void configureConverterWithZone(ZoneId zone) {
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(zone);
    }

    /**
     * Configures the mock to return {@code null} for {@code getOptions()}.
     */
    private void configureConverterWithNullOptions() {
        when(mockConverter.getOptions()).thenReturn(null);
    }

    /**
     * Configures the mock to return a {@link ConverterOptions} whose {@code getZoneId()} returns {@code null}.
     */
    private void configureConverterWithNullZone() {
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(null);
    }

    private static Stream<Arguments> sameDayValidProvider() {
        return Stream.of(// UTC source, New York target – still May 15
        Arguments.of(OffsetDateTime.of(2023, 5, 15, 10, 30, 0, 0, ZoneOffset.UTC), ZoneId.of("America/New_York"), MonthDay.of(5, 15), "OffsetDateTime at UTC converted to New York zone (UTC‑05:00). The local date remains May 15."), // -03:00 source, Paris (+01:00) – rolls to next day (Mar 1)
        Arguments.of(OffsetDateTime.of(2022, 2, 28, 23, 0, 0, 0, ZoneOffset.ofHours(-3)), ZoneId.of("Europe/Paris"), MonthDay.of(3, 1), "2022‑02‑28T23:00‑03:00 becomes 2022‑03‑01 in Paris."), // Leap day, UTC → UTC – unchanged
        Arguments.of(OffsetDateTime.of(2020, 2, 29, 12, 0, 0, 0, ZoneOffset.UTC), ZoneId.of("UTC"), MonthDay.of(2, 29), "Leap‑day stays the same when no zone shift occurs."));
    }

    private static Stream<Arguments> boundaryShiftProvider() {
        return Stream.of(// 2023‑12‑31 23:30‑02:00 → Tokyo (+09:00) => 2024‑01‑01
        Arguments.of(OffsetDateTime.of(2023, 12, 31, 23, 30, 0, 0, ZoneOffset.ofHours(-2)), ZoneId.of("Asia/Tokyo"), MonthDay.of(1, 1), "Cross‑year shift from 2023‑12‑31 to 2024‑01‑01 in Tokyo."), // 2021‑01‑01 00:15 +14:00 → Los Angeles (‑08:00) => 2020‑12‑31
        Arguments.of(OffsetDateTime.of(2021, 1, 1, 0, 15, 0, 0, ZoneOffset.ofHours(14)), ZoneId.of("America/Los_Angeles"), MonthDay.of(12, 31), "Cross‑year backward shift to previous year in Los Angeles."));
    }

    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(// null source
        Arguments.of(null, mockConverterProvider(ZoneId.of("UTC")), NullPointerException.class, "Null source should cause NPE due to cast."), // wrong type (String)
        Arguments.of("2023-05-15T10:30:00Z", mockConverterProvider(ZoneId.of("UTC")), ClassCastException.class, "String source should cause ClassCastException."), // null converter
        Arguments.of(OffsetDateTime.now(), null, NullPointerException.class, "Null converter leads to NPE when getOptions() is called."), // converter with null options
        Arguments.of(OffsetDateTime.now(), mockConverterWithNullOptions(), NullPointerException.class, "Null options cause NPE while accessing getZoneId()."), // converter with null zone
        Arguments.of(OffsetDateTime.now(), mockConverterWithNullZone(), NullPointerException.class, "Null ZoneId causes NPE in atZoneSameInstant(null)."));
    }

    /**
     * Helper that creates a {@link Converter} mock whose {@code getOptions()} returns a
     * {@link ConverterOptions} mock that yields the supplied {@code zone}.
     */
    private static Converter mockConverterProvider(ZoneId zone) {
        Converter converter = mock(Converter.class);
        ConverterOptions options = mock(ConverterOptions.class);
        when(converter.getOptions()).thenReturn(options);
        when(options.getZoneId()).thenReturn(zone);
        return converter;
    }

    /**
     * Helper that creates a {@link Converter} mock whose {@code getOptions()} returns {@code null}.
     */
    private static Converter mockConverterWithNullOptions() {
        Converter converter = mock(Converter.class);
        when(converter.getOptions()).thenReturn(null);
        return converter;
    }

    /**
     * Helper that creates a {@link Converter} mock whose {@code getOptions()} returns a
     * {@link ConverterOptions} mock whose {@code getZoneId()} returns {@code null}.
     */
    private static Converter mockConverterWithNullZone() {
        Converter converter = mock(Converter.class);
        ConverterOptions options = mock(ConverterOptions.class);
        when(converter.getOptions()).thenReturn(options);
        when(options.getZoneId()).thenReturn(null);
        return converter;
    }

    @Test
    void toMonthDay_WithUtcZone_ReturnsCorrectMonthDay() {
        // GIVEN
        OffsetDateTime source = OffsetDateTime.of(LocalDateTime.of(2023, Month.MAY, 15, 10, 30), ZoneOffset.UTC);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        // WHEN
        MonthDay result = OffsetDateTimeConversions.toMonthDay(source, mockConverter);
        // THEN
        assertEquals(MonthDay.of(5, 15), result, "MonthDay should represent the same date when the zone is UTC");
    }

    @Test
    void toMonthDay_WithDifferentZone_ReturnsAdjustedMonthDay() {
        // GIVEN
        // OffsetDateTime at +02:00 (e.g., 2023‑05‑15 01:00+02:00 is 2023‑05‑14 23:00 UTC)
        OffsetDateTime source = OffsetDateTime.of(LocalDateTime.of(2023, Month.MAY, 15, 1, 0), ZoneOffset.ofHours(2));
        // UTC‑05:00 (or ‑04:00 in DST)
        ZoneId targetZone = ZoneId.of("America/New_York");
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(targetZone);
        // Expected MonthDay after conversion to target zone
        LocalDate expectedDate = source.atZoneSameInstant(targetZone).toLocalDate();
        MonthDay expectedMonthDay = MonthDay.from(expectedDate);
        // WHEN
        MonthDay result = OffsetDateTimeConversions.toMonthDay(source, mockConverter);
        // THEN
        assertEquals(expectedMonthDay, result, "MonthDay should reflect the date in the target zone");
    }

    @Test
    void toMonthDay_NullSource_ThrowsNullPointerException() {
        // GIVEN
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toMonthDay(null, mockConverter), "Passing a null source should result in NPE because of the cast to OffsetDateTime");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("sameDayValidProvider")
    void toMonthDay_ValidSameDay(OffsetDateTime source, ZoneId targetZone, MonthDay expected, String description) {
        // GIVEN
        configureConverterWithZone(targetZone);
        // WHEN
        MonthDay result = OffsetDateTimeConversions.toMonthDay(source, mockConverter);
        // THEN
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("boundaryShiftProvider")
    void toMonthDay_ValidBoundaryShift(OffsetDateTime source, ZoneId targetZone, MonthDay expected, String description) {
        // GIVEN
        configureConverterWithZone(targetZone);
        // WHEN
        MonthDay result = OffsetDateTimeConversions.toMonthDay(source, mockConverter);
        // THEN
        assertEquals(expected, result, description);
    }

    @Test
    void toMonthDay_NanosecondPrecisionIgnored() {
        // GIVEN
        OffsetDateTime source = OffsetDateTime.of(2023, 3, 10, 23, 59, 59, 999_999_999, ZoneOffset.UTC);
        // UTC+01 during DST
        configureConverterWithZone(ZoneId.of("Europe/London"));
        // WHEN
        MonthDay result = OffsetDateTimeConversions.toMonthDay(source, mockConverter);
        // THEN
        assertEquals(MonthDay.of(3, 11), result, "Nanoseconds do not affect the date; conversion moves to next day in London.");
    }

    @Test
    void toMonthDay_LeapDayShiftsToNonLeapDay() {
        // GIVEN
        OffsetDateTime source = OffsetDateTime.of(2000, 2, 29, 0, 30, 0, 0, ZoneOffset.ofHours(1));
        // UTC‑05:00
        configureConverterWithZone(ZoneId.of("America/New_York"));
        // WHEN
        MonthDay result = OffsetDateTimeConversions.toMonthDay(source, mockConverter);
        // THEN
        assertEquals(MonthDay.of(2, 28), result, "Leap day at +01:00 becomes 2000‑02‑28 in New York.");
    }

    @Test
    void toMonthDay_DSTTransitionHandling() {
        // GIVEN
        OffsetDateTime source = OffsetDateTime.of(2021, 3, 14, 1, 30, 0, 0, // US Eastern before spring forward
        ZoneOffset.ofHours(-5));
        // Pacific time with DST jump
        configureConverterWithZone(ZoneId.of("America/Los_Angeles"));
        // WHEN
        MonthDay result = OffsetDateTimeConversions.toMonthDay(source, mockConverter);
        // THEN
        assertEquals(MonthDay.of(3, 13), result, "During DST transition the instant maps to previous calendar day in Los Angeles.");
    }

    @Test
    void toMonthDay_FixedOffsetZone() {
        // GIVEN
        OffsetDateTime source = OffsetDateTime.of(2024, 7, 31, 22, 0, 0, 0, ZoneOffset.UTC);
        ZoneId fixedOffset = ZoneId.ofOffset("UTC", ZoneOffset.ofHoursMinutes(5, 30));
        configureConverterWithZone(fixedOffset);
        // WHEN
        MonthDay result = OffsetDateTimeConversions.toMonthDay(source, mockConverter);
        // THEN
        assertEquals(MonthDay.of(8, 1), result, "UTC+05:30 pushes the date to the next month.");
    }

    @Test
    void toMonthDay_YearBoundaryForwardShift() {
        // GIVEN
        OffsetDateTime source = OffsetDateTime.of(9999, 12, 31, 23, 0, 0, 0, ZoneOffset.ofHours(-12));
        // +14:00
        configureConverterWithZone(ZoneId.of("Pacific/Kiritimati"));
        // WHEN
        MonthDay result = OffsetDateTimeConversions.toMonthDay(source, mockConverter);
        // THEN
        assertEquals(MonthDay.of(1, 1), result, "Maximum representable year rolls over to next year in far‑east zone.");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("invalidInputProvider")
    void toMonthDay_InvalidInputs(Object source, Converter converter, Class<? extends Throwable> expectedException, String description) {
        // WHEN / THEN
        assertThrows(expectedException, () -> OffsetDateTimeConversions.toMonthDay(source, converter), description);
    }
}
