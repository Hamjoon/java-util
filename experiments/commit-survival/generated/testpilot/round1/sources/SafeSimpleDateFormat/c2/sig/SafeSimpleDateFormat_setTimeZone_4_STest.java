package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Date;
import java.util.TimeZone;

/**
 * Tests the {@code setTimeZone(TimeZone)} method of {@link SafeSimpleDateFormat}.
 */
public class SafeSimpleDateFormat_setTimeZone_4_STest {

    @Test
    public void testSetTimeZone() {
        // Arrange: a formatter with a pattern that includes the time‑zone offset.
        String pattern = "yyyy-MM-dd HH:mm:ss Z";
        SafeSimpleDateFormat formatter = new SafeSimpleDateFormat(pattern);
        Date epoch = new Date(0L); // 1970‑01‑01 00:00:00 UTC

        // Act & Assert: set UTC and verify the formatted output.
        TimeZone utc = TimeZone.getTimeZone("UTC");
        formatter.setTimeZone(utc);
        String utcResult = formatter.format(epoch);
        assertEquals("1970-01-01 00:00:00 +0000", utcResult);

        // Act & Assert: set a different zone (America/Los_Angeles) and verify the output.
        // On 1970‑01‑01 Los Angeles was UTC‑08:00 (standard time, no DST).
        TimeZone la = TimeZone.getTimeZone("America/Los_Angeles");
        formatter.setTimeZone(la);
        String laResult = formatter.format(epoch);
        assertEquals("1969-12-31 16:00:00 -0800", laResult);
    }
}
