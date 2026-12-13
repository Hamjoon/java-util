package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Date;
import java.util.TimeZone;

/**
 * Tests the {@code setTimeZone(TimeZone)} method of {@link SafeSimpleDateFormat}.
 */
public class SafeSimpleDateFormat_setTimeZone_4_SBTest {

    @Test
    public void testSetTimeZone() {
        // Arrange: a formatter that prints the full date, time and numeric zone offset.
        SafeSimpleDateFormat formatter = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss Z");
        Date epoch = new Date(0L); // 1970-01-01 00:00:00 UTC

        // Act & Assert 1: set UTC and verify output.
        TimeZone utc = TimeZone.getTimeZone("UTC");
        formatter.setTimeZone(utc);
        String utcResult = formatter.format(epoch);
        // Expected: "1970-01-01 00:00:00 +0000"
        assertThat("UTC formatting should end with +0000", utcResult, Matchers.endsWith(" +0000"));
        assertThat("UTC formatting should start with 1970-01-01 00:00:00", utcResult,
                Matchers.startsWith("1970-01-01 00:00:00"));

        // Act & Assert 2: set Pacific Standard Time (America/Los_Angeles) and verify output.
        TimeZone pst = TimeZone.getTimeZone("America/Los_Angeles");
        formatter.setTimeZone(pst);
        String pstResult = formatter.format(epoch);
        // At epoch, PST offset is -0800, so local time is 1969-12-31 16:00:00 -0800
        assertThat("PST formatting should end with -0800", pstResult, Matchers.endsWith(" -0800"));
        assertThat("PST formatting should start with 1969-12-31 16:00:00", pstResult,
                Matchers.startsWith("1969-12-31 16:00:00"));
    }
}
