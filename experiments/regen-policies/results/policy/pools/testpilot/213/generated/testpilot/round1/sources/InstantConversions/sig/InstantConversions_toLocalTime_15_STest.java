package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Instant;
import java.util.Date;
import java.util.TimeZone;

public class InstantConversions_toLocalTime_15_STest {

    @Test
    public void testToLocalTime() {
        // 1. Null input should return null
        assertNull(InstantConversions.toLocalTime(null, null));

        // 2. Convert a LocalDateTime – the time component should be extracted unchanged
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 10, 14, 30, 45);
        LocalTime fromLdt = InstantConversions.toLocalTime(ldt, null);
        assertEquals(LocalTime.of(14, 30, 45), fromLdt);

        // 3. Convert a java.util.Date – the conversion uses the system default time‑zone.
        //    To make the test deterministic we temporarily set the default zone to UTC.
        TimeZone originalZone = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
            Date date = Date.from(Instant.parse("2023-05-10T14:30:45Z"));
            LocalTime fromDate = InstantConversions.toLocalTime(date, null);
            assertEquals(LocalTime.of(14, 30, 45), fromDate);
        } finally {
            TimeZone.setDefault(originalZone);
        }
    }
}
