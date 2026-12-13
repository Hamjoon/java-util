package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.Date;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.Instant;

/**
 * Tests for {@link Converter#convertToCalendar(Object)}.
 */
public class Converter_convertToCalendar_20_STest {

    @Test
    public void testConvertToCalendar() {
        // 1. Convert from java.util.Date
        Date now = new Date();
        Calendar fromDate = Converter.convertToCalendar(now);
        assertNotNull("Conversion from Date should not be null", fromDate);
        // Compare epoch milliseconds rather than mixing Date and Calendar types
        assertEquals("Calendar time should match Date time",
                now.getTime(),
                fromDate.getTimeInMillis());

        // 2. Convert from ISO‑8601 String (UTC)
        String isoUtc = "2022-12-31T23:59:59Z";
        Calendar fromString = Converter.convertToCalendar(isoUtc);
        assertNotNull("Conversion from ISO‑8601 String should not be null", fromString);
        long expectedMillisString = Instant.parse(isoUtc).toEpochMilli();
        assertEquals("Calendar millis should match parsed Instant",
                expectedMillisString,
                fromString.getTimeInMillis());

        // 3. Convert from java.time.LocalDateTime (interpreted in the system default zone)
        LocalDateTime ldt = LocalDateTime.of(2021, 5, 4, 10, 20, 30);
        Calendar fromLdt = Converter.convertToCalendar(ldt);
        assertNotNull("Conversion from LocalDateTime should not be null", fromLdt);
        long expectedMillisLdt = ldt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        assertEquals("Calendar millis should match LocalDateTime in default zone",
                expectedMillisLdt,
                fromLdt.getTimeInMillis());

        // 4. Convert from an existing Calendar (should return a Calendar with the same instant)
        Calendar original = Calendar.getInstance();
        original.setTimeInMillis(123456789L);
        Calendar fromCalendar = Converter.convertToCalendar(original);
        assertNotNull("Conversion from Calendar should not be null", fromCalendar);
        assertEquals("Converted Calendar should have same millis as original",
                original.getTimeInMillis(),
                fromCalendar.getTimeInMillis());

        // 5. Convert from null (expected to return null)
        Calendar fromNull = Converter.convertToCalendar(null);
        assertNull("Conversion from null should return null", fromNull);
    }
}
