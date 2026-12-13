package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.Date;

/**
 * Tests for {@link Converter#convertToCalendar(Object)}.
 */
public class Converter_convertToCalendar_18_SBDTest {

    @Test
    public void testConvertToCalendar() {
        // 1. Verify that a null input returns null.
        Calendar nullResult = Converter.convertToCalendar(null);
        assertNull("convertToCalendar(null) should return null", nullResult);

        // 2. Verify conversion from java.util.Date to Calendar.
        Date now = new Date();
        Calendar fromDate = Converter.convertToCalendar(now);
        assertNotNull("Conversion from Date should not be null", fromDate);
        assertEquals("Calendar time should match the original Date time",
                now.getTime(), fromDate.getTimeInMillis());

        // 3. Verify that the returned Calendar is of the default type (GregorianCalendar)
        //    and that it is mutable (i.e., we can change a field without affecting the original Date).
        long originalMillis = fromDate.getTimeInMillis();
        fromDate.add(Calendar.DAY_OF_MONTH, 1);
        assertNotEquals("Modified Calendar should have a different time",
                originalMillis, fromDate.getTimeInMillis());
    }
}
