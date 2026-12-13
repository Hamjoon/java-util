package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.time.Instant;
import java.util.Date;

/**
 * Tests for {@link StringConversions#toZonedDateTime(Object, Converter)}.
 */
public class StringConversions_toZonedDateTime_33_STest {

    @Test
    public void testToZonedDateTime() {
        // 1. Convert an ISO‑8601 string (UTC) to ZonedDateTime
        String isoString = "2023-01-02T03:04:05Z";
        ZonedDateTime expectedFromString = ZonedDateTime.parse(isoString);
        ZonedDateTime actualFromString = StringConversions.toZonedDateTime(isoString, (Converter) null);
        assertEquals("String conversion failed", expectedFromString, actualFromString);

        // 2. Convert a java.util.Date (instant) to ZonedDateTime using the system default zone
        Date date = Date.from(Instant.parse("2023-01-02T03:04:05Z"));
        ZonedDateTime expectedFromDate = ZonedDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
        ZonedDateTime actualFromDate = StringConversions.toZonedDateTime(date, (Converter) null);
        assertEquals("Date conversion failed", expectedFromDate, actualFromDate);

        // 3. Pass an already‑ZonedDateTime instance – the method should return the same value (or an equal one)
        ZonedDateTime now = ZonedDateTime.now();
        ZonedDateTime actualFromZdt = StringConversions.toZonedDateTime(now, (Converter) null);
        assertEquals("ZonedDateTime instance conversion failed", now, actualFromZdt);
    }
}
