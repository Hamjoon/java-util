package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.Calendar;
import java.util.Date;

import static org.junit.Assert.*;

public class Converter_convertToCalendar_18_SBDTest {

    @Test
    public void testConvertToCalendar() {
        // 1. Converting a java.util.Date should produce a Calendar with the same instant
        Date now = new Date();
        Calendar fromDate = Converter.convertToCalendar(now);
        assertNotNull("Conversion of Date returned null", fromDate);
        assertEquals("Calendar time does not match Date time", now.getTime(), fromDate.getTimeInMillis());

        // 2. Converting a Calendar should preserve the instant (a new Calendar instance is acceptable)
        Calendar original = Calendar.getInstance();
        original.setTimeInMillis(now.getTime()); // ensure same instant as the Date above
        Calendar fromCalendar = Converter.convertToCalendar(original);
        assertNotNull("Conversion of Calendar returned null", fromCalendar);
        assertEquals("Converted Calendar time does not match original", original.getTimeInMillis(), fromCalendar.getTimeInMillis());

        // 3. Converting null should return null
        assertNull("Conversion of null should return null", Converter.convertToCalendar(null));
    }
}
