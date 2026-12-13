package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;

import java.time.*;
import java.util.Date;

import static org.junit.Assert.*;

public class DateUtilities_parseDate_1_SDTest {

    @Test
    public void testParseDate() {
        // null and empty strings should return null
        assertNull(DateUtilities.parseDate(null));
        assertNull(DateUtilities.parseDate(""));

        // Simple date (no time, no zone) – should be interpreted as start‑of‑day in the system default zone
        String simpleDate = "2020-01-01";
        Date expectedSimple = Date.from(
                LocalDate.of(2020, 1, 1)
                        .atStartOfDay(ZoneId.systemDefault())
                        .toInstant());
        assertEquals(expectedSimple, DateUtilities.parseDate(simpleDate));

        // ISO‑8601 UTC date‑time (ends with 'Z')
        String isoUtc = "2020-01-01T12:34:56Z";
        Date expectedUtc = Date.from(Instant.parse("2020-01-01T12:34:56Z"));
        assertEquals(expectedUtc, DateUtilities.parseDate(isoUtc));

        // ISO‑8601 date‑time with a positive offset (+02:00)
        // The instant represented is 2 hours earlier than the local time shown.
        String isoOffset = "2020-01-01T12:34:56+02:00";
        Date expectedOffset = Date.from(Instant.parse("2020-01-01T10:34:56Z"));
        assertEquals(expectedOffset, DateUtilities.parseDate(isoOffset));

        // Date‑time without a zone – should be parsed using the system default zone
        String noZone = "2020-01-01 12:34:56";
        LocalDateTime ldt = LocalDateTime.of(2020, 1, 1, 12, 34, 56);
        Date expectedNoZone = Date.from(ldt.atZone(ZoneId.systemDefault()).toInstant());
        assertEquals(expectedNoZone, DateUtilities.parseDate(noZone));
    }
}
