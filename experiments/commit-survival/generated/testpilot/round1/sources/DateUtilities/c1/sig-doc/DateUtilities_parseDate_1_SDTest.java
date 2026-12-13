package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

import static org.junit.Assert.*;

public class DateUtilities_parseDate_1_SDTest {

    @Test
    public void testParseDate() {
        // 1. null and empty strings should return null
        assertNull("parseDate(null) should return null", DateUtilities.parseDate(null));
        assertNull("parseDate(\"\") should return null", DateUtilities.parseDate(""));

        // 2. ISO‑8601 instant with explicit UTC zone should be parsed exactly
        String isoInstant = "2023-01-02T03:04:05Z";
        Date expectedInstant = Date.from(Instant.parse(isoInstant));
        Date actualInstant = DateUtilities.parseDate(isoInstant);
        assertNotNull("parseDate should not return null for a valid ISO instant", actualInstant);
        assertEquals("ISO instant parsing failed", expectedInstant.getTime(), actualInstant.getTime());

        // 3. Date without time component should be interpreted as start‑of‑day in the system default zone
        String simpleDate = "2023-01-02";
        ZoneId systemZone = ZoneId.systemDefault();
        long expectedStartOfDay = LocalDate.parse(simpleDate)
                                            .atStartOfDay(systemZone)
                                            .toInstant()
                                            .toEpochMilli();
        Date actualStartOfDay = DateUtilities.parseDate(simpleDate);
        assertNotNull("parseDate should not return null for a simple date string", actualStartOfDay);
        assertEquals("Simple date should be parsed as start‑of‑day in system default zone",
                     expectedStartOfDay, actualStartOfDay.getTime());

        // 4. Excess content should cause an IllegalArgumentException
        String badInput = "2023-01-02 extra text";
        try {
            DateUtilities.parseDate(badInput);
            fail("Expected IllegalArgumentException for input with excess content");
        } catch (IllegalArgumentException e) {
            // expected – test passes
        }
    }
}
