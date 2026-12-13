package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;
import java.util.TimeZone;

/**
 * Tests the {@code setTimeZone(TimeZone)} method of {@link SafeSimpleDateFormat}.
 * The test verifies that the formatter respects the supplied time‑zone when formatting a date.
 */
public class SafeSimpleDateFormat_setTimeZone_4_SBTest {

    @Test
    public void testSetTimeZone() {
        // Arrange: a formatter with a pattern that includes the time‑zone offset
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss Z");

        // Use the epoch (1970‑01‑01 00:00:00 UTC) as a deterministic reference point
        Date epoch = new Date(0L);

        // Act & Assert 1: UTC time‑zone
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        String utcResult = sdf.format(epoch);
        assertEquals("1970-01-01 00:00:00 +0000", utcResult);

        // Act & Assert 2: America/Los_Angeles (PST) time‑zone.
        // At the epoch date, Los Angeles was on standard time (UTC‑08:00)
        sdf.setTimeZone(TimeZone.getTimeZone("America/Los_Angeles"));
        String laResult = sdf.format(epoch);
        assertEquals("1969-12-31 16:00:00 -0800", laResult);
    }
}
