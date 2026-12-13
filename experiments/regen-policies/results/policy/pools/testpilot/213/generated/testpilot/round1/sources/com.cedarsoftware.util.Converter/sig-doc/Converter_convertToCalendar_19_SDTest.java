package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.Date;

/**
 * Tests for {@link Converter#convertToCalendar(Object)}.
 */
public class Converter_convertToCalendar_19_SDTest {

    @Test
    public void testConvertToCalendar() {
        // 1. Null input should yield null.
        assertNull("convertToCalendar(null) should return null", Converter.convertToCalendar(null));

        // 2. Converting a java.util.Date should produce a Calendar with the same instant.
        Date now = new Date();
        Calendar calFromDate = Converter.convertToCalendar(now);
        assertNotNull("Calendar from Date should not be null", calFromDate);
        assertEquals("Calendar time should match Date time",
                now.getTime(), calFromDate.getTimeInMillis());

        // 3. Converting a Long (epoch millis) should produce a Calendar with the same instant.
        Long ts = now.getTime();
        Calendar calFromLong = Converter.convertToCalendar(ts);
        assertNotNull("Calendar from Long should not be null", calFromLong);
        assertEquals("Calendar time should match timestamp",
                ts.longValue(), calFromLong.getTimeInMillis());

        // 4. Converting an existing Calendar should preserve its instant.
        Calendar original = Calendar.getInstance();
        original.setTime(now);
        Calendar calFromCal = Converter.convertToCalendar(original);
        assertNotNull("Calendar from Calendar should not be null", calFromCal);
        assertEquals("Converted Calendar should preserve the instant",
                original.getTimeInMillis(), calFromCal.getTimeInMillis());

        // Optional: if the implementation returns the same instance, verify identity.
        // If it returns a different but equal instance, the above time check is sufficient.
        if (original != calFromCal) {
            // Ensure the two calendars are equal in content (time and fields).
            assertEquals("Converted Calendar should be equal to the original", original, calFromCal);
        }
    }
}
