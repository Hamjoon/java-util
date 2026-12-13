package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Date;

/**
 * Tests for {@link CalendarConversions#toDate(Object, Converter)}.
 */
public class CalendarConversions_toDate_4_SBTest {

    @Test
    public void testToDate() {
        // Arrange – a real Calendar instance
        Calendar calendar = new GregorianCalendar(2020, Calendar.JANUARY, 15, 10, 30, 45);
        Date expected = calendar.getTime();

        // A mock Converter – the method does not use it, but the signature requires it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – normal conversion
        Date actual = CalendarConversions.toDate(calendar, mockConverter);

        // Assert – the returned Date must be exactly the Calendar's time
        assertEquals("The Date returned should match the Calendar's time", expected, actual);

        // Act & Assert – passing a non‑Calendar should result in a ClassCastException
        try {
            CalendarConversions.toDate("not a calendar", mockConverter);
            fail("Expected ClassCastException when passing a non‑Calendar object");
        } catch (ClassCastException e) {
            // Expected path – nothing to do
        }
    }
}
