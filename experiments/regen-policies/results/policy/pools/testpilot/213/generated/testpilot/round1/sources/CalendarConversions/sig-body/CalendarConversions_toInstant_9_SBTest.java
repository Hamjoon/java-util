package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.util.Calendar;
import java.util.GregorianCalendar;

public class CalendarConversions_toInstant_9_SBTest {

    @Test
    public void testToInstant() {
        // Arrange: create a GregorianCalendar set to a known instant (UTC)
        Instant expectedInstant = Instant.parse("2020-01-02T03:04:05Z");
        Calendar calendar = new GregorianCalendar();
        calendar.setTimeInMillis(expectedInstant.toEpochMilli());

        // Act: invoke the method under test
        Instant actualInstant = CalendarConversions.toInstant(calendar, null);

        // Assert: the returned Instant matches the calendar's instant
        assertEquals("The Instant returned by toInstant should match the calendar's instant",
                     expectedInstant, actualInstant);

        // Verify that a non‑Calendar argument results in a ClassCastException
        try {
            CalendarConversions.toInstant("not a calendar", null);
            fail("Expected ClassCastException when passing a non‑Calendar object");
        } catch (ClassCastException e) {
            // Expected exception – test passes
        }
    }
}
