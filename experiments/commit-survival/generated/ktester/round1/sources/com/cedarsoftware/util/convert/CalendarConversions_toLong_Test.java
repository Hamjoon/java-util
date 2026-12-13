package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Calendar;
import java.util.GregorianCalendar;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.Mockito;
import java.util.TimeZone;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toLong_Test {

    /**
     * Mocked Converter – not used by the method under test.
     */
    @Mock
    Converter mockConverter;

    /**
     * Supplies all successful conversion scenarios.
     */
    private static Stream<Arguments> successCases() {
        // 1. Unix epoch (1970‑01‑01T00:00:00Z)
        Calendar utcEpoch = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        utcEpoch.setTimeInMillis(0L);
        // 2. 2022‑12‑31 23:59:59 UTC
        Calendar utc2022End = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        utc2022End.set(2022, Calendar.DECEMBER, 31, 23, 59, 59);
        utc2022End.set(Calendar.MILLISECOND, 0);
        long utc2022EndMillis = 1672531199000L;
        // 3. Same wall‑clock time in GMT+02:00 (2 hours ahead of UTC)
        Calendar plus2 = new GregorianCalendar(TimeZone.getTimeZone("GMT+02:00"));
        plus2.set(2022, Calendar.DECEMBER, 31, 23, 59, 59);
        plus2.set(Calendar.MILLISECOND, 0);
        // 2 h earlier than UTC
        long plus2Millis = 1672523999000L;
        // 4. Calendar with a mock converter (converter unused)
        Calendar mockConverterCal = new GregorianCalendar();
        mockConverterCal.setTimeInMillis(123456789L);
        // 5. One second before the Unix epoch (negative epoch)
        Calendar beforeEpoch = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        beforeEpoch.set(1969, Calendar.DECEMBER, 31, 23, 59, 59);
        beforeEpoch.set(Calendar.MILLISECOND, 0);
        long beforeEpochMillis = -1000L;
        // 6. 2021‑01‑01 00:00:00.123 UTC (millisecond precision)
        Calendar utc2021WithMs = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        utc2021WithMs.set(2021, Calendar.JANUARY, 1, 0, 0, 0);
        utc2021WithMs.set(Calendar.MILLISECOND, 123);
        long utc2021WithMsMillis = 1609459200123L;
        // 7. Same wall‑clock time in GMT‑05:00 (5 hours behind UTC)
        Calendar minus5 = new GregorianCalendar(TimeZone.getTimeZone("GMT-05:00"));
        minus5.set(2022, Calendar.DECEMBER, 31, 23, 59, 59);
        minus5.set(Calendar.MILLISECOND, 0);
        // 5 h later than UTC
        long minus5Millis = 1672549199000L;
        // 8. Leap‑day moment 2020‑02‑29 12:34:56.789 UTC
        Calendar leapDay = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        leapDay.set(2020, Calendar.FEBRUARY, 29, 12, 34, 56);
        leapDay.set(Calendar.MILLISECOND, 789);
        long leapDayMillis = 1582979696789L;
        // 9. Calendar created via Calendar.getInstance(UTC) with explicit epoch
        Calendar instanceUtc = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        instanceUtc.setTimeInMillis(1609459200123L);
        long instanceUtcMillis = 1609459200123L;
        // 10. Calendar set to Long.MAX_VALUE
        Calendar maxLongCal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        maxLongCal.setTimeInMillis(Long.MAX_VALUE);
        long maxLong = Long.MAX_VALUE;
        return Stream.of(arguments(utcEpoch, null, 0L, "Unix epoch (1970‑01‑01T00:00:00Z)"), arguments(utc2022End, null, utc2022EndMillis, "2022‑12‑31 23:59:59 UTC"), arguments(plus2, null, plus2Millis, "2022‑12‑31 23:59:59 GMT+02:00 (offset handling)"), arguments(mockConverterCal, Mockito.mock(Converter.class), 123456789L, "Mock converter does not affect result"), arguments(beforeEpoch, null, beforeEpochMillis, "One second before Unix epoch (negative value)"), arguments(utc2021WithMs, null, utc2021WithMsMillis, "2021‑01‑01 00:00:00.123 UTC (millisecond precision)"), arguments(minus5, null, minus5Millis, "2022‑12‑31 23:59:59 GMT‑05:00 (offset handling)"), arguments(leapDay, null, leapDayMillis, "Leap‑day 2020‑02‑29 12:34:56.789 UTC"), arguments(instanceUtc, null, instanceUtcMillis, "Calendar.getInstance(UTC) with explicit epoch"), arguments(maxLongCal, null, maxLong, "Calendar with internal time set to Long.MAX_VALUE"));
    }

    @Test
    void toLong_returnsMillisecondsFromCalendar() {
        // GIVEN: a Calendar set to a known epoch millisecond value.
        Calendar cal = new GregorianCalendar();
        // arbitrary epoch milli
        long expectedMillis = 1_600_000_000_000L;
        cal.setTimeInMillis(expectedMillis);
        // WHEN: the conversion method is invoked.
        Long result = CalendarConversions.toLong(cal, mockConverter);
        // THEN: the returned Long matches the Calendar's epoch milli.
        assertEquals(expectedMillis, result);
    }

    @Test
    void toLong_nullCalendar_throwsNullPointerException() {
        // GIVEN: a null Calendar reference.
        Calendar cal = null;
        // WHEN / THEN: a NullPointerException is thrown because the method
        // attempts to call getTime() on a null reference.
        assertThrows(NullPointerException.class, () -> CalendarConversions.toLong(cal, mockConverter));
    }

    @Test
    void toLong_nonCalendar_throwsClassCastException() {
        // GIVEN: an object that is not a Calendar.
        Object notACalendar = "not a calendar";
        // WHEN / THEN: ClassCastException is thrown due to the cast inside the method.
        assertThrows(ClassCastException.class, () -> CalendarConversions.toLong(notACalendar, mockConverter));
    }

    /* -------------------------------------------------------------
     *  Successful conversion cases – parameterized
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("successCases")
    void toLong_returnsExpectedMilliseconds(Calendar cal, Converter converter, Long expected, String description) {
        // WHEN: the conversion method is invoked.
        Long result = CalendarConversions.toLong(cal, converter);
        // THEN: the returned Long matches the expected epoch milliseconds.
        assertEquals(expected, result, description);
    }

    @Test
    void toLong_mockCalendar_getTimeReturnsNull_throwsNullPointerException() {
        // GIVEN: a mocked Calendar whose getTime() returns null.
        Calendar mockCal = Mockito.mock(Calendar.class);
        Mockito.when(mockCal.getTime()).thenReturn(null);
        // WHEN / THEN: NullPointerException is thrown when .getTime().getTime() is attempted.
        assertThrows(NullPointerException.class, () -> CalendarConversions.toLong(mockCal, null));
    }

    @Test
    void toLong_mockCalendar_getTimeThrowsException_propagatesException() {
        // GIVEN: a mocked Calendar whose getTime() throws IllegalStateException.
        Calendar mockCal = Mockito.mock(Calendar.class);
        Mockito.when(mockCal.getTime()).thenThrow(new IllegalStateException("bad"));
        // WHEN / THEN: the IllegalStateException propagates out of the method.
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> CalendarConversions.toLong(mockCal, null));
        assertEquals("bad", ex.getMessage());
    }
}
