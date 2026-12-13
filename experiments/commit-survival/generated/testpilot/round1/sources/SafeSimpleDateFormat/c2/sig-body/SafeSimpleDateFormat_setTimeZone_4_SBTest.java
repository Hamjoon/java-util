package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Date;
import java.util.TimeZone;

/**
 * Tests for {@link SafeSimpleDateFormat#setTimeZone(TimeZone)}.
 */
public class SafeSimpleDateFormat_setTimeZone_4_SBTest {

    @Test
    public void testSetTimeZone() {
        // Use a pattern that includes the time‑zone offset so we can verify it.
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss Z");

        // Epoch (1970‑01‑01 00:00:00 UTC) is a convenient, deterministic instant.
        Date epoch = new Date(0L);

        // 1. Set UTC and verify the formatted string reflects UTC.
        TimeZone utc = TimeZone.getTimeZone("UTC");
        sdf.setTimeZone(utc);
        String utcResult = sdf.format(epoch);
        assertEquals("1970-01-01 00:00:00 +0000", utcResult);

        // 2. Change to America/Los_Angeles (PST) and verify the offset changes.
        TimeZone pst = TimeZone.getTimeZone("America/Los_Angeles");
        sdf.setTimeZone(pst);
        String pstResult = sdf.format(epoch);
        // On 1970‑01‑01 Los Angeles was on standard time (UTC‑08:00).
        assertEquals("1969-12-31 16:00:00 -0800", pstResult);
    }
}
