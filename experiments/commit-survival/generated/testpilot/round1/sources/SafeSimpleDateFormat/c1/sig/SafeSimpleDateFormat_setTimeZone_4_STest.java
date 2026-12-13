package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;
import java.util.TimeZone;

/**
 * Tests for {@link SafeSimpleDateFormat#setTimeZone(TimeZone)}.
 */
public class SafeSimpleDateFormat_setTimeZone_4_STest {

    @Test
    public void testSetTimeZone() {
        // Arrange: a known epoch date and a format that includes the time‑zone offset.
        Date epoch = new Date(0L); // 1970‑01‑01 00:00:00 GMT
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss Z");

        // Act & Assert 1: UTC time‑zone should produce a +0000 offset.
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        String utcResult = sdf.format(epoch);
        assertEquals("1970-01-01 00:00:00 +0000", utcResult);

        // Act & Assert 2: America/Los_Angeles (PST) at epoch is UTC‑8, so the date rolls back to the previous day.
        sdf.setTimeZone(TimeZone.getTimeZone("America/Los_Angeles"));
        String laResult = sdf.format(epoch);
        assertEquals("1969-12-31 16:00:00 -0800", laResult);

        // Act & Assert 3: Passing a null TimeZone should throw NullPointerException (mirroring SimpleDateFormat behavior).
        try {
            sdf.setTimeZone(null);
            fail("Expected NullPointerException when setting null TimeZone");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
