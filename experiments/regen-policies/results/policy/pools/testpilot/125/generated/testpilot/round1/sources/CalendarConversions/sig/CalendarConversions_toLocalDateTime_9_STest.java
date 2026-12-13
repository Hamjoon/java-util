package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

/**
 * Tests for {@link CalendarConversions#toLocalDateTime(Object, Converter)}.
 */
public class CalendarConversions_toLocalDateTime_9_STest {

    @Test
    public void testToLocalDateTime() {
        // ----- Test conversion from java.util.Calendar (UTC) -----
        Calendar utcCal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        utcCal.set(2023, Calendar.JANUARY, 2, 15, 30, 45);
        utcCal.set(Calendar.MILLISECOND, 123);
        // Calendar#set also sets the DAY_OF_MONTH etc.; clear the fields that might interfere
        utcCal.clear(Calendar.AM_PM);

        LocalDateTime expectedFromCal = LocalDateTime.of(2023, 1, 2, 15, 30, 45, 123_000_000);
        LocalDateTime actualFromCal = CalendarConversions.toLocalDateTime(utcCal, Mockito.mock(Converter.class));

        assertEquals("Conversion from Calendar should match expected LocalDateTime", expectedFromCal, actualFromCal);

        // ----- Test conversion when the source is already a LocalDateTime -----
        LocalDateTime sourceLdt = LocalDateTime.of(2021, 12, 31, 23, 59, 59, 0);
        LocalDateTime actualFromLdt = CalendarConversions.toLocalDateTime(sourceLdt, Mockito.mock(Converter.class));

        // The method may return the same instance or an equal one; we assert equality.
        assertEquals("Conversion from LocalDateTime should return an equal value", sourceLdt, actualFromLdt);
    }
}
