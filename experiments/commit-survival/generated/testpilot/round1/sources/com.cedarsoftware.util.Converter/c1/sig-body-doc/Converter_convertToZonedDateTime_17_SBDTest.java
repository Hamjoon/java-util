package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;

/**
 * Tests for {@link Converter#convertToZonedDateTime(Object)}.
 */
public class Converter_convertToZonedDateTime_17_SBDTest {

    @Test
    public void testConvertToZonedDateTime() {
        // 1. Null input should return null.
        assertNull("Null input must produce null", Converter.convertToZonedDateTime(null));

        // 2. ISO‑8601 zoned date‑time string.
        String isoString = "2023-03-25T10:15:30+01:00[Europe/Paris]";
        ZonedDateTime expectedFromString = ZonedDateTime.parse(isoString);
        assertEquals("String conversion failed",
                expectedFromString,
                Converter.convertToZonedDateTime(isoString));

        // 3. java.util.Date (epoch) – should be converted using the system default zone.
        Date epochDate = new Date(0L); // 1970‑01‑01T00:00:00Z
        ZonedDateTime expectedFromDate = ZonedDateTime.ofInstant(epochDate.toInstant(), ZoneId.systemDefault());
        assertEquals("Date conversion failed",
                expectedFromDate,
                Converter.convertToZonedDateTime(epochDate));

        // 4. java.time.Instant – also converted using the system default zone.
        Instant instant = Instant.ofEpochSecond(123_456_789L);
        ZonedDateTime expectedFromInstant = ZonedDateTime.ofInstant(instant, ZoneId.systemDefault());
        assertEquals("Instant conversion failed",
                expectedFromInstant,
                Converter.convertToZonedDateTime(instant));
    }
}
