package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.LocalDateTime;

/**
 * Tests for {@link DateUtilities#parseDate(String, ZoneId, boolean)}.
 */
public class DateUtilities_parseDate_2_STest {

    @Test
    public void testParseDate() {
        // 1. ISO‑8601 string that already contains a zone offset.
        String isoWithOffset = "2023-03-15T12:34:56+02:00";
        ZoneId defaultZone = ZoneId.of("UTC");               // should be ignored because the string has its own offset
        ZonedDateTime zdtWithOffset = DateUtilities.parseDate(isoWithOffset, defaultZone, false);

        assertEquals("Offset should be +02:00", ZoneOffset.ofHours(2), zdtWithOffset.getOffset());
        assertEquals(2023, zdtWithOffset.getYear());
        assertEquals(3,    zdtWithOffset.getMonthValue());
        assertEquals(15,   zdtWithOffset.getDayOfMonth());
        assertEquals(12,   zdtWithOffset.getHour());
        assertEquals(34,   zdtWithOffset.getMinute());
        assertEquals(56,   zdtWithOffset.getSecond());

        // 2. ISO‑8601 string without any zone information – the supplied default zone must be applied.
        String isoWithoutOffset = "2023-03-15T08:00:00";
        ZoneId nyZone = ZoneId.of("America/New_York");
        ZonedDateTime zdtWithoutOffset = DateUtilities.parseDate(isoWithoutOffset, nyZone, true);

        assertEquals("Zone should be the supplied default zone", nyZone, zdtWithoutOffset.getZone());
        LocalDateTime expectedLocal = LocalDateTime.of(2023, 3, 15, 8, 0, 0);
        assertEquals("Local date‑time should match the input string", expectedLocal, zdtWithoutOffset.toLocalDateTime());

        // 3. Verify that the boolean flag does not alter normal parsing when a full date‑time is supplied.
        //    (The flag is intended to reject pure date strings; we confirm it still parses a full date‑time.)
        String fullDateTime = "2022-12-31T23:59:59Z";
        ZonedDateTime zdtFull = DateUtilities.parseDate(fullDateTime, ZoneId.of("Europe/Paris"), true);
        assertEquals("Parsed offset should be UTC (Z)", ZoneOffset.UTC, zdtFull.getOffset());
        assertEquals(2022, zdtFull.getYear());
        assertEquals(12,   zdtFull.getMonthValue());
        assertEquals(31,   zdtFull.getDayOfMonth());
        assertEquals(23,   zdtFull.getHour());
        assertEquals(59,   zdtFull.getMinute());
        assertEquals(59,   zdtFull.getSecond());
    }
}
