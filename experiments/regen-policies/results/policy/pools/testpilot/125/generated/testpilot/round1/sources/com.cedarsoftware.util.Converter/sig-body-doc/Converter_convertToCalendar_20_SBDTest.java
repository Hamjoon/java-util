package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.Calendar;
import java.util.Date;

import static org.junit.Assert.*;

public class Converter_convertToCalendar_20_SBDTest {

    @Test
    public void testConvertToCalendar() {
        // 1. Convert a java.util.Date to Calendar
        Date nowDate = new Date();
        Calendar fromDate = Converter.convertToCalendar(nowDate);
        assertNotNull("Conversion from Date should not return null", fromDate);
        assertEquals("Calendar time should match Date time", nowDate.getTime(), fromDate.getTimeInMillis());

        // 2. Convert a Long (epoch milliseconds) to Calendar
        long nowMillis = System.currentTimeMillis();
        Calendar fromLong = Converter.convertToCalendar(nowMillis);
        assertNotNull("Conversion from Long should not return null", fromLong);
        assertEquals("Calendar time should match epoch milliseconds", nowMillis, fromLong.getTimeInMillis());

        // 3. Convert an existing Calendar (should produce an equivalent Calendar, not the same instance)
        Calendar originalCal = Calendar.getInstance();
        originalCal.setTimeInMillis(nowMillis); // ensure a known value
        Calendar fromCal = Converter.convertToCalendar(originalCal);
        assertNotNull("Conversion from Calendar should not return null", fromCal);
        assertNotSame("Resulting Calendar should be a new instance", originalCal, fromCal);
        assertEquals("Converted Calendar should have the same time as the original",
                originalCal.getTimeInMillis(), fromCal.getTimeInMillis());

        // 4. Convert null (should return null)
        assertNull("Conversion of null should return null", Converter.convertToCalendar(null));
    }
}
