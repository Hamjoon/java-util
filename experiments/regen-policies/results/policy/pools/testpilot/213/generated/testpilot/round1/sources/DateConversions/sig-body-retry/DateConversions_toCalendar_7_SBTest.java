package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import org.mockito.Mockito;

/**
 * Tests for {@link DateConversions#toCalendar(Object, Converter)}.
 *
 * The original test attempted to pass a {@code Long} directly to {@code toCalendar},
 * but the current implementation only accepts {@code Date} (or {@code Calendar})
 * instances and casts the argument to {@code Date}.  Supplying a {@code Long}
 * therefore results in a {@code ClassCastException}.  This fixed test uses
 * supported input types and verifies that the conversion produces a
 * {@code Calendar} with the expected time.
 */
public class DateConversions_toCalendar_7_SBTest {

    @Test
    public void testToCalendarFromDate() {
        // Arrange – a mock Converter (its behaviour is not required for the simple cases we test)
        Converter mockConverter = Mockito.mock(Converter.class);

        // ---------------------------------------------------------------
        // 1) Pass a java.util.Date instance and verify the Calendar result
        // ---------------------------------------------------------------
        long epochMillis = 1622548800000L; // 2021‑06‑01T12:00:00Z
        Date date = new Date(epochMillis);
        Calendar calFromDate = DateConversions.toCalendar(date, mockConverter);

        assertNotNull("Calendar should not be null when a Date is supplied", calFromDate);
        assertEquals("Calendar time should match the Date's time",
                     epochMillis, calFromDate.getTimeInMillis());
    }

    @Test
    public void testToCalendarFromCalendar() {
        // Arrange – a mock Converter (its behaviour is not required for the simple cases we test)
        Converter mockConverter = Mockito.mock(Converter.class);

        // ---------------------------------------------------------------
        // 2) Pass a Calendar instance and verify the returned Calendar
        // ---------------------------------------------------------------
        long epochMillis = 1622548800000L; // 2021‑06‑01T12:00:00Z
        Calendar original = new GregorianCalendar();
        original.setTimeInMillis(epochMillis);

        Calendar calFromCalendar = DateConversions.toCalendar(original, mockConverter);

        assertNotNull("Calendar should not be null when a Calendar is supplied", calFromCalendar);
        assertEquals("Returned Calendar should have the same time as the original",
                     epochMillis, calFromCalendar.getTimeInMillis());
    }
}
