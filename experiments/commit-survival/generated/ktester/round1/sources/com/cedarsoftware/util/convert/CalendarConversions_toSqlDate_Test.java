package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;
// The method returns java.util.Date, but java.sql.Date extends it
import java.sql.Date;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toSqlDate_Test {

    @Mock
    private Converter // Converter is not used by the method but required by signature
    mockConverter;

    /**
     * Provides a stream of valid Calendar instances together with the expected epoch millis.
     */
    private static Stream<Arguments> validCalendarProvider() {
        // Helper to create a GregorianCalendar with a specific zone and fields
        Calendar utc = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        utc.set(2023, Calendar.MARCH, 15, 12, 34, 56);
        utc.set(Calendar.MILLISECOND, 0);
        // 1678887296000
        long utcMillis = utc.getTimeInMillis();
        Calendar la = new GregorianCalendar(TimeZone.getTimeZone("America/Los_Angeles"));
        // 2023-03-15 04:34:56 in LA = 2023-03-15 12:34:56 UTC
        la.set(2023, Calendar.MARCH, 15, 4, 34, 56);
        la.set(Calendar.MILLISECOND, 0);
        // should be identical to utcMillis
        long laMillis = la.getTimeInMillis();
        Calendar epoch = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        epoch.set(1970, Calendar.JANUARY, 1, 0, 0, 0);
        epoch.set(Calendar.MILLISECOND, 0);
        // 0
        long epochMillis = epoch.getTimeInMillis();
        Calendar future = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        future.set(3000, Calendar.JANUARY, 1, 0, 0, 0);
        future.set(Calendar.MILLISECOND, 0);
        // 32503680000000L
        long futureMillis = future.getTimeInMillis();
        Calendar leap = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        leap.set(2020, Calendar.FEBRUARY, 29, 12, 0, 0);
        leap.set(Calendar.MILLISECOND, 0);
        // 1582987200000L
        long leapMillis = leap.getTimeInMillis();
        return Stream.of(Arguments.of("Standard UTC calendar", utc, utcMillis), Arguments.of("Non‑UTC zone (America/Los_Angeles) representing same instant", la, utcMillis), Arguments.of("Unix epoch start", epoch, epochMillis), Arguments.of("Far future date (year 3000)", future, futureMillis), Arguments.of("Leap‑year day", leap, leapMillis));
    }

    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(Arguments.of("Null 'from' argument should cause NullPointerException", null, NullPointerException.class), Arguments.of("Non‑Calendar object should cause ClassCastException", "not a calendar", ClassCastException.class));
    }

    @Test
    void toSqlDate_returnsDateWithSameInstantAsCalendar() {
        // GIVEN: a Calendar set to a known instant (UTC to avoid timezone side‑effects)
        Calendar calendar = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        calendar.set(2023, Calendar.JANUARY, 15, 10, 20, 30);
        calendar.set(Calendar.MILLISECOND, 123);
        long expectedMillis = calendar.getTimeInMillis();
        // WHEN: converting the Calendar to a java.util.Date via CalendarConversions
        Date result = CalendarConversions.toSqlDate(calendar, mockConverter);
        // THEN: the resulting Date has the exact same epoch millisecond value
        assertNotNull(result, "Resulting Date should not be null");
        assertEquals(expectedMillis, result.getTime(), "Date returned by toSqlDate should represent the same instant as the source Calendar");
    }

    @Test
    void toSqlDate_throwsClassCastExceptionWhenInputIsNotCalendar() {
        // GIVEN: an object that is not a Calendar
        Object notACalendar = new Object();
        // WHEN / THEN: invoking toSqlDate should throw a ClassCastException
        assertThrows(ClassCastException.class, () -> CalendarConversions.toSqlDate(notACalendar, mockConverter), "toSqlDate should throw ClassCastException when the source object is not a Calendar");
    }

    @Test
    void toSqlDate_ignoresConverterArgument() {
        // GIVEN: a valid Calendar and a mock Converter (the method should ignore it)
        Calendar calendar = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        calendar.set(2023, Calendar.MARCH, 15, 12, 34, 56);
        calendar.set(Calendar.MILLISECOND, 0);
        long expected = calendar.getTimeInMillis();
        // WHEN: invoking the method with the mock Converter
        Date result = CalendarConversions.toSqlDate(calendar, mockConverter);
        // THEN: result matches the expected epoch millis irrespective of the Converter
        assertNotNull(result);
        assertEquals(expected, result.getTime());
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("invalidInputProvider")
    void toSqlDate_invalidInputs_throwExpectedException(String description, Object from, Class<? extends Throwable> expectedException) {
        // WHEN / THEN
        assertThrows(expectedException, () -> CalendarConversions.toSqlDate(from, mockConverter), description);
    }

    @Test
    void toSqlDate_calendarGetTimeReturnsNull_throwsNullPointerException() {
        // GIVEN: a mock Calendar whose getTime() returns null
        Calendar mockCalendar = mock(Calendar.class);
        when(mockCalendar.getTime()).thenReturn(null);
        // WHEN / THEN: NullPointerException because the method dereferences the null Date
        assertThrows(NullPointerException.class, () -> CalendarConversions.toSqlDate(mockCalendar, mockConverter), "When Calendar.getTime() returns null, toSqlDate should throw NullPointerException");
    }
}
