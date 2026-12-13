package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;

import static org.junit.Assert.*;

public class Converter_convertToCalendar_19_STest {

    @Test
    public void testConvertToCalendar() {
        // 1. Convert java.util.Date
        Date date = new Date(1609459200000L); // 2021‑01‑01T00:00:00Z
        Calendar calFromDate = Converter.convertToCalendar(date);
        assertNotNull("Conversion from Date should not be null", calFromDate);
        assertEquals("Calendar time should match Date time", date.getTime(), calFromDate.getTimeInMillis());

        // 2. Convert java.time.LocalDateTime (uses system default zone)
        LocalDateTime ldt = LocalDateTime.of(2021, 1, 2, 3, 4, 5);
        Calendar calFromLdt = Converter.convertToCalendar(ldt);
        assertNotNull("Conversion from LocalDateTime should not be null", calFromLdt);
        long expectedLdtMillis = ldt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        assertEquals("Calendar time should match LocalDateTime time", expectedLdtMillis, calFromLdt.getTimeInMillis());

        // 3. Convert ISO‑8601 String
        String iso = "2021-03-04T05:06:07Z";
        Calendar calFromString = Converter.convertToCalendar(iso);
        assertNotNull("Conversion from ISO‑8601 String should not be null", calFromString);
        long expectedStringMillis = Instant.parse(iso).toEpochMilli();
        assertEquals("Calendar time should match parsed String time", expectedStringMillis, calFromString.getTimeInMillis());

        // 4. Convert null (should return null, not throw)
        assertNull("Conversion of null should return null", Converter.convertToCalendar(null));
    }
}
