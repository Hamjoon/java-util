package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

public class CalendarConversions_toOffsetDateTime_17_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Create a Calendar in a known time‑zone (America/New_York) on a date that is not in DST
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        Calendar cal = new GregorianCalendar(tz);
        cal.set(Calendar.YEAR, 2022);
        cal.set(Calendar.MONTH, Calendar.JANUARY); // 0‑based month
        cal.set(Calendar.DAY_OF_MONTH, 15);
        cal.set(Calendar.HOUR_OF_DAY, 12);
        cal.set(Calendar.MINUTE, 30);
        cal.set(Calendar.SECOND, 45);
        cal.set(Calendar.MILLISECOND, 0);
        cal.clear(Calendar.ZONE_OFFSET);
        cal.clear(Calendar.DST_OFFSET);
        cal.setTimeInMillis(cal.getTimeInMillis()); // normalize internal fields

        // Perform the conversion
        OffsetDateTime result = CalendarConversions.toOffsetDateTime(cal, null);

        // Expected offset for New York on 2022‑01‑15 is -05:00 (standard time)
        ZoneOffset expectedOffset = ZoneOffset.ofHours(-5);
        assertEquals("Offset should be -05:00", expectedOffset, result.getOffset());

        // Verify the date‑time components match the calendar fields
        assertEquals(2022, result.getYear());
        assertEquals(1, result.getMonthValue()); // January
        assertEquals(15, result.getDayOfMonth());
        assertEquals(12, result.getHour());
        assertEquals(30, result.getMinute());
        assertEquals(45, result.getSecond());
        assertEquals(0, result.getNano());

        // Verify the instant (epoch‑millis) is identical
        assertEquals(cal.getTimeInMillis(), result.toInstant().toEpochMilli());
    }
}
