package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import org.mockito.Mockito;

public class CalendarConversions_toLong_1_SBTest {

    @Test
    public void testToLong() {
        // Arrange – a known calendar instance (UTC to avoid DST issues)
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.set(2020, Calendar.JANUARY, 2, 3, 4, 5);
        cal.set(Calendar.MILLISECOND, 0);
        long expectedMillis = cal.getTimeInMillis();

        // A mock Converter – the method does not use it, but the signature requires it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the calendar to a Long
        Long result = CalendarConversions.toLong(cal, mockConverter);

        // Assert – the returned value matches the calendar's epoch milliseconds
        assertNotNull("Result should not be null", result);
        assertEquals("Milliseconds should match the calendar's time", expectedMillis, result.longValue());

        // -----------------------------------------------------------------
        // Additional negative test: passing a non‑Calendar should throw ClassCastException
        Object notACalendar = new Object();
        try {
            CalendarConversions.toLong(notACalendar, mockConverter);
            fail("Expected ClassCastException when passing a non‑Calendar object");
        } catch (ClassCastException e) {
            // Expected path – optionally verify the message contains the class name
            assertTrue(e.getMessage().contains("java.util.Calendar"));
        }
    }
}
