package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.LocalTimeConversions;
import org.junit.Test;

import java.time.LocalTime;
import java.util.Calendar;

import static org.junit.Assert.*;

public class LocalTimeConversions_toCalendar_10_STest {

    @Test
    public void testToCalendar() {
        // Arrange – a LocalTime with hour, minute, second and millisecond precision
        LocalTime time = LocalTime.of(13, 45, 30, 123_000_000); // 123 ms

        // The library’s Converter requires a ConverterOptions instance; an empty one gives the defaults
        Converter converter = new Converter(new ConverterOptions());

        // Act – convert the LocalTime to a Calendar
        Calendar cal = LocalTimeConversions.toCalendar(time, converter);

        // Assert – the Calendar reflects the same time fields
        assertNotNull("Calendar should not be null for a non‑null LocalTime", cal);
        assertEquals(13, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(45, cal.get(Calendar.MINUTE));
        assertEquals(30, cal.get(Calendar.SECOND));
        assertEquals(123, cal.get(Calendar.MILLISECOND));

        // The date part is expected to be the epoch (1970‑01‑01) in the default time‑zone
        assertEquals(1970, cal.get(Calendar.YEAR));
        assertEquals(Calendar.JANUARY, cal.get(Calendar.MONTH));
        assertEquals(1, cal.get(Calendar.DAY_OF_MONTH));

        // Also verify that a null source yields a null result
        assertNull("Null source should produce null Calendar",
                LocalTimeConversions.toCalendar(null, converter));
    }
}
