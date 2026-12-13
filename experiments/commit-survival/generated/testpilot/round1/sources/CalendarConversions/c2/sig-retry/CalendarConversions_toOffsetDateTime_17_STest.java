package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

public class CalendarConversions_toOffsetDateTime_17_STest {

    @Test
    public void testToOffsetDateTime_NullInput() {
        // The current implementation of CalendarConversions.toOffsetDateTime does not
        // accept a null Calendar and throws a NullPointerException.  Verify that
        // behaviour rather than expecting a null return value.
        assertThrows(NullPointerException.class,
                () -> CalendarConversions.toOffsetDateTime(null, null));
    }

    @Test
    public void testToOffsetDateTime_WithValidCalendar() {
        // 1. Convert a Calendar with a known time‑zone and instant
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");          // offset +02:00
        Calendar cal = new GregorianCalendar(tz);
        cal.set(2023, Calendar.JANUARY, 15, 10, 30, 45);        // 2023‑01‑15T10:30:45
        cal.set(Calendar.MILLISECOND, 123);                     // +0.123 seconds
        cal.setLenient(false);

        OffsetDateTime actual = CalendarConversions.toOffsetDateTime(cal, null);

        // Build the expected OffsetDateTime from the same instant and offset
        Instant instant = Instant.ofEpochMilli(cal.getTimeInMillis());
        OffsetDateTime expected = OffsetDateTime.ofInstant(instant, ZoneOffset.ofHours(2));

        assertEquals("The OffsetDateTime produced from Calendar does not match the expected value",
                     expected, actual);
    }
}
