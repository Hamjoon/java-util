package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

public class CalendarConversions_toLong_2_SBTest {

    @Test
    public void testToLong() {
        // Arrange – a known Calendar instance (UTC) and a mock Converter (not used by the method)
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.set(2020, Calendar.JANUARY, 1, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long expectedMillis = cal.getTimeInMillis();

        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the Calendar to a Long
        Long actual = CalendarConversions.toLong(cal, mockConverter);

        // Assert – the returned value matches the Calendar's epoch milliseconds
        assertEquals(Long.valueOf(expectedMillis), actual);

        // Additional check – passing a non‑Calendar should result in a ClassCastException
        try {
            CalendarConversions.toLong("not a calendar", mockConverter);
            fail("Expected ClassCastException when converting a non‑Calendar object");
        } catch (ClassCastException ignored) {
            // Expected exception
        }
    }
}
