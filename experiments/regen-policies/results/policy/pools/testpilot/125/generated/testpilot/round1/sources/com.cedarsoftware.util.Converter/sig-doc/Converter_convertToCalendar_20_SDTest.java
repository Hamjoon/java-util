package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Calendar;
import java.util.Date;

/**
 * Tests for {@link Converter#convertToCalendar(Object)}.
 */
public class Converter_convertToCalendar_20_SDTest {

    @Test
    public void testConvertToCalendar() {
        // 1. Null input should return null
        assertNull("Null input must return null", Converter.convertToCalendar(null));

        // 2. Convert from java.util.Date
        Date now = new Date();
        Calendar calFromDate = Converter.convertToCalendar(now);
        assertNotNull("Conversion from Date should not be null", calFromDate);
        assertEquals("Calendar time must match Date time", now.getTime(), calFromDate.getTimeInMillis());

        // 3. Convert from Long (epoch milliseconds)
        long epochMillis = System.currentTimeMillis();
        Calendar calFromLong = Converter.convertToCalendar(Long.valueOf(epochMillis));
        assertNotNull("Conversion from Long should not be null", calFromLong);
        assertEquals("Calendar time must match Long epoch millis", epochMillis, calFromLong.getTimeInMillis());

        // 4. Convert from an existing Calendar instance
        Calendar original = Calendar.getInstance();
        original.setTimeInMillis(epochMillis);
        Calendar calFromCalendar = Converter.convertToCalendar(original);
        assertNotNull("Conversion from Calendar should not be null", calFromCalendar);
        assertEquals("Converted Calendar must preserve the same instant", original.getTimeInMillis(),
                     calFromCalendar.getTimeInMillis());
    }
}
