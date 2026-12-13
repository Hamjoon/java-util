package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Date;

public class CalendarConversions_toDate_4_SBTest {

    @Test
    public void testToDate() {
        // Arrange – a known calendar instance
        Calendar cal = new GregorianCalendar(2020, Calendar.JANUARY, 15, 10, 30, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date expected = cal.getTime();

        // A mock Converter – the method under test should never touch it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – normal conversion
        Date actual = CalendarConversions.toDate(cal, mockConverter);

        // Assert – the date matches the calendar's time
        assertEquals("The returned Date should match the Calendar's time", expected, actual);
        // Verify that the converter was not used
        Mockito.verifyZeroInteractions(mockConverter);

        // Act & Assert – passing a non‑Calendar should throw ClassCastException
        try {
            CalendarConversions.toDate("not a calendar", mockConverter);
            fail("Expected ClassCastException when passing a non‑Calendar object");
        } catch (ClassCastException e) {
            // expected path
        }
    }
}
