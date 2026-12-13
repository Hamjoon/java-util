package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;

import java.time.*;
import java.util.Date;

import static org.junit.Assert.*;

public class DateUtilities_parseDate_1_SBDUTest {

    @Test
    public void testParseDate() {
        ZoneId system = ZoneId.systemDefault();

        // MM/DD/YYYY (flexible separators)
        assertEquals(Date.from(LocalDate.of(2023, 12, 31).atStartOfDay(system).toInstant()),
                DateUtilities.parseDate("12-31-2023"));
        assertEquals(Date.from(LocalDate.of(2023, 12, 31).atStartOfDay(system).toInstant()),
                DateUtilities.parseDate("12/31/2023"));
        assertEquals(Date.from(LocalDate.of(2023, 12, 31).atStartOfDay(system).toInstant()),
                DateUtilities.parseDate("12.31.2023"));

        // YYYY/MM/DD (flexible separators)
        assertEquals(Date.from(LocalDate.of(2023, 12, 31).atStartOfDay(system).toInstant()),
                DateUtilities.parseDate("2023-12-31"));
        assertEquals(Date.from(LocalDate.of(2023, 12, 31).atStartOfDay(system).toInstant()),
                DateUtilities.parseDate("2023/12/31"));
        assertEquals(Date.from(LocalDate.of(2023, 12, 31).atStartOfDay(system).toInstant()),
                DateUtilities.parseDate("2023.12.31"));

        // Month Day, Year (with ordinal suffix)
        assertEquals(Date.from(LocalDate.of(2024, 1, 6).atStartOfDay(system).toInstant()),
                DateUtilities.parseDate("January 6th, 2024"));
        assertEquals(Date.from(LocalDate.of(2024, 1, 6).atStartOfDay(system).toInstant()),
                DateUtilities.parseDate("Jan 6, 2024"));

        // Day Month Year (with ordinal suffix)
        assertEquals(Date.from(LocalDate.of(2024, 1, 17).atStartOfDay(system).toInstant()),
                DateUtilities.parseDate("17th January 2024"));
        assertEquals(Date.from(LocalDate.of(2024, 1, 17).atStartOfDay(system).toInstant()),
                DateUtilities.parseDate("17 Jan 2024"));

        // Year Month Day
        assertEquals(Date.from(LocalDate.of(2024, 1, 31).atStartOfDay(system).toInstant()),
                DateUtilities.parseDate("2024 January 31st"));
        assertEquals(Date.from(LocalDate.of(2024, 1, 31).atStartOfDay(system).toInstant()),
                DateUtilities.parseDate("2024 Jan 31"));

        // Full Unix format with explicit timezone (EST)
        ZoneId est = ZoneId.of("EST", ZoneId.SHORT_IDS); // maps to America/New_York
        ZonedDateTime zdt = ZonedDateTime.of(2024, 1, 6, 11, 6, 10, 0, est);
        assertEquals(Date.from(zdt.toInstant()),
                DateUtilities.parseDate("Sat Jan 6 11:06:10 EST 2024"));

        // Null and empty input should return null
        assertNull(DateUtilities.parseDate(null));
        assertNull(DateUtilities.parseDate(""));

        // Excess content should cause IllegalArgumentException
        try {
            DateUtilities.parseDate("2024-01-01 extra");
            fail("Expected IllegalArgumentException for excess content");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
