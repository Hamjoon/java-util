package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public class CalendarConversions_toZonedDateTime_1_SBTest {

    @Test
    public void testToZonedDateTime() {
        // ----- Happy path: a proper Calendar instance -----
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        long epochMilli = Instant.parse("2021-03-14T15:09:26Z").toEpochMilli();
        cal.setTimeInMillis(epochMilli);

        ZonedDateTime result = CalendarConversions.toZonedDateTime(cal, null);

        // Verify that the instant and zone are preserved
        assertEquals(Instant.ofEpochMilli(epochMilli), result.toInstant());
        assertEquals(ZoneId.of("UTC"), result.getZone());

        // ----- Negative path: non‑Calendar input should throw ClassCastException -----
        try {
            CalendarConversions.toZonedDateTime("not a calendar", null);
            fail("Expected ClassCastException when passing a non‑Calendar object");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
