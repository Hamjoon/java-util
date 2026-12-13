package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import java.util.Date;
import java.util.Locale;
import java.text.SimpleDateFormat;

/**
 * Tests the {@code setCalendar(Calendar)} method of {@link SafeSimpleDateFormat}.
 */
public class SafeSimpleDateFormat_setCalendar_5_STest {

    @Test
    public void testSetCalendar() {
        // Define a pattern that includes date and time components.
        String pattern = "yyyy-MM-dd HH:mm:ss";

        // Create a SafeSimpleDateFormat with the given pattern.
        // The pattern contains only numeric fields, so the default locale is sufficient.
        SafeSimpleDateFormat safeFormatter = new SafeSimpleDateFormat(pattern);

        // Choose a time zone that is different from the JVM default to make the effect observable.
        TimeZone testTimeZone = TimeZone.getTimeZone("America/Los_Angeles");

        // Build a Calendar instance in the test time zone and set it to the epoch (0 ms).
        Calendar testCalendar = new GregorianCalendar(testTimeZone);
        testCalendar.setTimeInMillis(0L); // 1970-01-01 00:00:00 UTC

        // Apply the calendar to the SafeSimpleDateFormat.
        safeFormatter.setCalendar(testCalendar);

        // Format the epoch date using the SafeSimpleDateFormat.
        String actual = safeFormatter.format(new Date(0L));

        // Compute the expected string using the standard SimpleDateFormat configured the same way.
        SimpleDateFormat referenceFormatter = new SimpleDateFormat(pattern, Locale.US);
        referenceFormatter.setTimeZone(testTimeZone);
        String expected = referenceFormatter.format(new Date(0L));

        // Verify that the SafeSimpleDateFormat respects the calendar's time zone.
        assertEquals("SafeSimpleDateFormat should format dates using the calendar's time zone",
                     expected, actual);
    }
}
