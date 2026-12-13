package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.time.LocalTime;

/**
 * Tests for {@link CalendarConversions#toLocalTime(Object, Converter)}.
 */
public class CalendarConversions_toLocalTime_11_STest {

    @Test
    public void testToLocalTimeFromCalendar() {
        // ----- Test conversion from java.util.Calendar -----
        // Create a calendar set to a known date‑time with milliseconds.
        Calendar cal = new GregorianCalendar(2023, Calendar.JANUARY, 2, 15, 45, 30);
        cal.set(Calendar.MILLISECOND, 123);   // 123 ms = 123_000_000 ns
        LocalTime expected = LocalTime.of(15, 45, 30, 123_000_000);

        // The method under test should ignore the Converter for Calendar inputs,
        // so we can safely pass null.
        LocalTime actual = CalendarConversions.toLocalTime(cal, null);
        assertEquals("Calendar should be converted to the correct LocalTime",
                     expected, actual);
    }
}
