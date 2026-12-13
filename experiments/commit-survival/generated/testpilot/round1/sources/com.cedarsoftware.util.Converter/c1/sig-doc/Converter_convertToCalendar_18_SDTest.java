package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

import static org.junit.Assert.*;

public class Converter_convertToCalendar_18_SDTest {

    @Test
    public void testConvertToCalendar() {
        // 1. null input should return null
        assertNull("convertToCalendar(null) must return null", Converter.convertToCalendar(null));

        // 2. java.util.Date should be converted to a Calendar with the same instant
        Date now = new Date();
        Calendar calFromDate = Converter.convertToCalendar(now);
        assertNotNull("Calendar from Date must not be null", calFromDate);
        assertEquals("Calendar time must match Date time", now.getTime(), calFromDate.getTimeInMillis());

        // 3. Long (epoch milliseconds) should be converted correctly
        long epochMillis = System.currentTimeMillis();
        Calendar calFromLong = Converter.convertToCalendar(epochMillis);
        assertNotNull("Calendar from Long must not be null", calFromLong);
        assertEquals("Calendar time must match epoch milliseconds", epochMillis, calFromLong.getTimeInMillis());

        // 4. String containing a numeric epoch value should be parsed to the same instant
        String epochString = Long.toString(epochMillis);
        Calendar calFromString = Converter.convertToCalendar(epochString);
        assertNotNull("Calendar from numeric String must not be null", calFromString);
        assertEquals("Calendar time must match epoch milliseconds from String", epochMillis, calFromString.getTimeInMillis());

        // 5. Passing an existing Calendar should yield a Calendar with the same instant
        Calendar original = new GregorianCalendar();
        original.setTimeInMillis(epochMillis);
        Calendar calFromCalendar = Converter.convertToCalendar(original);
        assertNotNull("Calendar from Calendar must not be null", calFromCalendar);
        assertEquals("Calendar time must match original Calendar time", original.getTimeInMillis(), calFromCalendar.getTimeInMillis());
    }
}
