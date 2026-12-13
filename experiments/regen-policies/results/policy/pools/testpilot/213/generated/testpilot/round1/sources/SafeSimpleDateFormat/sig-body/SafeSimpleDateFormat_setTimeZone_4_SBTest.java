package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;
import java.util.TimeZone;

public class SafeSimpleDateFormat_setTimeZone_4_SBTest {

    @Test
    public void testSetTimeZone() {
        // Pattern includes a timezone offset so we can verify the effect of setTimeZone
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss Z");

        // 1. Set to UTC and verify formatting
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        String utcResult = sdf.format(new Date(0L)); // epoch start
        assertEquals("1970-01-01 00:00:00 +0000", utcResult);

        // 2. Change to America/New_York (EST at epoch) and verify formatting changes accordingly
        sdf.setTimeZone(TimeZone.getTimeZone("America/New_York"));
        String nyResult = sdf.format(new Date(0L));
        // At 1970‑01‑01 00:00:00 UTC, New York is UTC‑5, so the local time is 1969‑12‑31 19:00:00 -0500
        assertEquals("1969-12-31 19:00:00 -0500", nyResult);
    }
}
