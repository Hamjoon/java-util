package com.cedarsoftware.util.convert;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.YearMonth;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toYearMonth_Test {

    /**
     * Minimal stub of {@link Converter} that only returns a {@link ConverterOptions}
     * instance with a configurable {@link ZoneId}.  This is sufficient for the
     * {@code toYearMonth} method which only queries {@code getOptions().getZoneId()}.
     */
//     private static final class TestConverter implements Converter {

        private final ConverterOptions options;

        TestConverter(ZoneId zoneId) {
//             this.options = new ConverterOptions();
//             this.options.setZoneId(zoneId);
        }

//         @Override
//         public ConverterOptions getOptions() {
//             return options;
//         }
        // The real {@code Converter} interface contains many other methods.
        // They are not needed for these tests, so we leave them with default
        // (empty) implementations.
    }

    @Nested
    @DisplayName("Normal Cases")
    class NormalCases {

        @ParameterizedTest(name = "{index}: {0}")
        @MethodSource("normalCaseProvider")
        void testNormalCases(String description, OffsetDateTime from, ZoneId targetZone, YearMonth expected) {
            // Arrange
            Converter converter = createConverter(targetZone);
            // Act
            YearMonth result = OffsetDateTimeConversions.toYearMonth(from, converter);
            // Assert
            assertEquals(expected, result, description);
        }

        private Stream<Arguments> normalCaseProvider() {
            return Stream.of(Arguments.of("Standard conversion where source and target zones are both UTC", OffsetDateTime.of(2023, 5, 15, 10, 30, 0, 0, ZoneOffset.UTC), ZoneId.of("UTC"), YearMonth.of(2023, 5)), Arguments.of("Conversion to America/Los_Angeles shifts date back to previous month", OffsetDateTime.of(2023, 1, 1, 0, 30, 0, 0, ZoneOffset.UTC), ZoneId.of("America/Los_Angeles"), YearMonth.of(2022, 12)), Arguments.of("Leap‑year date, same offset (Europe/Paris) – no change", OffsetDateTime.of(2024, 2, 29, 12, 0, 0, 0, ZoneOffset.ofHours(2)), ZoneId.of("Europe/Paris"), YearMonth.of(2024, 2)));
        }
    }

    @Nested
    @DisplayName("Null and Invalid Inputs")
    class NullAndInvalidInputs {

        @Test
        @DisplayName("Source object is null → NullPointerException")
        void nullSourceThrows() {
            Converter converter = createConverter(ZoneId.of("UTC"));
            assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toYearMonth(null, converter));
        }

        @Test
        @DisplayName("Converter argument is null → NullPointerException")
        void nullConverterThrows() {
            OffsetDateTime source = OffsetDateTime.of(2023, 5, 15, 10, 30, 0, 0, ZoneOffset.UTC);
            assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toYearMonth(source, null));
        }

        @Test
        @DisplayName("Wrong source type (LocalDate) → ClassCastException")
        void wrongSourceTypeThrows() {
            // The method expects an OffsetDateTime; we deliberately pass a LocalDate.
            Object wrongSource = java.time.LocalDate.of(2023, 5, 15);
            Converter converter = createConverter(ZoneId.of("UTC"));
            assertThrows(ClassCastException.class, () -> OffsetDateTimeConversions.toYearMonth(wrongSource, converter));
        }
    }

    @Nested
    @DisplayName("Month Boundary Forward")
    class MonthBoundaryForward {

        @Test
        void endOfDecemberToTokyoRollsToNextYear() {
            OffsetDateTime source = OffsetDateTime.of(2023, 12, 31, 23, 30, 0, 0, ZoneOffset.UTC);
            // UTC+9
            Converter converter = createConverter(ZoneId.of("Asia/Tokyo"));
            YearMonth result = OffsetDateTimeConversions.toYearMonth(source, converter);
            assertEquals(YearMonth.of(2024, 1), result, "Converting a UTC instant at the very end of December to a +09:00 zone should roll to January of the next year.");
        }
    }

    @Nested
    @DisplayName("Year Boundary Backward")
    class YearBoundaryBackward {

        @Test
        void plus14HoursToMinus12HoursCrossesYearBoundary() {
            OffsetDateTime source = OffsetDateTime.of(2023, 1, 1, 0, 0, 0, 0, ZoneOffset.ofHours(14));
            // Etc/GMT+12 is actually UTC‑12 (negative offset)
            Converter converter = createConverter(ZoneId.of("Etc/GMT+12"));
            YearMonth result = OffsetDateTimeConversions.toYearMonth(source, converter);
            assertEquals(YearMonth.of(2022, 12), result, "A +14 hour offset shifted to a -12 hour zone moves the instant back across the year boundary.");
        }
    }

    @Nested
    @DisplayName("Extreme Offset Shift Across Month")
    class ExtremeOffsetShiftAcrossMonth {

        @Test
        void negative12HoursToPlus14HoursCrossesIntoNextMonth() {
            OffsetDateTime source = OffsetDateTime.of(2023, 1, 31, 23, 0, 0, 0, ZoneOffset.ofHours(-12));
            // UTC+14
            Converter converter = createConverter(ZoneId.of("Pacific/Kiritimati"));
            YearMonth result = OffsetDateTimeConversions.toYearMonth(source, converter);
            assertEquals(YearMonth.of(2023, 2), result, "Adding 26 hours (‑12 → +14) moves the date from Jan 31 to Feb 2, yielding February 2023.");
        }
    }

    @Nested
    @DisplayName("Custom Offset Zone (Half‑Hour)")
    class CustomHalfHourOffset {

        @Test
        void utcToPlus0530CrossesMonthBoundary() {
            OffsetDateTime source = OffsetDateTime.of(2023, 3, 31, 22, 0, 0, 0, ZoneOffset.UTC);
            ZoneId target = ZoneId.ofOffset("UTC", ZoneOffset.ofHoursMinutes(5, 30));
            Converter converter = createConverter(target);
            YearMonth result = OffsetDateTimeConversions.toYearMonth(source, converter);
            assertEquals(YearMonth.of(2023, 4), result, "Converting a UTC instant to a +05:30 offset pushes the local date into the next month (April).");
        }
    }

    @Nested
    @DisplayName("DST Transition Effect")
    class DstTransitionEffect {

        @Test
        void springForwardGapInUSDoesNotChangeMonth() {
            // 2023‑03‑12 02:30 with offset -08:00 (standard time) – this time does not exist in America/New_York,
            // but OffsetDateTime stores the instant, and the conversion will resolve to 03:30‑04:00.
            OffsetDateTime source = OffsetDateTime.of(2023, 3, 12, 2, 30, 0, 0, ZoneOffset.ofHours(-8));
            Converter converter = createConverter(ZoneId.of("America/New_York"));
            YearMonth result = OffsetDateTimeConversions.toYearMonth(source, converter);
            assertEquals(YearMonth.of(2023, 3), result, "DST spring‑forward gap conversion stays within March.");
        }
    }

    /**
     * Helper that creates a mock {@link Converter} whose {@link ConverterOptions}
     * returns the supplied {@link ZoneId}.  This mirrors the behaviour of the
     * original {@code TestConverter} stub without needing concrete
     * implementations of the library’s abstract types.
     */
    private static Converter createConverter(ZoneId zoneId) {
        Converter converter = mock(Converter.class);
        ConverterOptions options = mock(ConverterOptions.class);
        when(converter.getOptions()).thenReturn(options);
        when(options.getZoneId()).thenReturn(zoneId);
        return converter;
    }

    /**
     * Verify that the conversion respects the {@link ConverterOptions#getZoneId()}
     * by converting an {@link OffsetDateTime} whose instant falls on a different
     * calendar day when expressed in the target zone.
     */
    @Test
    void toYearMonth_respectsConverterZoneId() {
        // given: an OffsetDateTime at UTC+14 on 2023‑12‑31 12:00
        OffsetDateTime source = OffsetDateTime.of(2023, 12, 31, 12, 0, 0, 0, ZoneOffset.ofHours(14));
        // Mock ConverterOptions to return UTC as the target zone
        ConverterOptions options = mock(ConverterOptions.class);
        when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        // Mock Converter to return the mocked options
        Converter converter = mock(Converter.class);
        when(converter.getOptions()).thenReturn(options);
        // when
        YearMonth result = OffsetDateTimeConversions.toYearMonth(source, converter);
        // then: the instant is 2023‑12‑30 22:00 UTC → YearMonth 2023‑12
        assertEquals(YearMonth.of(2023, 12), result);
    }

    /**
     * Verify that when the converter's zone matches the offset of the source
     * {@link OffsetDateTime}, the resulting {@link YearMonth} corresponds to the
     * original calendar month.
     */
    @Test
    void toYearMonth_sameZoneNoDateShift() {
        // given: an OffsetDateTime at UTC+14 on 2023‑12‑31 12:00
        OffsetDateTime source = OffsetDateTime.of(2023, 12, 31, 12, 0, 0, 0, ZoneOffset.ofHours(14));
        // Mock ConverterOptions to return the same offset as the source
        ConverterOptions options = mock(ConverterOptions.class);
        when(options.getZoneId()).thenReturn(ZoneId.ofOffset("UTC", ZoneOffset.ofHours(14)));
        // Mock Converter to return the mocked options
        Converter converter = mock(Converter.class);
        when(converter.getOptions()).thenReturn(options);
        // when
        YearMonth result = OffsetDateTimeConversions.toYearMonth(source, converter);
        // then: no day shift, still December 2023
        assertEquals(YearMonth.of(2023, 12), result);
    }
}