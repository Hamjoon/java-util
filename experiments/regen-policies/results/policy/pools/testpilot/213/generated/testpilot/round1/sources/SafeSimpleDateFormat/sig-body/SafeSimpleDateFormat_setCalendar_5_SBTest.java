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
public class SafeSimpleDateFormat_setCalendar_5_SBTest {

    @Test
    public void testSetCalendar() {
        // Arrange: create a SafeSimpleDateFormat with a pattern that includes a timezone offset.
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss Z");

        // Create a Calendar that uses GMT+02:00 and set its time to the epoch (1970‑01‑01 00:00:00 UTC).
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");
        Calendar cal = Calendar.getInstance(tz);
        cal.setTimeInMillis(0L); // epoch

        // Act: set the calendar on the SafeSimpleDateFormat and format the epoch date.
        sdf.setCalendar(cal);
        String formatted = sdf.format(new Date(0L));

        // Assert: the formatted string should reflect the GMT+02:00 offset (02:00:00 +0200).
        assertEquals("1970-01-01 02:00:00 +0200", formatted);
    }
}
