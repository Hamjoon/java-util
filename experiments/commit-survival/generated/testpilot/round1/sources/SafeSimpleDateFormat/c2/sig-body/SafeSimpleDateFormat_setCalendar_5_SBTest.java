package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import java.util.Date;

/**
 * Tests the {@code setCalendar(Calendar)} method of {@link SafeSimpleDateFormat}.
 * The test verifies that the calendar (including its time‑zone) set on the
 * {@code SafeSimpleDateFormat} instance is used when formatting a date.
 */
public class SafeSimpleDateFormat_setCalendar_5_SBTest {

    @Test
    public void testSetCalendar() {
        // Arrange: create a calendar with a known time‑zone (GMT+02:00)
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");
        Calendar calendar = new GregorianCalendar(tz);
        // Ensure the calendar is anchored at the epoch (1970‑01‑01T00:00:00Z)
        calendar.setTimeInMillis(0L);

        // Create the SafeSimpleDateFormat with a pattern that includes the zone offset
        SafeSimpleDateFormat safeFormat = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss Z");

        // Act: set the custom calendar and format the epoch date
        safeFormat.setCalendar(calendar);
        String formatted = safeFormat.format(new Date(0L));

        // Assert: the formatted string must end with the expected offset "+0200"
        // (SimpleDateFormat prints the offset without a colon)
        assertThat("Formatted date should reflect the calendar's time‑zone offset",
                formatted, Matchers.endsWith("+0200"));
    }
}
