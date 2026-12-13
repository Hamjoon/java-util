package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.format.DateTimeParseException;
import java.util.stream.Stream;
import com.cedarsoftware.util.DateUtilities;

@ExtendWith(MockitoExtension.class)
class StringConversions_toMonthDay_Test {

    /**
     * Helper holder for parameterized test data.
     */
    private static class ExceptionScenario {

        final Object from;

        final Converter converter;

        final Class<? extends Throwable> expectedException;

        final String description;

        ExceptionScenario(Object from, Converter converter, Class<? extends Throwable> expectedException, String description) {
            this.from = from;
            this.converter = converter;
            this.expectedException = expectedException;
            this.description = description;
        }

        @Override
        public String toString() {
            return description + " → " + expectedException.getSimpleName();
        }
    }

    /**
     * Provides the combination of inputs that should result in a specific exception.
     */
    private static Stream<ExceptionScenario> exceptionScenarios() {
        return Stream.of(// Null source object – MonthDay.parse(null) throws NPE
        new ExceptionScenario(null, mock(Converter.class), NullPointerException.class, "source object is null"), // Source is not a String – explicit cast triggers ClassCastException
        new ExceptionScenario(12345, mock(Converter.class), ClassCastException.class, "source object is not a String"), // Null converter – calling getOptions() on null throws NPE
        new ExceptionScenario("--12-25", null, NullPointerException.class, "converter argument is null"), // Pattern matches but month is invalid (13) – MonthDay.of throws DateTimeException
        new ExceptionScenario("13.01", mock(Converter.class), DateTimeException.class, "invalid month in pattern"), // Pattern matches but day is invalid for February – MonthDay.of throws DateTimeException
        new ExceptionScenario("2.30", mock(Converter.class), DateTimeException.class, "invalid day in pattern"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void parsesIsoMonthDayString() {
        // GIVEN
        // not used in this path
        Converter converter = mock(Converter.class);
        String isoString = "--12-25";
        // WHEN
        MonthDay result = StringConversions.toMonthDay(isoString, converter);
        // THEN
        assertEquals(MonthDay.of(12, 25), result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void parsesUsingPatternFallback() {
        // GIVEN
        // not used in this path
        Converter converter = mock(Converter.class);
        String patternString = "12.25";
        // WHEN
        MonthDay result = StringConversions.toMonthDay(patternString, converter);
        // THEN
        assertEquals(MonthDay.of(12, 25), result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void parsesUsingDateUtilitiesWhenPatternFails() {
        // GIVEN
        String dateString = "2023-12-25";
        Converter converter = mock(Converter.class);
        ConverterOptions options = mock(ConverterOptions.class);
        when(converter.getOptions()).thenReturn(options);
        ZoneId utc = ZoneId.of("UTC");
        when(options.getZoneId()).thenReturn(utc);
        ZonedDateTime zdt = ZonedDateTime.of(2023, 12, 25, 10, 30, 0, 0, utc);
        // Mock the static DateUtilities.parseDate(...) call
        try (MockedStatic<DateUtilities> mocked = Mockito.mockStatic(DateUtilities.class)) {
            mocked.when(() -> DateUtilities.parseDate(dateString, utc, true)).thenReturn(zdt);
            // WHEN
            MonthDay result = StringConversions.toMonthDay(dateString, converter);
            // THEN
            assertEquals(MonthDay.of(12, 25), result);
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void returnsNullWhenDateUtilitiesCannotParse() {
        // GIVEN
        String unparsable = "not-a-date";
        Converter converter = mock(Converter.class);
        ConverterOptions options = mock(ConverterOptions.class);
        when(converter.getOptions()).thenReturn(options);
        ZoneId utc = ZoneId.of("UTC");
        when(options.getZoneId()).thenReturn(utc);
        // Mock the static DateUtilities.parseDate(...) to return null
        try (MockedStatic<DateUtilities> mocked = Mockito.mockStatic(DateUtilities.class)) {
            mocked.when(() -> DateUtilities.parseDate(unparsable, utc, true)).thenReturn(null);
            // WHEN
            MonthDay result = StringConversions.toMonthDay(unparsable, converter);
            // THEN
            assertNull(result);
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void throwsExceptionWhenAllParsingStrategiesFail() {
        // GIVEN
        String badString = "???";
        Converter converter = mock(Converter.class);
        ConverterOptions options = mock(ConverterOptions.class);
        when(converter.getOptions()).thenReturn(options);
        ZoneId utc = ZoneId.of("UTC");
        when(options.getZoneId()).thenReturn(utc);
        // Mock DateUtilities.parseDate to throw an exception
        try (MockedStatic<DateUtilities> mocked = Mockito.mockStatic(DateUtilities.class)) {
            mocked.when(() -> DateUtilities.parseDate(badString, utc, true)).thenThrow(new RuntimeException("parse failure"));
            // WHEN / THEN
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toMonthDay(badString, converter));
            assertTrue(ex.getMessage().contains("Unable to extract Month-Day from string"));
        }
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("exceptionScenarios")
    void exceptionScenariosThrowExpectedException(ExceptionScenario scenario) {
        // GIVEN
        Object from = scenario.from;
        Converter converter = scenario.converter;
        // WHEN / THEN
        assertThrows(scenario.expectedException, () -> StringConversions.toMonthDay(from, converter), scenario.description);
    }
}