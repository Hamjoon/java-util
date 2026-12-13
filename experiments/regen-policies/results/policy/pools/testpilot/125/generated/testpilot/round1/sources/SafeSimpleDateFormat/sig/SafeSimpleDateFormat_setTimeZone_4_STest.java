package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.TimeZone;
import java.util.Date;

/**
 * Tests the {@code setTimeZone(TimeZone)} method of {@link SafeSimpleDateFormat}.
 */
public class SafeSimpleDateFormat_setTimeZone_4_STest {

    @Test
    public void testSetTimeZone() {
        // Arrange: create a formatter that includes the time‑zone offset in its output.
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss Z");

        // Act: set a known time‑zone.
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");
        sdf.setTimeZone(tz);

        // Assert: the formatter reports the new time‑zone.
        assertEquals("TimeZone should be updated", tz, sdf.getTimeZone());

        // Assert: formatting a known instant (epoch) reflects the new offset.
        Date epoch = new Date(0L); // 1970‑01‑01 00:00:00 UTC
        String formatted = sdf.format(epoch);
        // The offset for GMT+02:00 is +0200, so the formatted string must end with that.
        assertThat("Formatted string should contain the +0200 offset",
                formatted, Matchers.endsWith(" +0200"));
    }
}
