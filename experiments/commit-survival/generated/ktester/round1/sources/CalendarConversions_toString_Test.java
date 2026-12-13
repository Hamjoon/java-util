package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toString_Test {

    @Mock
    private Converter // mock is sufficient – only passed through
    mockConverter;

    private Calendar calendar;

    @BeforeEach
    void setupBeforeEach() {
        // Create a deterministic Calendar instance (e.g., 2022‑01‑01 12:34:56 UTC)
        calendar = new GregorianCalendar();
        calendar.clear();
        calendar.set(2022, Calendar.JANUARY, 1, 12, 34, 56);
        calendar.setTimeZone(TimeZone.getTimeZone("UTC"));
    }

    /* -----------------------------------------------------------
     *  Valid inputs – parameterized
     * ----------------------------------------------------------- */
    private static Stream<Arguments> validInputProvider() {
        // Case 1 – regular date
        Calendar cal1 = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal1.clear();
        cal1.set(2023, Calendar.JANUARY, 15, 10, 20, 30);
        // Case 2 – epoch start
        Calendar cal2 = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal2.clear();
        cal2.setTimeInMillis(0L);
        return Stream.of(Arguments.of(cal1, "2023-01-15T10:20:30Z"), Arguments.of(cal2, "1970-01-01T00:00:00Z"));
    }

    /* -----------------------------------------------------------
     *  Time‑zone handling – parameterized
     * ----------------------------------------------------------- */
    private static Stream<Arguments> timezoneProvider() {
        // New York (UTC‑04) – 2023‑06‑01 15:30 local = 2023‑06‑01 19:30 UTC
        Calendar nyCal = new GregorianCalendar(TimeZone.getTimeZone("America/New_York"));
        nyCal.clear();
        nyCal.set(2023, Calendar.JUNE, 1, 15, 30, 0);
        // Tokyo (UTC+09) – 2023‑12‑31 23:00 local = 2023‑12‑31 14:00 UTC (epoch ms = 1704063600000)
        Calendar tokyoCal = new GregorianCalendar(TimeZone.getTimeZone("Asia/Tokyo"));
        tokyoCal.clear();
        tokyoCal.set(2023, Calendar.DECEMBER, 31, 23, 0, 0);
        return Stream.of(Arguments.of(nyCal, "2023-06-01T19:30:00Z"), Arguments.of(tokyoCal, "1704063600000"));
    }

    @Test
    void toString_delegatesToDateConversions_andReturnsResult() {
        // GIVEN – a mocked static DateConversions that will return a known string
        try (MockedStatic<DateConversions> mockedDateConversions = mockStatic(DateConversions.class)) {
            Date expectedDate = calendar.getTime();
            String expectedString = "2022-01-01T12:34:56Z";
            // Stub the static call
            mockedDateConversions.when(() -> DateConversions.toString(eq(expectedDate), eq(mockConverter))).thenReturn(expectedString);
            // WHEN
            String actual = CalendarConversions.toString(calendar, mockConverter);
            // THEN
            assertEquals(expectedString, actual, "CalendarConversions.toString should return the value from DateConversions.toString");
            // Verify that DateConversions.toString was invoked exactly once with the correct arguments
            mockedDateConversions.verify(() -> DateConversions.toString(eq(expectedDate), eq(mockConverter)), times(1));
        }
    }

    @Test
    void toString_withNonCalendarArgument_throwsClassCastException() {
        // GIVEN
        Object notACalendar = new Object();
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> CalendarConversions.toString(notACalendar, mockConverter), "Passing a non‑Calendar object should result in a ClassCastException");
    }

    @ParameterizedTest(name = "toString returns expected string for valid Calendar [{index}]")
    @MethodSource("validInputProvider")
    void toString_validCalendars_returnsFormattedString(Calendar inputCal, String expectedString) {
        try (MockedStatic<DateConversions> mocked = mockStatic(DateConversions.class)) {
            Date expectedDate = inputCal.getTime();
            mocked.when(() -> DateConversions.toString(eq(expectedDate), eq(mockConverter))).thenReturn(expectedString);
            String actual = CalendarConversions.toString(inputCal, mockConverter);
            assertEquals(expectedString, actual, "CalendarConversions.toString should delegate to DateConversions and return its result.");
            mocked.verify(() -> DateConversions.toString(eq(expectedDate), eq(mockConverter)), times(1));
        }
    }

    /* -----------------------------------------------------------
     *  Invalid inputs – null, wrong type, null converter
     * ----------------------------------------------------------- */
    @Test
    void toString_nullFrom_throwsNullPointerException() {
        // The cast itself will trigger NPE when trying to invoke a method on null.
        assertThrows(NullPointerException.class, () -> CalendarConversions.toString(null, mockConverter), "Passing null as 'from' should result in NullPointerException.");
    }

    @Test
    void toString_wrongTypeFrom_throwsClassCastException() {
        // a Date, not a Calendar
        Object notACalendar = new Date();
        assertThrows(ClassCastException.class, () -> CalendarConversions.toString(notACalendar, mockConverter), "Passing a non‑Calendar object should throw ClassCastException.");
    }

    @Test
    void toString_nullConverter_propagatesNullPointerExceptionFromDateConversions() {
        // Use a valid Calendar but a null Converter.
        Calendar validCal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        validCal.clear();
        validCal.set(2022, Calendar.MARCH, 3, 4, 5, 6);
        Date date = validCal.getTime();
        try (MockedStatic<DateConversions> mocked = mockStatic(DateConversions.class)) {
            mocked.when(() -> DateConversions.toString(eq(date), isNull())).thenThrow(new NullPointerException("Converter is null"));
            assertThrows(NullPointerException.class, () -> CalendarConversions.toString(validCal, null), "A null Converter should cause DateConversions.toString to throw NPE, which must propagate.");
        }
    }

    @ParameterizedTest(name = "toString respects time‑zone for Calendar [{index}]")
    @MethodSource("timezoneProvider")
    void toString_timezoneHandling(Calendar inputCal, String expectedString) {
        try (MockedStatic<DateConversions> mocked = mockStatic(DateConversions.class)) {
            // underlying instant
            Date expectedDate = inputCal.getTime();
            mocked.when(() -> DateConversions.toString(eq(expectedDate), eq(mockConverter))).thenReturn(expectedString);
            String actual = CalendarConversions.toString(inputCal, mockConverter);
            assertEquals(expectedString, actual, "The string returned must correspond to the UTC instant represented by the Calendar.");
            mocked.verify(() -> DateConversions.toString(eq(expectedDate), eq(mockConverter)), times(1));
        }
    }

    /* -----------------------------------------------------------
     *  Illegal Calendar state – out‑of‑range fields
     * ----------------------------------------------------------- */
    @Test
    void toString_illegalCalendarState_throwsIllegalArgumentException() {
        Calendar illegalCal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        illegalCal.clear();
        // forces validation on getTime()
        illegalCal.setLenient(false);
        // month = 13 (outside 0‑11 range)
        illegalCal.set(2023, 13, 1, 0, 0, 0);
        // The call to getTime() inside CalendarConversions.toString should throw.
        assertThrows(IllegalArgumentException.class, () -> CalendarConversions.toString(illegalCal, mockConverter), "Invalid Calendar fields with lenient=false must cause IllegalArgumentException.");
    }

    /* -----------------------------------------------------------
     *  Custom Calendar returning null Date
     * ----------------------------------------------------------- */
    @Test
    void toString_customCalendarReturningNull_propagatesNullPointerException() {
        // Use a Mockito mock for Calendar that returns null from getTime()
        Calendar nullDateCal = mock(Calendar.class);
        when(nullDateCal.getTime()).thenReturn(null);
        // Some implementations may query the time zone; provide a sane default.
        when(nullDateCal.getTimeZone()).thenReturn(TimeZone.getDefault());
        try (MockedStatic<DateConversions> mocked = mockStatic(DateConversions.class)) {
            mocked.when(() -> DateConversions.toString(isNull(), eq(mockConverter))).thenThrow(new NullPointerException("Date is null"));
            assertThrows(NullPointerException.class, () -> CalendarConversions.toString(nullDateCal, mockConverter), "When Calendar.getTime() returns null, DateConversions.toString should receive null and NPE must propagate.");
        }
    }
}
