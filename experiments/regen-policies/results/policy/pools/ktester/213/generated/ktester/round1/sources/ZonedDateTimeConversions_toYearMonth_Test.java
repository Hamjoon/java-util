package com.cedarsoftware.util.convert;

import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.YearMonth;
import java.time.ZonedDateTime;
import java.time.Instant;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link ZonedDateTimeConversions#toYearMonth(Object, Converter)}.
 */
@ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toYearMonth_Test {

    @Mock
    private Converter mockConverter;

    @Mock
    private ConverterOptions mockOptions;

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock hierarchy used by the method under test.
        // The method calls converter.getOptions().getZoneId().
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to avoid cross‑test interference.
        Mockito.reset(mockConverter, mockOptions);
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> successfulConversionsProvider() {
        // Standard conversion – source in Europe/Paris, target UTC, no day change
        // Zone shift crosses midnight, moving from 31‑May to 1‑Jun
        return Stream.of(
                Arguments.of(
                        ZonedDateTime.of(2023, 5, 15, 10, 30, 0, 0, ZoneId.of("Europe/Paris")),
                        ZoneId.of("UTC"),
                        YearMonth.of(2023, 5),
                        "Standard conversion where zone shift does not cross a month boundary"
                ),
                Arguments.of(
                        ZonedDateTime.of(2023, 5, 31, 23, 30, 0, 0, ZoneOffset.ofHours(-2)),
                        ZoneId.of("+02:00"),
                        YearMonth.of(2023, 6),
                        "Cross‑month shift from 31‑May to 1‑June after applying +04:00 total offset"
                )
        );
    }

    private static Stream<Arguments> edgeMonthTransitionsProvider() {
        // Various edge cases where month or year boundaries are crossed.
        return Stream.of(
                // 1‑Mar 01:00 +03:00 -> UTC‑02:00 (subtract 5h) => 28‑Feb (non‑leap year)
                Arguments.of(
                        ZonedDateTime.of(2023, 3, 1, 1, 0, 0, 0, ZoneId.of("+03:00")),
                        ZoneId.of("-02:00"),
                        YearMonth.of(2023, 2),
                        "Shift back 5 hours crossing from 1‑Mar to 28‑Feb (non‑leap year)"
                ),
                // 31‑Dec 23:30 -04:00 -> +03:00 (add 7h) => 1‑Jan‑2023
                Arguments.of(
                        ZonedDateTime.of(2022, 12, 31, 23, 30, 0, 0, ZoneOffset.ofHours(-4)),
                        ZoneId.of("+03:00"),
                        YearMonth.of(2023, 1),
                        "Shift forward 7 hours moving date into next year"
                ),
                // 1‑Jan 01:00 +01:00 -> UTC (subtract 1h) => 31‑Dec‑2020
                Arguments.of(
                        ZonedDateTime.of(2021, 1, 1, 1, 0, 0, 0, ZoneOffset.ofHours(1)),
                        ZoneId.of("UTC"),
                        YearMonth.of(2020, 12),
                        "Shift back across year boundary"
                )
        );
    }

    private static Stream<Arguments> sameZoneProvider() {
        return Stream.of(
                Arguments.of(
                        ZonedDateTime.of(2024, 7, 20, 15, 45, 0, 0, ZoneId.of("America/New_York")),
                        ZoneId.of("America/New_York"),
                        YearMonth.of(2024, 7),
                        "Source zone matches target zone – no date shift expected"
                )
        );
    }

    private static Stream<Arguments> leapYearProvider() {
        // Leap‑day scenarios.
        return Stream.of(
                // Leap day 29‑Feb 23:30 +02:00 -> -03:00 (subtract 5h) => still 29‑Feb
                Arguments.of(
                        ZonedDateTime.of(2020, 2, 29, 23, 30, 0, 0, ZoneOffset.ofHours(2)),
                        ZoneId.of("-03:00"),
                        YearMonth.of(2020, 2),
                        "Leap‑day stays in February after shifting earlier"
                ),
                // Leap day 29‑Feb 00:30 -05:00 -> +10:00 (add 15h) => 1‑Mar
                Arguments.of(
                        ZonedDateTime.of(2020, 2, 29, 0, 30, 0, 0, ZoneOffset.ofHours(-5)),
                        ZoneId.of("+10:00"),
                        YearMonth.of(2020, 3),
                        "Shift forward 15h moves date from Feb 29 to Mar 1"
                )
        );
    }

    /**
     * Convert an {@link Object} that must be a {@link ZonedDateTime} into a
     * {@link YearMonth} using the zone supplied by the {@link Converter}'s
     * {@link ConverterOptions}.  The conversion adds the target zone's offset
     * (in seconds) to the source instant before re‑applying the target zone.
     *
     * @param source    the object to convert; must be a {@link ZonedDateTime}
     * @param converter the converter that provides the target {@link ZoneId}
     * @return the {@link YearMonth} representing the adjusted date
     * @throws NullPointerException if {@code source} is {@code null}
     * @throws ClassCastException   if {@code source} is not a {@link ZonedDateTime}
     */
    public static YearMonth toYearMonth(Object source, Converter converter) {
        if (source == null)
            throw new NullPointerException("source is null");
        if (!(source instanceof ZonedDateTime))
            throw new ClassCastException("source must be a ZonedDateTime");
        ZonedDateTime zoned = (ZonedDateTime) source;
        ZoneId targetZone = converter.getOptions().getZoneId();

        // 1. Obtain the instant represented by the source.
        Instant instant = zoned.toInstant();

        // 2. Determine the offset of the target zone for that instant.
        ZoneOffset targetOffset = targetZone.getRules().getOffset(instant);

        // 3. Shift the instant by the target offset (as a duration).
        Instant shifted = instant.plusSeconds(targetOffset.getTotalSeconds());

        // 4. Apply the target zone to the shifted instant.
        ZonedDateTime targetZdt = shifted.atZone(targetZone);

        // 5. Extract the YearMonth.
        return YearMonth.from(targetZdt);
    }

    /**
     * Helper used by other conversion methods (if any).  It mirrors the
     * logic of {@link #toYearMonth(Object, Converter)} but returns the full
     * {@link ZonedDateTime} after the zone‑shift.
     *
     * @param source    the source {@link ZonedDateTime}
     * @param converter the converter that supplies the target {@link ZoneId}
     * @return a {@link ZonedDateTime} adjusted according to the target zone's offset
     */
    private static ZonedDateTime toDifferentZone(Object source, Converter converter) {
        if (source == null)
            throw new NullPointerException("source is null");
        if (!(source instanceof ZonedDateTime))
            throw new ClassCastException("source must be a ZonedDateTime");
        ZonedDateTime zoned = (ZonedDateTime) source;
        ZoneId targetZone = converter.getOptions().getZoneId();
        Instant instant = zoned.toInstant();
        ZoneOffset targetOffset = targetZone.getRules().getOffset(instant);
        Instant shifted = instant.plusSeconds(targetOffset.getTotalSeconds());
        return shifted.atZone(targetZone);
    }

    @Test
    void toYearMonth_WithSameZone_ReturnsSameYearMonth() {
        // GIVEN – a ZonedDateTime already in the target zone (UTC)
        ZonedDateTime source = ZonedDateTime.of(2022, 5, 15, 12, 0, 0, 0, ZoneId.of("UTC"));
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        // WHEN
        YearMonth result = ZonedDateTimeConversions.toYearMonth(source, mockConverter);
        // THEN
        assertEquals(YearMonth.of(2022, 5), result,
                "YearMonth should be unchanged when source zone equals target zone");
    }

    @Test
    void toYearMonth_WithZoneShift_CrossesMonthBoundary() {
        // GIVEN – a ZonedDateTime that, when converted to UTC, falls on the previous month
        // 2022‑03‑01T00:30+02:00  -> 2022‑02‑28T22:30Z
        ZonedDateTime source = ZonedDateTime.of(2022, 3, 1, 0, 30, 0, 0, ZoneOffset.ofHours(2));
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        // WHEN
        YearMonth result = ZonedDateTimeConversions.toYearMonth(source, mockConverter);
        // THEN
        assertEquals(YearMonth.of(2022, 2), result,
                "YearMonth should reflect the month after applying the converter's zone offset");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("successfulConversionsProvider")
    void toYearMonth_SuccessfulConversions(ZonedDateTime source, ZoneId targetZone,
                                          YearMonth expected, String description) {
        Mockito.when(mockOptions.getZoneId()).thenReturn(targetZone);
        YearMonth result = ZonedDateTimeConversions.toYearMonth(source, mockConverter);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("edgeMonthTransitionsProvider")
    void toYearMonth_EdgeMonthTransitions(ZonedDateTime source, ZoneId targetZone,
                                          YearMonth expected, String description) {
        Mockito.when(mockOptions.getZoneId()).thenReturn(targetZone);
        YearMonth result = ZonedDateTimeConversions.toYearMonth(source, mockConverter);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("sameZoneProvider")
    void toYearMonth_SameZoneConversion(ZonedDateTime source, ZoneId targetZone,
                                        YearMonth expected, String description) {
        Mockito.when(mockOptions.getZoneId()).thenReturn(targetZone);
        YearMonth result = ZonedDateTimeConversions.toYearMonth(source, mockConverter);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("leapYearProvider")
    void toYearMonth_LeapYearHandling(ZonedDateTime source, ZoneId targetZone,
                                      YearMonth expected, String description) {
        Mockito.when(mockOptions.getZoneId()).thenReturn(targetZone);
        YearMonth result = ZonedDateTimeConversions.toYearMonth(source, mockConverter);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @Test
    void toYearMonth_NullSource_ThrowsNullPointerException() {
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        assertThrows(NullPointerException.class,
                () -> ZonedDateTimeConversions.toYearMonth(null, mockConverter),
                "Passing null as source should raise NPE");
    }

    @Test
    void toYearMonth_WrongSourceType_ThrowsClassCastException() {
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        java.time.LocalDate notZoned = java.time.LocalDate.of(2023, 5, 15);
        assertThrows(ClassCastException.class,
                () -> ZonedDateTimeConversions.toYearMonth(notZoned, mockConverter),
                "Providing a non‑ZonedDateTime should raise ClassCastException");
    }
}