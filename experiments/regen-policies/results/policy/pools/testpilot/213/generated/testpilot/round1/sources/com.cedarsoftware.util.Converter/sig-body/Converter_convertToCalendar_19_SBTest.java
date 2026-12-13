package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.Date;

/**
 * Tests for {@link Converter#convertToCalendar(Object)}.
 */
public class Converter_convertToCalendar_19_SBTest {

    @Test
    public void testConvertToCalendar() {
        // Test conversion from a java.util.Date instance
        Date now = new Date();
        Calendar calFromDate = Converter.convertToCalendar(now);
        assertNotNull("Conversion from Date should not return null", calFromDate);
        assertEquals("Calendar time should match the original Date time",
                now.getTime(), calFromDate.getTimeInMillis());

        // Test conversion from an existing Calendar instance (should preserve the same instant)
        Calendar originalCal = Calendar.getInstance();
        originalCal.setTime(now);
        Calendar calFromCal = Converter.convertToCalendar(originalCal);
        assertNotNull("Conversion from Calendar should not return null", calFromCal);
        assertEquals("Converted Calendar should have the same time as the original",
                originalCal.getTimeInMillis(), calFromCal.getTimeInMillis());

        // Test conversion of a null reference (expected to return null)
        Calendar calFromNull = Converter.convertToCalendar(null);
        assertNull("Conversion of null should return null", calFromNull);
    }
}
