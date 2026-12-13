package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import org.mockito.Mockito;

public class CalendarConversions_toLong_2_STest {

    @Test
    public void testToLong() {
        // Arrange – a known UTC calendar instance (2020‑01‑01T00:00:00.000Z)
        Calendar utcCal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        utcCal.clear(); // clear all fields to avoid leftover values
        utcCal.set(2020, Calendar.JANUARY, 1, 0, 0, 0);
        utcCal.set(Calendar.MILLISECOND, 0);
        long expectedMillis = utcCal.getTimeInMillis();

        // Mock a Converter – CalendarConversions does not use it for Calendar conversion,
        // but the method signature requires it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the Calendar to Long
        Long result = CalendarConversions.toLong(utcCal, mockConverter);

        // Assert – the conversion yields the exact epoch milliseconds
        assertNotNull("Result should not be null for a valid Calendar", result);
        assertEquals("Converted milliseconds should match the Calendar's timeInMillis",
                     expectedMillis, result.longValue());

        // Additional check – passing null should return null (no exception)
        assertNull("Result should be null when the source object is null",
                   CalendarConversions.toLong(null, mockConverter));
    }
}
