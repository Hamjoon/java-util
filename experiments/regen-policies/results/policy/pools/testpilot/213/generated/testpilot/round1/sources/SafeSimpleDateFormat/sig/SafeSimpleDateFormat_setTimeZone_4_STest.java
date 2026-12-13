package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Date;
import java.util.TimeZone;

/**
 * Tests for {@link SafeSimpleDateFormat#setTimeZone(TimeZone)}.
 */
public class SafeSimpleDateFormat_setTimeZone_4_STest {

    @Test
    public void testSetTimeZone() {
        // Arrange: a known instant (the epoch) and a formatter with a pattern that includes the zone offset.
        Date epoch = new Date(0L);
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss Z");

        // Act & Assert: set UTC and verify the formatted string.
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        String utcResult = sdf.format(epoch);
        // Expected: 1970-01-01 00:00:00 +0000
        assertThat("UTC formatting should match expected pattern",
                utcResult, Matchers.equalTo("1970-01-01 00:00:00 +0000"));

        // Act & Assert: set America/Los_Angeles (PST) and verify the formatted string.
        // At the epoch (1970‑01‑01) Los Angeles was on standard time (UTC‑08:00).
        sdf.setTimeZone(TimeZone.getTimeZone("America/Los_Angeles"));
        String laResult = sdf.format(epoch);
        // Expected: 1969-12-31 16:00:00 -0800
        assertThat("Los Angeles formatting should reflect PST offset",
                laResult, Matchers.equalTo("1969-12-31 16:00:00 -0800"));
    }
}
