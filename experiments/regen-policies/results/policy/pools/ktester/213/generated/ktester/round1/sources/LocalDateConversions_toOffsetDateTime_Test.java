package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.format.DateTimeParseException;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class LocalDateConversions_toOffsetDateTime_Test {

    /**
     * Simple {@link TimeZone} implementation that always returns a fixed raw offset.
     */
    private static final class FixedOffsetTimeZone extends TimeZone {

        // offset in milliseconds
        private final int offsetMillis;

        FixedOffsetTimeZone(int offsetMillis, String id) {
            this.offsetMillis = offsetMillis;
            setID(id);
        }

        @Override
        public int getOffset(long date) {
            return offsetMillis;
        }

        /**
         * This overload is required by {@link TimeZone}'s abstract API. It simply returns the
         * fixed offset regardless of the supplied calendar fields.
         */
        @Override
        public int getOffset(int era, int year, int month, int day, int dayOfWeek, int milliseconds) {
            return offsetMillis;
        }

        @Override
        public int getRawOffset() {
            return offsetMillis;
        }

        @Override
        public void setRawOffset(int offsetMillis) {
            throw new UnsupportedOperationException("FixedOffsetTimeZone is immutable");
        }

        @Override
        public boolean useDaylightTime() {
            return false;
        }

        @Override
        public boolean inDaylightTime(java.util.Date date) {
            return false;
        }

        @Override
        public Object clone() {
            return new FixedOffsetTimeZone(offsetMillis, getID());
        }
    }

    /**
     * Creates a mock {@link Converter} that returns a {@link ConverterOptions}
     * whose {@code getTimeZone()} method returns the supplied {@link TimeZone}.
     */
    private static Converter mockConverter(TimeZone tz) {
        ConverterOptions options = mock(ConverterOptions.class);
        when(options.getTimeZone()).thenReturn(tz);
        Converter converter = mock(Converter.class);
        when(converter.getOptions()).thenReturn(options);
        return converter;
    }

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// UTC – offset +00:00
        Arguments.of(LocalDate.of(2023, 5, 10), new FixedOffsetTimeZone(0, "UTC"), "2023-05-10T00:00Z", "Converts a LocalDate to OffsetDateTime at midnight using UTC time‑zone."), // America/Los_Angeles – offset -08:00 (standard time)
        Arguments.of(LocalDate.of(2023, 12, 25), new FixedOffsetTimeZone(-8 * 3600 * 1000, "America/Los_Angeles"), "2023-12-25T00:00-08:00", "Converts a LocalDate to OffsetDateTime using Pacific Standard Time (UTC‑08:00)."), // Europe/Paris – offset +01:00 (standard time)
        Arguments.of(LocalDate.of(2024, 3, 30), new FixedOffsetTimeZone(+1 * 3600 * 1000, "Europe/Paris"), "2024-03-30T00:00+01:00", "Converts a LocalDate to OffsetDateTime using CET (UTC+01:00)."), // Europe/Paris – offset +02:00 (daylight saving)
        Arguments.of(LocalDate.of(2024, 7, 15), new FixedOffsetTimeZone(+2 * 3600 * 1000, "Europe/Paris"), "2024-07-15T00:00+02:00", "Converts a LocalDate to OffsetDateTime using CEST (UTC+02:00)."));
    }

    private static Stream<Arguments> halfHourOffsetProvider() {
        return Stream.of(// Asia/Kolkata – +05:30
        Arguments.of(LocalDate.of(2023, 5, 10), new FixedOffsetTimeZone((5 * 3600 + 30 * 60) * 1000, "Asia/Kolkata"), "2023-05-10T00:00+05:30", "India Standard Time (+05:30)"), // America/St_Johns – -03:30
        Arguments.of(LocalDate.of(2023, 5, 10), new FixedOffsetTimeZone((-3 * 3600 - 30 * 60) * 1000, "America/St_Johns"), "2023-05-10T00:00-03:30", "Newfoundland Standard Time (-03:30)"), // Pacific/Chatham – +12:45
        Arguments.of(LocalDate.of(2023, 5, 10), new FixedOffsetTimeZone((12 * 3600 + 45 * 60) * 1000, "Pacific/Chatham"), "2023-05-10T00:00+12:45", "Chatham Islands (+12:45)"));
    }

    /**
     * Verify that {@code LocalDateConversions.toOffsetDateTime} returns an {@link OffsetDateTime}
     * at midnight using the offset supplied by the {@link Converter}'s {@link ConverterOptions}
     * time‑zone.
     */
    @Test
    void toOffsetDateTime_usesUtcOffset() {
        // given
        LocalDate date = LocalDate.of(2021, 12, 25);
        TimeZone utc = TimeZone.getTimeZone("UTC");
        ConverterOptions options = mock(ConverterOptions.class);
        when(options.getTimeZone()).thenReturn(utc);
        Converter converter = mock(Converter.class);
        when(converter.getOptions()).thenReturn(options);
        // when
        OffsetDateTime result = LocalDateConversions.toOffsetDateTime(date, converter);
        // then
        OffsetDateTime expected = OffsetDateTime.of(date, LocalTime.MIDNIGHT, ZoneOffset.UTC);
        assertEquals(expected, result, "OffsetDateTime should be midnight UTC for UTC time‑zone");
    }

    /**
     * Verify that the method correctly calculates the offset for a non‑UTC zone.
     * The expected offset is derived with the same logic used inside the method
     * (current system time → TimeZone offset → ZoneOffset).
     */
    @Test
    void toOffsetDateTime_usesNonUtcOffset() {
        // given
        LocalDate date = LocalDate.of(2022, 7, 4);
        TimeZone ny = TimeZone.getTimeZone("America/New_York");
        ConverterOptions options = mock(ConverterOptions.class);
        when(options.getTimeZone()).thenReturn(ny);
        Converter converter = mock(Converter.class);
        when(converter.getOptions()).thenReturn(options);
        // when
        OffsetDateTime result = LocalDateConversions.toOffsetDateTime(date, converter);
        // then
        int totalSeconds = ny.getOffset(System.currentTimeMillis()) / 1000;
        ZoneOffset expectedOffset = ZoneOffset.ofTotalSeconds(totalSeconds);
        OffsetDateTime expected = OffsetDateTime.of(date, LocalTime.MIDNIGHT, expectedOffset);
        assertEquals(expected, result, "OffsetDateTime should reflect the New York time‑zone offset at the current moment");
    }

    /**
     * Ensure that a {@code ClassCastException} is thrown when the supplied object
     * is not a {@link LocalDate}. This mirrors the behaviour of the production code,
     * which performs an unchecked cast.
     */
    @Test
    void toOffsetDateTime_invalidSourceThrowsClassCastException() {
        // given
        Object notALocalDate = "2022-01-01";
        // The converter is not used because the cast fails first; no stubbing required.
        Converter converter = mock(Converter.class);
        // when / then
        assertThrows(ClassCastException.class, () -> LocalDateConversions.toOffsetDateTime(notALocalDate, converter), "A non‑LocalDate source should cause a ClassCastException");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("validConversionProvider")
    void toOffsetDateTime_validConversions(LocalDate from, TimeZone tz, String expectedIso, String description) {
        // given
        Converter converter = mockConverter(tz);
        // when
        OffsetDateTime result = LocalDateConversions.toOffsetDateTime(from, converter);
        // then
        OffsetDateTime expected = OffsetDateTime.parse(expectedIso);
        assertEquals(expected, result, "Resulting OffsetDateTime does not match expected value");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("halfHourOffsetProvider")
    void toOffsetDateTime_halfHourOffsets(LocalDate from, TimeZone tz, String expectedIso, String description) {
        // given
        Converter converter = mockConverter(tz);
        // when
        OffsetDateTime result = LocalDateConversions.toOffsetDateTime(from, converter);
        // then
        OffsetDateTime expected = OffsetDateTime.parse(expectedIso);
        assertEquals(expected, result, "Half‑hour/quarter‑hour offset handling failed");
    }

    @Test
    void toOffsetDateTime_edgeDate_min() {
        // given
        // -999999999-01-01
        LocalDate min = LocalDate.MIN;
        Converter converter = mockConverter(TimeZone.getTimeZone("UTC"));
        // when
        OffsetDateTime result = LocalDateConversions.toOffsetDateTime(min, converter);
        // then
        OffsetDateTime expected = OffsetDateTime.parse("-999999999-01-01T00:00Z");
        assertEquals(expected, result, "Minimum LocalDate conversion failed");
    }

    @Test
    void toOffsetDateTime_edgeDate_max() {
        // given
        // +999999999-12-31
        LocalDate max = LocalDate.MAX;
        Converter converter = mockConverter(TimeZone.getTimeZone("UTC"));
        // when
        OffsetDateTime result = LocalDateConversions.toOffsetDateTime(max, converter);
        // then
        OffsetDateTime expected = OffsetDateTime.parse("+999999999-12-31T00:00Z");
        assertEquals(expected, result, "Maximum LocalDate conversion failed");
    }

    @Test
    void toOffsetDateTime_nullFrom_throwsNullPointerException() {
        // given
        Converter converter = mockConverter(TimeZone.getTimeZone("UTC"));
        // when / then
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toOffsetDateTime(null, converter), "Null 'from' should cause NullPointerException");
    }

    @Test
    void toOffsetDateTime_invalidSource_throwsClassCastException() {
        // given
        // no stubbing needed
        Converter converter = mock(Converter.class);
        Object notALocalDate = "2023-05-10";
        // when / then
        assertThrows(ClassCastException.class, () -> LocalDateConversions.toOffsetDateTime(notALocalDate, converter), "Non‑LocalDate source should cause ClassCastException");
    }

    @Test
    void toOffsetDateTime_nullConverter_throwsNullPointerException() {
        // given
        LocalDate date = LocalDate.of(2023, 5, 10);
        // when / then
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toOffsetDateTime(date, null), "Null converter should cause NullPointerException");
    }

    @Test
    void toOffsetDateTime_nullOptions_throwsNullPointerException() {
        // given
        LocalDate date = LocalDate.of(2023, 5, 10);
        Converter converter = mock(Converter.class);
        when(converter.getOptions()).thenReturn(null);
        // when / then
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toOffsetDateTime(date, converter), "Null options should cause NullPointerException");
    }

    @Test
    void toOffsetDateTime_nullTimeZone_throwsNullPointerException() {
        // given
        LocalDate date = LocalDate.of(2023, 5, 10);
        ConverterOptions options = mock(ConverterOptions.class);
        when(options.getTimeZone()).thenReturn(null);
        Converter converter = mock(Converter.class);
        when(converter.getOptions()).thenReturn(options);
        // when / then
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toOffsetDateTime(date, converter), "Null TimeZone should cause NullPointerException");
    }

    @Test
    void toOffsetDateTime_offsetBeyondMaximum_throwsDateTimeException() {
        // +20 hours -> 72000 seconds, exceeds ZoneOffset's ±18h limit (64800 seconds)
        TimeZone tz = new FixedOffsetTimeZone(20 * 3600 * 1000, "Fixed+20h");
        Converter converter = mockConverter(tz);
        LocalDate date = LocalDate.of(2023, 1, 1);
        // when / then
        assertThrows(DateTimeException.class, () -> LocalDateConversions.toOffsetDateTime(date, converter), "Offset +20h should trigger DateTimeException");
    }

    @Test
    void toOffsetDateTime_offsetBeyondMinimum_throwsDateTimeException() {
        // -20 hours -> -72000 seconds
        TimeZone tz = new FixedOffsetTimeZone(-20 * 3600 * 1000, "Fixed-20h");
        Converter converter = mockConverter(tz);
        LocalDate date = LocalDate.of(2023, 1, 1);
        // when / then
        assertThrows(DateTimeException.class, () -> LocalDateConversions.toOffsetDateTime(date, converter), "Offset -20h should trigger DateTimeException");
    }
}
