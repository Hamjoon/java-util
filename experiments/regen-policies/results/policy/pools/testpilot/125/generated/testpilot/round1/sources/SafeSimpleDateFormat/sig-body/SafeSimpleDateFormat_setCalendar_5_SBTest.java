package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

/**
 * Tests the {@code setCalendar(Calendar)} method of {@link SafeSimpleDateFormat}.
 * The method should delegate to the underlying {@link java.text.SimpleDateFormat}
 * and cause subsequent formatting operations to use the supplied {@link Calendar}
 * (including its {@link TimeZone}).
 */
public class SafeSimpleDateFormat_setCalendar_5_SBTest {

    @Test
    public void testSetCalendar() {
        // Arrange: a format that includes the time‑zone offset.
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss Z");

        // Create a Calendar fixed at the epoch (1970‑01‑01T00:00:00Z) but with a +02:00 time‑zone.
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("GMT+02:00"));
        cal.setTimeInMillis(0L); // epoch

        // Act: set the calendar on the SafeSimpleDateFormat and format the epoch date.
        sdf.setCalendar(cal);
        String formatted = sdf.format(new Date(0L));

        // Assert: the formatted string reflects the +02:00 offset supplied by the calendar.
        assertEquals("1970-01-01 02:00:00 +0200", formatted);
    }
}
