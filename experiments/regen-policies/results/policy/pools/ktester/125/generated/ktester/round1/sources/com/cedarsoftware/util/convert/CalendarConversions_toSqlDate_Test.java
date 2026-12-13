package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toSqlDate_Test {

    @Mock
    private Converter // not used by the method but required by signature
    converter;

    /**
     * Minimal stub implementation of {@link Converter}. The real {@code Converter}
     * API is not required for these tests because {@code toSqlDate} never uses it.
     */
//     static class DummyConverter extends Converter {
        // No behaviour needed for the current test suite.
    }

    /**
     * Supplies the test data for {@link #toSqlDate_validCalendars}.
     */
    static Stream<Arguments> validCalendarProvider() {
        // 1. Unix epoch (1970‑01‑01T00:00:00Z) in UTC
        Calendar utcEpoch = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        utcEpoch.setTimeInMillis(0L);
        // 2. 2020‑02‑29 12:34:56.789 in UTC
        Calendar utcLeap = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        utcLeap.set(2020, Calendar.FEBRUARY, 29, 12, 34, 56);
        utcLeap.set(Calendar.MILLISECOND, 789);
        long utcLeapExpected = 1582979696789L;
        // 3. Same wall‑clock as above but in GMT+05:30 (should be 5.5 h earlier in epoch)
        Calendar offset = new GregorianCalendar(TimeZone.getTimeZone("GMT+05:30"));
        offset.set(2020, Calendar.FEBRUARY, 29, 12, 34, 56);
        offset.set(Calendar.MILLISECOND, 789);
        // 5.5 h = 19 800 000 ms earlier
        long offsetExpected = 1582959896789L;
        // 4. 1960‑01‑01 00:00:00.000 UTC (pre‑epoch)
        Calendar utcPreEpoch = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        utcPreEpoch.set(1960, Calendar.JANUARY, 1, 0, 0, 0);
        utcPreEpoch.set(Calendar.MILLISECOND, 0);
        long preEpochExpected = -315619200000L;
        // 5. Current system time, default timezone, with a dummy (mock) converter
        Calendar now = new GregorianCalendar();
        now.setTimeInMillis(System.currentTimeMillis());
        long nowExpected = now.getTimeInMillis();
        Converter mockConverter = Mockito.mock(Converter.class);
        return Stream.of(arguments(utcEpoch, 0L, null, "Unix epoch in UTC should yield Date with epoch 0"), arguments(utcLeap, utcLeapExpected, null, "Leap‑year date in UTC should retain the exact epoch millis"), arguments(offset, offsetExpected, null, "Same wall‑clock in GMT+05:30 should be 5.5 h earlier than UTC"), arguments(utcPreEpoch, preEpochExpected, null, "Date before 1970 should produce a negative epoch value"), arguments(now, nowExpected, mockConverter, "Current instant with a non‑null Converter should match Calendar's millis"));
    }

    /**
     * Supplies the test data for {@link #toSqlDate_exceptionScenarios}.
     */
    static Stream<Arguments> exceptionScenarioProvider() {
        return Stream.of(arguments(null, null, NullPointerException.class, "null 'from' with null converter should cause NPE"), arguments(null, Mockito.mock(Converter.class), NullPointerException.class, "null 'from' with non‑null converter should still cause NPE"), arguments("2021-01-01", null, ClassCastException.class, "String argument should trigger ClassCastException"), arguments(12345, null, ClassCastException.class, "Integer argument should trigger ClassCastException"), arguments(new Object(), null, ClassCastException.class, "Generic Object argument should trigger ClassCastException"));
    }

    @Test
    void toSqlDate_convertsCalendarToDate() {
        // Arrange: a known epoch millisecond value
        // 2021‑06‑01T00:00:00Z
        long epochMillis = 1_622_505_600_000L;
        Calendar calendar = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        calendar.setTimeInMillis(epochMillis);
        // Act
        Date result = CalendarConversions.toSqlDate(calendar, converter);
        // Assert
        assertNotNull(result, "Resulting Date should not be null");
        assertEquals(epochMillis, result.getTime(), "The Date returned should represent the same instant as the Calendar");
    }

    @Test
    void toSqlDate_nullArgumentThrowsClassCastException() {
        assertThrows(ClassCastException.class, () -> CalendarConversions.toSqlDate(null, converter), "Passing null should result in a ClassCastException because of the cast to Calendar");
    }

    @Test
    void toSqlDate_nonCalendarArgumentThrowsClassCastException() {
        Object notACalendar = "I am not a Calendar";
        assertThrows(ClassCastException.class, () -> CalendarConversions.toSqlDate(notACalendar, converter), "Passing a non‑Calendar object should result in a ClassCastException");
    }

    /**
     * Parameterised test that verifies a {@link Calendar} is correctly converted
     * to a {@link Date} with the same epoch milliseconds.
     */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("validCalendarProvider")
    void toSqlDate_validCalendars(Calendar calendar, Long expectedEpochMillis, Converter suppliedConverter, String description) {
        // Act
        Date result = CalendarConversions.toSqlDate(calendar, suppliedConverter);
        // Assert
        assertNotNull(result, "Resulting Date must not be null");
        assertEquals(expectedEpochMillis.longValue(), result.getTime(), description);
    }

    /**
     * Parameterised test that verifies the method throws the correct exception
     * for invalid inputs.
     */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("exceptionScenarioProvider")
    void toSqlDate_exceptionScenarios(Object from, Converter suppliedConverter, Class<? extends Throwable> expectedException, String description) {
        // Act & Assert
        assertThrows(expectedException, () -> CalendarConversions.toSqlDate(from, suppliedConverter), description);
    }
}