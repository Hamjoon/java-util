package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.TimeZone;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toString_Test {

    private Converter converter;

    private MockedStatic<DateConversions> dateConversionsMock;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter itself is not exercised by CalendarConversions – it is just passed through.
        converter = mock(Converter.class);
        // Mock static methods of DateConversions so we can control the result or the exception thrown.
        dateConversionsMock = mockStatic(DateConversions.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Close the static mock to avoid leaking it into other tests
        dateConversionsMock.close();
    }

    @Test
    void testToStringDelegatesToDateConversions() {
        // GIVEN – a Calendar instance representing a known instant
        Calendar calendar = new GregorianCalendar(2020, Calendar.JANUARY, 1, 12, 30, 45);
        Date instant = calendar.getTime();
        // AND – a deterministic result from DateConversions.toString(...)
        String expectedString = "2020-01-01T12:30:45Z";
        dateConversionsMock.when(() -> DateConversions.toString(instant, converter)).thenReturn(expectedString);
        // WHEN – invoking CalendarConversions.toString(...)
        String actual = CalendarConversions.toString(calendar, converter);
        // THEN – the result should be the value supplied by the mocked DateConversions
        assertEquals(expectedString, actual);
        // Verify that DateConversions.toString was called exactly once with the expected arguments
        dateConversionsMock.verify(() -> DateConversions.toString(instant, converter), times(1));
    }

    @Test
    void testToStringWithNullCalendarThrowsNPE() {
        // GIVEN a null source object
        // WHEN / THEN a NullPointerException is expected because Calendar#getTime() is invoked
        assertThrows(NullPointerException.class, () -> CalendarConversions.toString(null, converter));
    }

    @Test
    void testToStringWithNonCalendarThrowsClassCastException() {
        // GIVEN an object that is not a Calendar
        Object notACalendar = new Object();
        // WHEN / THEN a ClassCastException should be thrown when the method attempts the cast
        assertThrows(ClassCastException.class, () -> CalendarConversions.toString(notACalendar, converter));
    }

    @Test
    void validCalendarConversion_returnsDateToString() {
        // Group: Valid Calendar conversion
        Calendar calendar = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        calendar.set(2023, Calendar.MARCH, 15, 12, 30, 45);
        calendar.set(Calendar.MILLISECOND, 0);
        Date date = calendar.getTime();
        // Simulate the SimpleConverter that just returns Date.toString()
        // e.g. "Wed Mar 15 12:30:45 UTC 2023"
        String expected = date.toString();
        dateConversionsMock.when(() -> DateConversions.toString(date, converter)).thenReturn(expected);
        String actual = CalendarConversions.toString(calendar, converter);
        assertEquals(expected, actual);
    }

    @Test
    void calendarWithNonUtcTimeZone_isConvertedToUtcInstant() {
        // Group: Calendar with non‑UTC time zone
        TimeZone newYork = TimeZone.getTimeZone("America/New_York");
        Calendar calendar = new GregorianCalendar(newYork);
        // 2023‑12‑01 08:00:00 in New York (UTC‑5) => 2023‑12‑01 13:00:00 UTC
        calendar.set(2023, Calendar.DECEMBER, 1, 8, 0, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        // instant in UTC
        Date utcDate = calendar.getTime();
        String expected = "Fri Dec 01 13:00:00 UTC 2023";
        dateConversionsMock.when(() -> DateConversions.toString(utcDate, converter)).thenReturn(expected);
        String actual = CalendarConversions.toString(calendar, converter);
        assertEquals(expected, actual);
    }

    @Test
    void customConverterBehavior_returnsEpochMillisString() {
        // Group: Custom Converter behavior
        Calendar calendar = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        calendar.set(2022, Calendar.AUGUST, 10, 15, 45, 30);
        calendar.set(Calendar.MILLISECOND, 123);
        Date date = calendar.getTime();
        // The mocked DateConversions will use the supplied converter to produce the result.
        dateConversionsMock.when(() -> DateConversions.toString(any(Date.class), eq(converter))).thenAnswer(invocation -> {
            Date d = invocation.getArgument(0);
            // Simulate a converter that returns the epoch millis as a String
            return String.valueOf(d.getTime());
        });
        String actual = CalendarConversions.toString(calendar, converter);
        assertEquals(String.valueOf(date.getTime()), actual);
    }

    @Test
    void nullConverterHandling_propagatesNullPointerException() {
        // Group: Null converter handling
        Calendar calendar = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        calendar.setTimeInMillis(System.currentTimeMillis());
        // Mock DateConversions to throw NPE when converter is null
        dateConversionsMock.when(() -> DateConversions.toString(any(Date.class), isNull())).thenThrow(NullPointerException.class);
        assertThrows(NullPointerException.class, () -> CalendarConversions.toString(calendar, null));
    }

    @Test
    void exceptionPropagationFromConverter_isNotCaught() {
        // Group: Exception propagation from Converter
        Calendar calendar = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        calendar.set(2021, Calendar.JANUARY, 1, 0, 0, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date date = calendar.getTime();
        // Simulate a Converter that throws IllegalStateException.
        // We achieve this by making the static mock throw the exception.
        dateConversionsMock.when(() -> DateConversions.toString(date, converter)).thenThrow(new IllegalStateException("boom"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> CalendarConversions.toString(calendar, converter));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void subclassCalendarHandling_behavesLikeNormalCalendar() {
        // Group: Subclass Calendar handling
        Calendar subclassCalendar = new GregorianCalendar(TimeZone.getTimeZone("UTC")) {
        };
        subclassCalendar.set(2020, Calendar.MAY, 20, 10, 20, 30);
        subclassCalendar.set(Calendar.MILLISECOND, 0);
        Date date = subclassCalendar.getTime();
        // e.g. "Wed May 20 10:20:30 UTC 2020"
        String expected = date.toString();
        dateConversionsMock.when(() -> DateConversions.toString(date, converter)).thenReturn(expected);
        String actual = CalendarConversions.toString(subclassCalendar, converter);
        assertEquals(expected, actual);
    }

    @Test
    void zeroEpochCalendar_isConvertedToEpochString() {
        // Group: Zero epoch Calendar
        Calendar calendar = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        // 1970‑01‑01T00:00:00Z
        calendar.setTimeInMillis(0L);
        Date date = calendar.getTime();
        // e.g. "Thu Jan 01 00:00:00 UTC 1970"
        String expected = date.toString();
        dateConversionsMock.when(() -> DateConversions.toString(date, converter)).thenReturn(expected);
        String actual = CalendarConversions.toString(calendar, converter);
        assertEquals(expected, actual);
    }

    @Test
    void calendarImmutabilityVerification_calendarNotMutated() {
        // Group: Calendar immutability verification
        Calendar calendar = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        calendar.set(2024, Calendar.FEBRUARY, 29, 23, 59, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        long before = calendar.getTimeInMillis();
        Date date = calendar.getTime();
        String expected = date.toString();
        dateConversionsMock.when(() -> DateConversions.toString(date, converter)).thenReturn(expected);
        String actual = CalendarConversions.toString(calendar, converter);
        assertEquals(expected, actual);
        // Verify that the Calendar still represents the same instant
        assertEquals(before, calendar.getTimeInMillis(), "Calendar should not be mutated by toString");
    }

    @Test
    void calendarGetTimeReturnsNull_propagatesNullPointerException() {
        // Group: Calendar getTime returns null (simulated via DateConversions throwing NPE)
        Calendar calendar = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        calendar.setTimeInMillis(System.currentTimeMillis());
        // Force DateConversions to throw NPE regardless of the Date it receives
        dateConversionsMock.when(() -> DateConversions.toString(any(Date.class), eq(converter))).thenThrow(NullPointerException.class);
        assertThrows(NullPointerException.class, () -> CalendarConversions.toString(calendar, converter));
    }

    @Test
    void calendarGetTimeThrowsException_propagatesOriginalException() {
        // Group: Calendar getTime throws exception
        Calendar calendar = new GregorianCalendar(TimeZone.getTimeZone("UTC")) {

            @Override
            public long getTimeInMillis() {
                throw new IllegalStateException("boom");
            }
        };
        // No need to mock DateConversions – the exception occurs before the static call.
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> CalendarConversions.toString(calendar, converter));
        assertEquals("boom", ex.getMessage());
    }
}
