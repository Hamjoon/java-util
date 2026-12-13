package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toLong_Test {

    /**
     * Calendar instance used in the successful conversion test.
     */
    private java.util.Calendar calendar;

    /**
     * Expected epoch‑millis value of {@link #calendar}.
     */
    private long expectedMillis;

    /**
     * Mocked {@link Converter} – the method does not use it but a non‑null instance is required.
     */
    @Mock
    private Converter mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a deterministic Calendar (GregorianCalendar) set to a known instant.
        calendar = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"));
        // clear all fields
        calendar.clear();
        calendar.set(2023, java.util.Calendar.JANUARY, 15, 12, 30, 45);
        calendar.set(java.util.Calendar.MILLISECOND, 123);
        expectedMillis = calendar.getTimeInMillis();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the fields to help GC and avoid cross‑test contamination.
        calendar = null;
        expectedMillis = 0L;
    }

    /**
     * Provides a stream of arguments for {@link #toLong_validCalendars(Calendar, Long, String)}.
     *
     * Each argument contains:
     * <ul>
     *   <li>a {@link Calendar} instance configured as described in the JSON test case,</li>
     *   <li>the expected epoch‑millis value, and</li>
     *   <li>a description used as the display name of the parameterised test.</li>
     * </ul>
     */
    private static Stream<Arguments> validCalendarProvider() {
        // 2023‑01‑01T00:00:00Z
        Calendar c1 = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        c1.clear();
        c1.set(2023, Calendar.JANUARY, 1, 0, 0, 0);
        c1.set(Calendar.MILLISECOND, 0);
        long exp1 = 1672531200000L;
        // 1960‑01‑01T00:00:00Z (negative epoch)
        Calendar c2 = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        c2.clear();
        c2.set(1960, Calendar.JANUARY, 1, 0, 0, 0);
        c2.set(Calendar.MILLISECOND, 0);
        long exp2 = -315619200000L;
        // Calendar with internal time set to Long.MAX_VALUE
        Calendar c3 = new GregorianCalendar();
        c3.setTimeInMillis(Long.MAX_VALUE);
        long exp3 = Long.MAX_VALUE;
        return Stream.of(Arguments.of(c1, exp1, "GregorianCalendar 2023‑01‑01T00:00:00Z"), Arguments.of(c2, exp2, "GregorianCalendar 1960‑01‑01T00:00:00Z"), Arguments.of(c3, exp3, "GregorianCalendar with timeInMillis = Long.MAX_VALUE"));
    }

    @Test
    void toLong_returnsCalendarTimeInMillis() {
        // GIVEN: a Calendar instance and a (mocked) Converter.
        // WHEN: the conversion method is invoked.
        Long result = CalendarConversions.toLong(calendar, mockConverter);
        // THEN: the result matches the Calendar's epoch‑millis.
        assertEquals(expectedMillis, result.longValue(), "The long value returned should equal the Calendar's time in milliseconds.");
    }

    @Test
    void toLong_nullSource_throwsNullPointerException() {
        // GIVEN: a null source object.
        // WHEN / THEN: a NullPointerException is thrown.
        assertThrows(NullPointerException.class, () -> CalendarConversions.toLong(null, mockConverter), "Calling toLong with a null source should throw NullPointerException.");
    }

    @Test
    void toLong_invalidSource_throwsClassCastException() {
        // GIVEN: an object that is not a Calendar (e.g., a java.util.Date).
        java.util.Date notACalendar = new java.util.Date();
        // WHEN / THEN: a ClassCastException is thrown.
        assertThrows(ClassCastException.class, () -> CalendarConversions.toLong(notACalendar, mockConverter), "Calling toLong with a non‑Calendar source should throw ClassCastException.");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("validCalendarProvider")
    void toLong_validCalendars(Calendar from, Long expected, String description) {
        // GIVEN: a Calendar instance (parameterised) and a null Converter (method ignores it).
        // WHEN: the conversion method is invoked.
        Long result = CalendarConversions.toLong(from, null);
        // THEN: the result equals the expected epoch‑millis.
        assertEquals(expected.longValue(), result.longValue(), () -> "Expected epoch millis for case: " + description);
    }

    @Test
    void toLong_nullConverter_isIgnored() {
        // GIVEN: a Calendar set to 2022‑12‑31T23:59:59Z and a null Converter.
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.clear();
        cal.set(2022, Calendar.DECEMBER, 31, 23, 59, 59);
        cal.set(Calendar.MILLISECOND, 0);
        long expected = 1672531199000L;
        // WHEN: the conversion method is invoked with a null Converter.
        Long result = CalendarConversions.toLong(cal, null);
        // THEN: the conversion succeeds and matches the expected epoch millis.
        assertEquals(expected, result.longValue(), "Passing a null Converter should not affect the conversion result.");
    }

    @Test
    void toLong_calendarGetTimeReturnsNull_throwsNullPointerException() {
        // GIVEN: a Calendar mock whose getTime() returns null.
        Calendar brokenCalendar = mock(Calendar.class);
        when(brokenCalendar.getTime()).thenReturn(null);
        // WHEN / THEN: invoking toLong results in a NullPointerException because getTime() returns null.
        assertThrows(NullPointerException.class, () -> CalendarConversions.toLong(brokenCalendar, null), "If Calendar#getTime() returns null, toLong should throw NullPointerException.");
    }
}
