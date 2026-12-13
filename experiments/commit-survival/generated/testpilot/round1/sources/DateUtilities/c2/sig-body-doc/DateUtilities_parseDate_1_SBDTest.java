package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.*;
import java.util.Date;

public class DateUtilities_parseDate_1_SBDTest {

    @Test
    public void testParseDate() {
        // 1. ISO‑8601 UTC format – should be parsed to the exact instant.
        String utcString = "2023-08-15T12:34:56Z";
        Date utcDate = DateUtilities.parseDate(utcString);
        assertNotNull("UTC date should not be null", utcDate);
        Instant expectedUtcInstant = Instant.parse(utcString);
        assertEquals("UTC instant mismatch", Date.from(expectedUtcInstant), utcDate);

        // 2. ISO‑8601 without zone – should be interpreted using the system default zone.
        String localString = "2023-08-15T12:34:56";
        Date localDate = DateUtilities.parseDate(localString);
        assertNotNull("Local date should not be null", localDate);
        LocalDateTime ldt = LocalDateTime.parse(localString);
        ZonedDateTime zdt = ldt.atZone(ZoneId.systemDefault());
        Instant expectedLocalInstant = zdt.toInstant();
        assertEquals("Local instant (system default zone) mismatch", Date.from(expectedLocalInstant), localDate);

        // 3. Null and empty input – should return null.
        assertNull("Null input should return null", DateUtilities.parseDate(null));
        assertNull("Empty string input should return null", DateUtilities.parseDate(""));
        assertNull("Blank string input should return null", DateUtilities.parseDate("   "));
    }
}
