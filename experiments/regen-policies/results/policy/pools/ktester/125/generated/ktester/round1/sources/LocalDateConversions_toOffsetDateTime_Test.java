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
import java.util.stream.Stream;
import java.util.Date;

@ExtendWith(MockitoExtension.class)
class LocalDateConversions_toOffsetDateTime_Test {

    @Mock
    private Converter mockConverter;

    @Mock
    private ConverterOptions mockOptions;

    /**
     * Simple {@link TimeZone} implementation that always returns a fixed offset.
     */
    private static final class FixedOffsetTimeZone extends TimeZone {

        private final ZoneOffset offset;

        FixedOffsetTimeZone(ZoneOffset offset) {
            this.offset = offset;
        }

        @Override
        public int getOffset(long date) {
            // offset in milliseconds
            return (int) (offset.getTotalSeconds() * 1000L);
        }

        // The abstract method introduced in newer JDKs must be implemented.
        @Override
        public int getOffset(int era, int year, int month, int day, int dayOfWeek, int milliseconds) {
            // We ignore the detailed fields because this TimeZone has a fixed offset.
            return (int) (offset.getTotalSeconds() * 1000L);
        }

        @Override
        public void setRawOffset(int offsetMillis) {
            throw new UnsupportedOperationException();
        }

        @Override
        public int getRawOffset() {
            return (int) (offset.getTotalSeconds() * 1000L);
        }

        @Override
        public String getID() {
            return "FixedOffset:" + offset;
        }

        @Override
        public TimeZone clone() {
            return new FixedOffsetTimeZone(offset);
        }

        // ----- Additional abstract methods required by TimeZone -----
        @Override
        public boolean inDaylightTime(Date date) {
            // This fixed zone never observes daylight saving time.
            return false;
        }

        @Override
        public boolean useDaylightTime() {
            // No daylight saving time support.
            return false;
        }

        @Override
        public int getDSTSavings() {
            // No DST savings.
            return 0;
        }
    }

    /**
     * Creates a {@link Converter} mock that returns a {@link ConverterOptions}
     * mock whose {@code getTimeZone()} returns the supplied {@code tz}.
     */
    private static Converter converterWith(TimeZone tz) {
        Converter conv = mock(Converter.class);
        ConverterOptions opt = mock(ConverterOptions.class);
        when(conv.getOptions()).thenReturn(opt);
        when(opt.getTimeZone()).thenReturn(tz);
        return conv;
    }

    /**
     * Returns a {@link Converter} mock whose {@code getOptions()} returns {@code null}.
     */
    private static Converter converterWithNullOptions() {
        Converter conv = mock(Converter.class);
        when(conv.getOptions()).thenReturn(null);
        return conv;
    }

