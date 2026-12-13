package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import org.junit.Test;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class CalendarConversions_toOffsetDateTime_17_STest {

    @Test
    public void testToOffsetDateTime() {
        // Fixed instant: 2021‑01‑01T00:00:00Z (epoch millis 1609459200000)
        long epochMillis = 1609459200000L;
        OffsetDateTime expected = OffsetDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), ZoneOffset.UTC);

        // 1️⃣ Convert a Calendar (UTC) → OffsetDateTime
        Calendar utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utcCal.setTimeInMillis(epochMillis);
        OffsetDateTime fromCal = CalendarConversions.toOffsetDateTime(utcCal, null);
        assertEquals("Calendar conversion failed", expected, fromCal);

        // 2️⃣ Convert a java.util.Date → OffsetDateTime (treated as UTC)
        // CalendarConversions expects a Calendar, so wrap the Date in a Calendar first.
        Date date = new Date(epochMillis);
        Calendar dateCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        dateCal.setTime(date);
        OffsetDateTime fromDate = CalendarConversions.toOffsetDateTime(dateCal, null);
        assertEquals("Date conversion failed", expected, fromDate);

        // 3️⃣ Convert a java.time.Instant → OffsetDateTime (should keep the same instant, UTC offset)
        Instant instant = Instant.ofEpochMilli(epochMillis);
        OffsetDateTime fromInstant = CalendarConversions.toOffsetDateTime(instant, null);
        assertEquals("Instant conversion failed", expected, fromInstant);
    }
}
