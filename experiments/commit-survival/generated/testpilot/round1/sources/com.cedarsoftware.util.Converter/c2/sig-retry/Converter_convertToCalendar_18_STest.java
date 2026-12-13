package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.Date;
import java.text.SimpleDateFormat;
import java.util.TimeZone;

/**
 * Tests for {@link Converter#convertToCalendar(Object)}.
 */
public class Converter_convertToCalendar_18_STest {

    @Test
    public void testConvertToCalendar() throws Exception {
        // 1. Convert a java.util.Date – the resulting Calendar must represent the same instant.
        Date now = new Date();
        Calendar fromDate = Converter.convertToCalendar(now);
        assertNotNull("Conversion from Date returned null", fromDate);
        assertEquals("Calendar time does not match Date time", now.getTime(), fromDate.getTimeInMillis());

        // 2. Convert an existing Calendar – the method should return the same instance (or at least an equal one).
        Calendar original = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        original.setTime(now);
        Calendar fromCalendar = Converter.convertToCalendar(original);
        assertNotNull("Conversion from Calendar returned null", fromCalendar);
        // The contract of Converter.convertToCalendar is to return the same Calendar when possible.
        // If it creates a copy, the times will still be equal.
        assertEquals("Converted Calendar does not equal original", original.getTimeInMillis(),
                     fromCalendar.getTimeInMillis());

        // 3. Convert a String representation of a date – use a format that the Converter is known to handle.
        // The Converter understands ISO‑8601 strings such as "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'".
        SimpleDateFormat iso = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
        iso.setTimeZone(TimeZone.getTimeZone("UTC"));
        String dateString = iso.format(now);
        Calendar fromString = Converter.convertToCalendar(dateString);
        assertNotNull("Conversion from String returned null", fromString);
        assertEquals("Calendar from String does not match expected time", now.getTime(),
                     fromString.getTime());

        // 4. Convert a Long representing epoch milliseconds.
        Long epoch = now.getTime();
        Calendar fromLong = Converter.convertToCalendar(epoch);
        assertNotNull("Conversion from Long returned null", fromLong);
        assertEquals("Calendar from Long does not match expected time", epoch.longValue(),
                     fromLong.getTimeInMillis());

        // 5. Convert null – the method should return null rather than throwing.
        Calendar fromNull = Converter.convertToCalendar(null);
        assertNull("Conversion from null should return null", fromNull);
    }
}