    /**
     * Returns a {@link Converter} mock whose {@code getOptions()} returns a mock
     * that yields a {@code null} {@link TimeZone}.
     */
    private static Converter converterWithNullTimeZone() {
        Converter conv = mock(Converter.class);
        ConverterOptions opt = mock(ConverterOptions.class);
        when(conv.getOptions()).thenReturn(opt);
        when(opt.getTimeZone()).thenReturn(null);
        return conv;
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> successfulCases() {
        return Stream.of(// Standard UTC conversion
        org.junit.jupiter.params.provider.Arguments.of(LocalDate.of(2023, 5, 10), TimeZone.getTimeZone("UTC"), OffsetDateTime.of(2023, 5, 10, 0, 0, 0, 0, ZoneOffset.UTC), "Standard conversion with UTC time‑zone"), // America/New_York on 2023‑12‑25 (standard offset –05:00)
        org.junit.jupiter.params.provider.Arguments.of(LocalDate.of(2023, 12, 25), new FixedOffsetTimeZone(ZoneOffset.ofHours(-5)), OffsetDateTime.of(2023, 12, 25, 0, 0, 0, 0, ZoneOffset.ofHours(-5)), "Conversion with America/New_York (‑05:00) offset"), // Asia/Kolkata (+05:30)
        org.junit.jupiter.params.provider.Arguments.of(LocalDate.of(2024, 3, 10), new FixedOffsetTimeZone(ZoneOffset.ofHoursMinutes(5, 30)), OffsetDateTime.of(2024, 3, 10, 0, 0, 0, 0, ZoneOffset.ofHoursMinutes(5, 30)), "Conversion with Asia/Kolkata (+05:30) offset"), // Leap‑day UTC
        org.junit.jupiter.params.provider.Arguments.of(LocalDate.of(2020, 2, 29), TimeZone.getTimeZone("UTC"), OffsetDateTime.of(2020, 2, 29, 0, 0, 0, 0, ZoneOffset.UTC), "Leap‑day conversion with UTC"), // Custom +02:45 offset
        org.junit.jupiter.params.provider.Arguments.of(LocalDate.of(2023, 7, 1), new FixedOffsetTimeZone(ZoneOffset.ofHoursMinutes(2, 45)), OffsetDateTime.of(2023, 7, 1, 0, 0, 0, 0, ZoneOffset.ofHoursMinutes(2, 45)), "Custom TimeZone with +02:45 offset"), // Custom –03:15 offset
        org.junit.jupiter.params.provider.Arguments.of(LocalDate.of(2023, 7, 1), new FixedOffsetTimeZone(ZoneOffset.ofHoursMinutes(-3, -15)), OffsetDateTime.of(2023, 7, 1, 0, 0, 0, 0, ZoneOffset.ofHoursMinutes(-3, -15)), "Custom TimeZone with –03:15 offset"));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> exceptionCases() {
        return Stream.of(// Null TimeZone in options → NPE when getOffset is called
        org.junit.jupiter.params.provider.Arguments.of(LocalDate.of(2022, 1, 1), converterWithNullTimeZone(), NullPointerException.class, "Null TimeZone should cause NullPointerException"), // Null 'from' argument → NPE on cast to LocalDate
        org.junit.jupiter.params.provider.Arguments.of(null, converterWith(TimeZone.getTimeZone("UTC")), NullPointerException.class, "`from` is null"), // Wrong type for 'from' → ClassCastException
        org.junit.jupiter.params.provider.Arguments.of("2023-01-01", converterWith(TimeZone.getTimeZone("UTC")), ClassCastException.class, "`from` is a String, not a LocalDate"), // Null converter argument → NPE on converter.getOptions()
        org.junit.jupiter.params.provider.Arguments.of(LocalDate.of(2023, 1, 1), null, NullPointerException.class, "Null converter argument"), // Converter with null options → NPE when options.getTimeZone()
        org.junit.jupiter.params.provider.Arguments.of(LocalDate.of(2023, 1, 1), converterWithNullOptions(), NullPointerException.class, "Converter returns null options"), // Offset +20 hours exceeds ZoneOffset limits → DateTimeException
        org.junit.jupiter.params.provider.Arguments.of(LocalDate.of(2023, 1, 1), new FixedOffsetTimeZone(ZoneOffset.ofHours(20)), DateTimeException.class, "Offset +20 hours exceeds allowed range"));
    }

    @Test
    void toOffsetDateTime_usesUtcTimeZone() {
        // GIVEN
        LocalDate input = LocalDate.of(2023, 3, 15);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));
        // WHEN
        OffsetDateTime result = LocalDateConversions.toOffsetDateTime(input, mockConverter);
        // THEN
        assertEquals(input, result.toLocalDate(), "Date part should match the supplied LocalDate");
        assertEquals(LocalTime.MIDNIGHT, result.toLocalTime(), "Time part should be midnight");
        assertEquals(ZoneOffset.UTC, result.getOffset(), "Offset should be UTC (0)");
    }

    @Test
    void toOffsetDateTime_usesCustomTimeZone() {
        // GIVEN
        LocalDate input = LocalDate.of(2022, 12, 31);
        // GMT+02:00 has a fixed offset of +02:00 irrespective of DST rules.
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getTimeZone()).thenReturn(tz);
        // WHEN
        OffsetDateTime result = LocalDateConversions.toOffsetDateTime(input, mockConverter);
        // THEN
        assertEquals(input, result.toLocalDate(), "Date part should match the supplied LocalDate");
        assertEquals(LocalTime.MIDNIGHT, result.toLocalTime(), "Time part should be midnight");
        assertEquals(ZoneOffset.ofHours(2), result.getOffset(), "Offset should correspond to GMT+02:00");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("successfulCases")
    void toOffsetDateTime_successful(LocalDate input, TimeZone tz, OffsetDateTime expected, String description) {
        // GIVEN
        Converter conv = converterWith(tz);
        // WHEN
        OffsetDateTime result = LocalDateConversions.toOffsetDateTime(input, conv);
        // THEN
        assertEquals(expected, result, description);
        assertEquals(input, result.toLocalDate(), "Date part must match the supplied LocalDate");
        assertEquals(LocalTime.MIDNIGHT, result.toLocalTime(), "Time part must be midnight");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("exceptionCases")
    void toOffsetDateTime_exceptions(Object from, Converter conv, Class<? extends Throwable> expectedException, String description) {
        // WHEN / THEN
        assertThrows(expectedException, () -> LocalDateConversions.toOffsetDateTime(from, conv), description);
    }
}
