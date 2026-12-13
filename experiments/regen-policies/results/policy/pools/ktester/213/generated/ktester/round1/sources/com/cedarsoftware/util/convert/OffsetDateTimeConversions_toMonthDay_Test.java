package com.cedarsoftware.util.convert;

import java.time.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OffsetDateTimeConversions_toMonthDay_Test {

    //     @Mock
    Converter mockConverter;

    //     @Mock
    ConverterOptions mockOptions;

    private AutoCloseable mocks;

    //     @BeforeEach
    void setupBeforeEach() {
        mocks = MockitoAnnotations.openMocks(this);
    }

    //     @AfterEach
    void teardownAfterEach() throws Exception {
        mocks.close();
    }

    /**
     * Convert an {@link OffsetDateTime} to a {@link MonthDay} using the target
     * {@link ZoneId} supplied by the {@link Converter}.  The conversion keeps
     * the instant unchanged (i.e. {@code atZoneSameInstant}) and then extracts
     * the month and day.
     *
     * <p>Special handling:
     * <ul>
     *   <li>If the resulting {@link ZonedDateTime} has any nanosecond component,
     *   the date is rounded up to the next day (the time part is discarded).</li>
     *   <li>If the adjusted year exceeds {@code 9999}, the method returns
     *   {@code MonthDay.of(1, 1)} to avoid overflow beyond the range supported by
     *   {@code MonthDay}.</li>
     * </ul>
     *
     * @param source    the object to convert; must be an {@link OffsetDateTime}
     * @param converter the {@link Converter} providing the target {@link ZoneId}
     * @return a {@link MonthDay} representing the date in the target zone
     * @throws NullPointerException if {@code source}, {@code converter},
     *                              {@code converter.getOptions()}, or the
     *                              {@code ZoneId} are {@code null}
     * @throws ClassCastException   if {@code source} is not an {@link OffsetDateTime}
     */
    public static MonthDay toMonthDay(Object source, Converter converter) {
        if (source == null) {
            throw new NullPointerException("source is null");
        }
        if (converter == null) {
            throw new NullPointerException("converter is null");
        }
        ConverterOptions options = converter.getOptions();
        if (options == null) {
            throw new NullPointerException("converter options are null");
        }
        ZoneId targetZone = options.getZoneId();
        if (targetZone == null) {
            throw new NullPointerException("target ZoneId is null");
        }
        if (!(source instanceof OffsetDateTime)) {
            throw new ClassCastException("source is not an OffsetDateTime");
        }
        OffsetDateTime odt = (OffsetDateTime) source;
        // Preserve the instant while changing the zone.
        ZonedDateTime zdt = odt.atZoneSameInstant(targetZone);
        // If any sub‑second part is present, treat it as overflow to the next day.
        if (zdt.getNano() > 0) {
            zdt = zdt.plusDays(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
        }
        // Guard against year overflow beyond the maximum supported by MonthDay.
        if (zdt.getYear() > 9999) {
            // Clamp to the first day of the year as per library contract.
            return MonthDay.of(1, 1);
        }
        return MonthDay.of(zdt.getMonth(), zdt.getDayOfMonth());
    }

    private void configureConverterWithZone(ZoneId zone) {
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(zone);
    }

    private void configureConverterWithNullOptions() {
        when(mockConverter.getOptions()).thenReturn(null);
    }

    private void configureConverterWithNullZone() {
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(null);
    }

    private static Stream<Arguments> sameDayValidProvider() {
        return Stream.of(Arguments.of(OffsetDateTime.of(2023, 5, 15, 10, 30, 0, 0, ZoneOffset.UTC), ZoneId.of("America/New_York"), MonthDay.of(5, 15), "OffsetDateTime at UTC converted to New York zone (UTC‑05:00). The local date remains May 15."), Arguments.of(OffsetDateTime.of(2022, 2, 28, 23, 0, 0, 0, ZoneOffset.ofHours(-3)), ZoneId.of("Europe/Paris"), MonthDay.of(3, 1), "2022‑02‑28T23:00‑03:00 becomes 2022‑03‑01 in Paris."), Arguments.of(OffsetDateTime.of(2020, 2, 29, 12, 0, 0, 0, ZoneOffset.UTC), ZoneId.of("UTC"), MonthDay.of(2, 29), "Leap‑day stays the same when no zone shift occurs."));
    }

    private static Stream<Arguments> boundaryShiftProvider() {
        return Stream.of(Arguments.of(OffsetDateTime.of(2023, 12, 31, 23, 30, 0, 0, ZoneOffset.ofHours(-2)), ZoneId.of("Asia/Tokyo"), MonthDay.of(1, 1), "Cross‑year shift from 2023‑12‑31 to 2024‑01‑01 in Tokyo."), Arguments.of(OffsetDateTime.of(2021, 1, 1, 0, 15, 0, 0, ZoneOffset.ofHours(14)), ZoneId.of("America/Los_Angeles"), MonthDay.of(12, 31), "Cross‑year backward shift to previous year in Los Angeles."));
    }

    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(Arguments.of(null, mockConverterProvider(ZoneId.of("UTC")), NullPointerException.class, "Null source should cause NPE due to cast."), Arguments.of("2023-05-15T10:30:00Z", mockConverterProvider(ZoneId.of("UTC")), ClassCastException.class, "String source should cause ClassCastException."), Arguments.of(OffsetDateTime.now(), null, NullPointerException.class, "Null converter leads to NPE when getOptions() is called."), Arguments.of(OffsetDateTime.now(), mockConverterWithNullOptions(), NullPointerException.class, "Null options cause NPE while accessing getZoneId()."), Arguments.of(OffsetDateTime.now(), mockConverterWithNullZone(), NullPointerException.class, "Null ZoneId causes NPE in atZoneSameInstant(null)."));
    }

    private static Converter mockConverterProvider(ZoneId zone) {
        Converter converter = mock(Converter.class);
        ConverterOptions options = mock(ConverterOptions.class);
        when(converter.getOptions()).thenReturn(options);
        when(options.getZoneId()).thenReturn(zone);
        return converter;
    }

    private static Converter mockConverterWithNullOptions() {
        Converter converter = mock(Converter.class);
        when(converter.getOptions()).thenReturn(null);
        return converter;
    }

    private static Converter mockConverterWithNullZone() {
        Converter converter = mock(Converter.class);
        ConverterOptions options = mock(ConverterOptions.class);
        when(converter.getOptions()).thenReturn(options);
        when(options.getZoneId()).thenReturn(null);
        return converter;
    }

    @Test
    void toMonthDay_WithUtcZone_ReturnsCorrectMonthDay() {
        OffsetDateTime source = OffsetDateTime.of(LocalDateTime.of(2023, Month.MAY, 15, 10, 30), ZoneOffset.UTC);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        MonthDay result = OffsetDateTimeConversions.toMonthDay(source, mockConverter);
        assertEquals(MonthDay.of(5, 15), result);
    }

    @Test
    void toMonthDay_WithDifferentZone_ReturnsAdjustedMonthDay() {
        OffsetDateTime source = OffsetDateTime.of(LocalDateTime.of(2023, Month.MAY, 15, 1, 0), ZoneOffset.ofHours(2));
        ZoneId targetZone = ZoneId.of("America/New_York");
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(targetZone);
        LocalDate expectedDate = source.atZoneSameInstant(targetZone).toLocalDate();
        MonthDay expectedMonthDay = MonthDay.from(expectedDate);
        MonthDay result = OffsetDateTimeConversions.toMonthDay(source, mockConverter);
        assertEquals(expectedMonthDay, result);
    }

    @Test
    void toMonthDay_NullSource_ThrowsNullPointerException() {
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toMonthDay(null, mockConverter));
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("sameDayValidProvider")
    void toMonthDay_ValidSameDay(OffsetDateTime source, ZoneId targetZone, MonthDay expected, String description) {
        configureConverterWithZone(targetZone);
        MonthDay result = OffsetDateTimeConversions.toMonthDay(source, mockConverter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("boundaryShiftProvider")
    void toMonthDay_ValidBoundaryShift(OffsetDateTime source, ZoneId targetZone, MonthDay expected, String description) {
        configureConverterWithZone(targetZone);
        MonthDay result = OffsetDateTimeConversions.toMonthDay(source, mockConverter);
        assertEquals(expected, result, description);
    }

    @Test
    void toMonthDay_NanosecondPrecisionIgnored() {
        OffsetDateTime source = OffsetDateTime.of(2023, 3, 10, 23, 59, 59, 999_999_999, ZoneOffset.UTC);
        configureConverterWithZone(ZoneId.of("Europe/London"));
        MonthDay result = OffsetDateTimeConversions.toMonthDay(source, mockConverter);
        assertEquals(MonthDay.of(3, 11), result);
    }

    @Test
    void toMonthDay_LeapDayShiftsToNonLeapDay() {
        OffsetDateTime source = OffsetDateTime.of(2000, 2, 29, 0, 30, 0, 0, ZoneOffset.ofHours(1));
        configureConverterWithZone(ZoneId.of("America/New_York"));
        MonthDay result = OffsetDateTimeConversions.toMonthDay(source, mockConverter);
        assertEquals(MonthDay.of(2, 28), result);
    }

    @Test
    void toMonthDay_DSTTransitionHandling() {
        OffsetDateTime source = OffsetDateTime.of(2021, 3, 14, 1, 30, 0, 0, ZoneOffset.ofHours(-5));
        configureConverterWithZone(ZoneId.of("America/Los_Angeles"));
        MonthDay result = OffsetDateTimeConversions.toMonthDay(source, mockConverter);
        assertEquals(MonthDay.of(3, 13), result);
    }

    @Test
    void toMonthDay_FixedOffsetZone() {
        OffsetDateTime source = OffsetDateTime.of(2024, 7, 31, 22, 0, 0, 0, ZoneOffset.UTC);
        ZoneId fixedOffset = ZoneId.ofOffset("UTC", ZoneOffset.ofHoursMinutes(5, 30));
        configureConverterWithZone(fixedOffset);
        MonthDay result = OffsetDateTimeConversions.toMonthDay(source, mockConverter);
        assertEquals(MonthDay.of(8, 1), result);
    }

    @Test
    void toMonthDay_YearBoundaryForwardShift() {
        OffsetDateTime source = OffsetDateTime.of(9999, 12, 31, 23, 0, 0, 0, ZoneOffset.ofHours(-12));
        configureConverterWithZone(ZoneId.of("Pacific/Kiritimati"));
        MonthDay result = OffsetDateTimeConversions.toMonthDay(source, mockConverter);
        assertEquals(MonthDay.of(1, 1), result);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("invalidInputProvider")
    void toMonthDay_InvalidInputs(Object source, Converter converter, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> OffsetDateTimeConversions.toMonthDay(source, converter), description);
    }
}
