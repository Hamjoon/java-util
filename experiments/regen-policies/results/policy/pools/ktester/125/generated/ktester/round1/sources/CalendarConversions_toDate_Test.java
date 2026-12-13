package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toDate_Test {

    @Mock
    private Converter // Converter is not used by the method, but required by the signature
    converter;

    /**
     * A Calendar subclass that deliberately throws an IllegalStateException
     * from {@code getTimeInMillis()}. This allows us to verify that {@code toDate}
     * does not swallow exceptions coming from the underlying Calendar.
     */
    private static final class ExceptionThrowingCalendar extends GregorianCalendar {

        ExceptionThrowingCalendar() {
            super(TimeZone.getTimeZone("UTC"));
        }

        @Override
        public long getTimeInMillis() {
            throw new IllegalStateException("Intentional exception from getTimeInMillis()");
        }
    }

    /**
     * Provides a stream of arguments: each element is an array where
     *   args[0] = Calendar instance to pass as `from`
     *   args[1] = Expected java.util.Date result
     *   args[2] = Description (used only for readability in the test name)
     */
    private static Stream<Arguments> validCalendarProvider() {
        // 1. Simple UTC calendar (same as first group but expressed here for completeness)
        Calendar utcCal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        utcCal.set(2023, Calendar.JANUARY, 1, 12, 34, 56);
        utcCal.set(Calendar.MILLISECOND, 0);
        Date utcExpected = utcCal.getTime();
        // 2. America/New_York timezone (UTC‑5) at 12:00 should become 17:00 UTC
        Calendar nyCal = new GregorianCalendar(TimeZone.getTimeZone("America/New_York"));
        nyCal.set(2023, Calendar.JANUARY, 1, 12, 0, 0);
        nyCal.set(Calendar.MILLISECOND, 0);
        // The expected Date is the instant in UTC (i.e., 17:00)
        Calendar utcFromNy = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        utcFromNy.setTimeInMillis(nyCal.getTimeInMillis());
        Date nyExpected = utcFromNy.getTime();
        // 3. Epoch zero
        Calendar epochCal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        epochCal.setTimeInMillis(0L);
        Date epochExpected = new Date(0L);
        // 4. Negative epoch (pre‑1970)
        Calendar pre1970Cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        pre1970Cal.set(1960, Calendar.JANUARY, 1, 0, 0, 0);
        pre1970Cal.set(Calendar.MILLISECOND, 0);
        Date pre1970Expected = pre1970Cal.getTime();
        // 5. Subclass handling – using GregorianCalendar (the default concrete subclass)
        Calendar subclassCal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        subclassCal.set(2000, Calendar.FEBRUARY, 29, 23, 59, 59);
        subclassCal.set(Calendar.MILLISECOND, 0);
        Date subclassExpected = subclassCal.getTime();
        // 6. Non‑null converter ignored – same as #1 but we will pass the mock (already non‑null)
        Calendar ignoredConverterCal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        ignoredConverterCal.set(2023, Calendar.JUNE, 15, 8, 30, 45);
        ignoredConverterCal.set(Calendar.MILLISECOND, 0);
        Date ignoredConverterExpected = ignoredConverterCal.getTime();
        return Stream.of(Arguments.of(utcCal, utcExpected, "Valid UTC Calendar conversion"), Arguments.of(nyCal, nyExpected, "Timezone conversion (America/New_York)"), Arguments.of(epochCal, epochExpected, "Epoch zero conversion"), Arguments.of(pre1970Cal, pre1970Expected, "Negative epoch (pre‑1970) conversion"), Arguments.of(subclassCal, subclassExpected, "Subclass Calendar handling (GregorianCalendar)"), Arguments.of(ignoredConverterCal, ignoredConverterExpected, "Non‑null converter argument ignored"));
    }

    @Test
    void toDate_returnsCorrectDate_forCalendarInput() {
        // GIVEN
        Calendar calendar = new GregorianCalendar();
        calendar.set(2023, Calendar.JANUARY, 1, 12, 34, 56);
        calendar.set(Calendar.MILLISECOND, 789);
        Date expected = calendar.getTime();
        // WHEN
        Date actual = CalendarConversions.toDate(calendar, converter);
        // THEN
        assertEquals(expected, actual, "The Date returned should match the Calendar's time");
    }

    @Test
    void toDate_throwsNullPointerException_whenFromIsNull() {
        // GIVEN
        Calendar nullCalendar = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CalendarConversions.toDate(nullCalendar, converter), "Calling toDate with a null source should throw NullPointerException");
    }

    @Test
    void toDate_throwsClassCastException_whenFromIsNotCalendar() {
        // GIVEN
        Object notACalendar = "I am not a Calendar";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> CalendarConversions.toDate(notACalendar, converter), "Calling toDate with a non‑Calendar object should throw ClassCastException");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("validCalendarProvider")
    void toDate_convertsVariousCalendarsCorrectly(Calendar from, Date expected, String description) {
        // WHEN
        Date actual = CalendarConversions.toDate(from, converter);
        // THEN
        assertEquals(expected, actual, () -> "Conversion failed for case: " + description);
    }

    @Test
    void toDate_propagatesExceptionFromCalendarGetTime() {
        // GIVEN
        Calendar badCalendar = new ExceptionThrowingCalendar();
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> CalendarConversions.toDate(badCalendar, converter), "Exception from Calendar#getTime() should be propagated");
        assertEquals("Intentional exception from getTimeInMillis()", ex.getMessage(), "Exception message should match the one thrown by the custom Calendar");
    }
}
