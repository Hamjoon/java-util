package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

/**
 * Tests the {@code setCalendar(Calendar)} method of {@link SafeSimpleDateFormat}.
 * The test verifies that after setting a custom {@link Calendar} (with a specific
 * {@link TimeZone}), the formatter uses that calendar's time‑zone when formatting
 * dates.
 */
public class SafeSimpleDateFormat_setCalendar_5_STest {

    @Test
    public void testSetCalendar() {
        // Fixed instant: 2020‑01‑01 00:00:00 UTC
        long epochMillis = 1577836800000L;
        Date instant = new Date(epochMillis);

        // Formatter with explicit UTC time‑zone to have a deterministic baseline
        SafeSimpleDateFormat fmt = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss Z");
        fmt.setTimeZone(TimeZone.getTimeZone("UTC"));
        String utcResult = fmt.format(instant);
        assertEquals("2020-01-01 00:00:00 +0000", utcResult);

        // Create a Calendar in America/New_York (UTC‑5 in winter)
        Calendar nyCal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
        nyCal.setTimeInMillis(epochMillis); // same instant

        // Apply the calendar to the formatter
        fmt.setCalendar(nyCal);

        // The formatter should now honour the New York time‑zone
        String nyResult = fmt.format(instant);
        // 2020‑01‑01 00:00:00 UTC == 2019‑12‑31 19:00:00 EST (UTC‑5)
        assertEquals("2019-12-31 19:00:00 -0500", nyResult);
    }
}
