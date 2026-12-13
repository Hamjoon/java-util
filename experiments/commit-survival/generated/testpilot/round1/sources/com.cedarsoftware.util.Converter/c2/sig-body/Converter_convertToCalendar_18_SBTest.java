package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Calendar;
import java.util.Date;

/**
 * Tests for {@link Converter#convertToCalendar(Object)}.
 */
public class Converter_convertToCalendar_18_SBTest {

    @Test
    public void testConvertToCalendar() {
        // 1. Convert a java.util.Date instance
        Date now = new Date();
        Calendar calFromDate = Converter.convertToCalendar(now);
        assertNotNull("Conversion from Date should not return null", calFromDate);
        assertEquals("Calendar time should match Date time", now.getTime(), calFromDate.getTimeInMillis());

        // 2. Convert a Long timestamp (milliseconds since epoch)
        long timestamp = now.getTime();
        Calendar calFromLong = Converter.convertToCalendar(timestamp);
        assertNotNull("Conversion from Long should not return null", calFromLong);
        assertEquals("Calendar time should match Long timestamp", timestamp, calFromLong.getTimeInMillis());

        // 3. Convert a Calendar instance (should return a Calendar with the same instant)
        Calendar originalCal = Calendar.getInstance();
        originalCal.setTime(now);
        Calendar calFromCal = Converter.convertToCalendar(originalCal);
        assertNotNull("Conversion from Calendar should not return null", calFromCal);
        assertEquals("Converted Calendar should have the same time as the original",
                originalCal.getTimeInMillis(), calFromCal.getTimeInMillis());

        // 4. Convert a null reference (should return null)
        Calendar calFromNull = Converter.convertToCalendar(null);
        assertNull("Conversion from null should return null", calFromNull);
    }
}
