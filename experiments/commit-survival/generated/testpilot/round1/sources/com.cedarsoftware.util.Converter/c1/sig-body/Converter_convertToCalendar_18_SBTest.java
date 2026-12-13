package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.Calendar;
import java.util.Date;

import static org.junit.Assert.*;

public class Converter_convertToCalendar_18_SBTest {

    @Test
    public void testConvertToCalendar() {
        // 1. Convert a java.util.Date to Calendar
        Date now = new Date();
        Calendar fromDate = Converter.convertToCalendar(now);
        assertNotNull("Conversion from Date should not be null", fromDate);
        assertEquals("Calendar time should match Date time", now.getTime(), fromDate.getTimeInMillis());

        // 2. Convert an existing Calendar (should preserve the instant)
        Calendar originalCal = Calendar.getInstance();
        originalCal.setTime(now);
        Calendar fromCalendar = Converter.convertToCalendar(originalCal);
        assertNotNull("Conversion from Calendar should not be null", fromCalendar);
        assertEquals("Converted Calendar should have same instant as original",
                originalCal.getTimeInMillis(), fromCalendar.getTimeInMillis());

        // 3. Convert a Long representing epoch milliseconds
        Long epochMillis = now.getTime();
        Calendar fromLong = Converter.convertToCalendar(epochMillis);
        assertNotNull("Conversion from Long should not be null", fromLong);
        assertEquals("Calendar time should match epoch milliseconds", epochMillis.longValue(), fromLong.getTimeInMillis());

        // 4. Convert a null reference (should return null)
        Calendar fromNull = Converter.convertToCalendar(null);
        assertNull("Conversion from null should return null", fromNull);
    }
}
