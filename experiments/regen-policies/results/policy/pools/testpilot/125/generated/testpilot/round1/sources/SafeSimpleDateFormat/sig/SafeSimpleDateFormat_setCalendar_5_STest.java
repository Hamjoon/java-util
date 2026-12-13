package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

/**
 * Tests the {@code setCalendar(Calendar)} method of {@link SafeSimpleDateFormat}.
 */
public class SafeSimpleDateFormat_setCalendar_5_STest {

    @Test
    public void testSetCalendar() {
        // Arrange: a formatter with a pattern that includes the time‑zone offset.
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss Z");

        // Create a Calendar fixed to GMT+02:00 and set its time to the epoch (0 ms).
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("GMT+02:00"));
        cal.setTimeInMillis(0L);

        // Act: inject the calendar into the formatter.
        sdf.setCalendar(cal);

        // Format the epoch date.
        String formatted = sdf.format(new Date(0L));

        // Assert: the formatted string reflects the calendar's time‑zone (+02:00).
        assertEquals("1970-01-01 02:00:00 +0200", formatted);
    }
}
