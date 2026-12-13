package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.util.GregorianCalendar;
import java.util.TimeZone;

public class CalendarConversions_toInstant_8_SBTest {

    @Test
    public void testToInstant() {
        // Arrange: a known point in time
        long epochMilli = 1_600_000_000_000L; // 2020-09-13T12:26:40Z
        GregorianCalendar calendar = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        calendar.setTimeInMillis(epochMilli);

        // Act: convert using CalendarConversions
        Instant result = CalendarConversions.toInstant(calendar, null);

        // Assert: the Instant matches the expected epoch milli
        assertEquals(Instant.ofEpochMilli(epochMilli), result);

        // Additional check: passing a non‑Calendar should throw ClassCastException
        try {
            CalendarConversions.toInstant("not a calendar", null);
            fail("Expected ClassCastException when passing a non‑Calendar object");
        } catch (ClassCastException expected) {
            // expected path – test passes
        }
    }
}
