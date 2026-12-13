package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

import static org.junit.Assert.assertEquals;

public class DateUtilities_parseDate_2_SBTest {

    @Test
    public void testParseDate() {
        // Default zone used when the input string does not contain a zone
        ZoneId utc = ZoneId.of("UTC");

        // -----------------------------------------------------------------
        // 1) ISO‑8601 date‑time with explicit offset
        // -----------------------------------------------------------------
        String iso = "2023-08-15T13:45:30.123+02:00";
        ZonedDateTime actualIso = DateUtilities.parseDate(iso, utc, true);
        ZonedDateTime expectedIso = ZonedDateTime.of(
                2023, 8, 15,
                13, 45, 30,
                123_000_000,               // nanoseconds (123 ms)
                ZoneOffset.ofHours(2));    // +02:00 offset from the string
        assertEquals("ISO‑8601 parsing with offset failed", expectedIso, actualIso);

        // -----------------------------------------------------------------
        // 2) Epoch‑millisecond string (all‑digits) – should use the default zone
        // -----------------------------------------------------------------
        String epoch = "1692103530123"; // 2023‑08‑15T11:45:30.123Z
        ZonedDateTime actualEpoch = DateUtilities.parseDate(epoch, utc, true);
        ZonedDateTime expectedEpoch = Instant.ofEpochMilli(Long.parseLong(epoch)).atZone(utc);
        assertEquals("Epoch‑millisecond parsing failed", expectedEpoch, actualEpoch);
    }
}
