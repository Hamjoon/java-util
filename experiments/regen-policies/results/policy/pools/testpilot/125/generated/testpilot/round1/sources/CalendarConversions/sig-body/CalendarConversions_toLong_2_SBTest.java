package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.GregorianCalendar;
import com.cedarsoftware.util.convert.Converter; // Assuming this interface exists in the same package

public class CalendarConversions_toLong_2_SBTest {

    @Test
    public void testToLong() {
        // Arrange: create a known Calendar instance
        Calendar cal = new GregorianCalendar(2023, Calendar.JANUARY, 15, 12, 30, 45);
        cal.set(Calendar.MILLISECOND, 123);
        long expectedMillis = cal.getTimeInMillis();

        // Act: invoke the method under test
        Long result = CalendarConversions.toLong(cal, null);

        // Assert: the returned value matches the calendar's epoch millis
        assertEquals("The converted long value should match the calendar's time in millis", expectedMillis, result.longValue());

        // Additional check: passing a non‑Calendar should throw a ClassCastException
        try {
            CalendarConversions.toLong("not a calendar", null);
            fail("Expected ClassCastException when passing a non‑Calendar object");
        } catch (ClassCastException e) {
            // Expected path – test passes
        }
    }
}
