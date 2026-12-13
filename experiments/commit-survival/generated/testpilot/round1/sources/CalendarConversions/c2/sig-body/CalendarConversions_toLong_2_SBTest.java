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
        // Arrange: a known calendar instance (UTC to avoid timezone drift)
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.set(2020, Calendar.JANUARY, 1, 12, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Long expected = cal.getTimeInMillis();

        // Act: invoke the conversion method
        Converter mockConverter = Mockito.mock(Converter.class);
        Long actual = CalendarConversions.toLong(cal, mockConverter);

        // Assert: the returned value matches the calendar's epoch millis
        assertEquals("The converted long value should equal the calendar's time in millis", expected, actual);

        // Additional negative test: passing a non‑Calendar should throw ClassCastException
        Object notACalendar = "I am not a calendar";
        try {
            CalendarConversions.toLong(notACalendar, mockConverter);
            fail("Expected ClassCastException when converting a non‑Calendar object");
        } catch (ClassCastException e) {
            // Expected path – test passes
        }
    }
}
