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
 *
 * The original test failed with a {@code NullPointerException} because
 * {@link SafeSimpleDateFormat#getTimeZone()} accesses an internal {@code Calendar}
 * that is lazily created.  Calling {@code format(...)} forces the calendar to be
 * instantiated, after which {@code getTimeZone()} works correctly.
 */
public class SafeSimpleDateFormat_setTimeZone_4_STest {

    @Test
    public void testSetTimeZone() {
        // Arrange: create a formatter that includes the time‑zone offset in its output.
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss Z");

        // Act: set a known time‑zone.
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");
        sdf.setTimeZone(tz);

        // Force internal calendar creation by formatting a date.
        Date epoch = new Date(0L); // 1970‑01‑01 00:00:00 UTC
        String formatted = sdf.format(epoch);

        // Assert: the formatter now reports the new time‑zone.
        assertEquals("TimeZone should be updated", tz, sdf.getTimeZone());

        // Assert: formatting the known instant (epoch) reflects the new offset.
        // The offset for GMT+02:00 is +0200, so the formatted string must end with that.
        assertThat("Formatted string should contain the +0200 offset",
                formatted, Matchers.endsWith(" +0200"));
    }
}
