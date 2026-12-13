package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;

import java.time.*;

import static org.junit.Assert.*;

public class DateUtilities_parseDate_2_SUTest {

    @Test
    public void testParseDate() {
        // 1️⃣ Simple numeric date, default zone UTC, ensureDateTimeAlone = false
        ZoneId utc = ZoneId.of("UTC");
        ZonedDateTime zdt = DateUtilities.parseDate("2023-12-31", utc, false);
        assertNotNull("Result should not be null", zdt);
        assertEquals("Date part should be parsed correctly", LocalDate.of(2023, 12, 31), zdt.toLocalDate());
        assertEquals("Time should default to midnight", LocalTime.MIDNIGHT, zdt.toLocalTime());
        assertEquals("Zone should be the supplied default zone", utc, zdt.getZone());

        // 2️⃣ Textual month with suffix, default zone America/New_York, ensureDateTimeAlone = true
        ZoneId est = ZoneId.of("America/New_York");
        ZonedDateTime zdt2 = DateUtilities.parseDate("January 6th, 2024", est, true);
        assertNotNull("Result should not be null", zdt2);
        assertEquals("Date part should be parsed correctly", LocalDate.of(2024, 1, 6), zdt2.toLocalDate());
        assertEquals("Time should be stripped to midnight when ensureDateTimeAlone is true", LocalTime.MIDNIGHT, zdt2.toLocalTime());
        assertEquals("Zone should be the supplied default zone", est, zdt2.getZone());

        // 3️⃣ Full Unix format with embedded zone abbreviation, default zone ignored, ensureDateTimeAlone = false
        ZonedDateTime zdt3 = DateUtilities.parseDate("Sat Jan 6 11:06:10 EST 2024", utc, false);
        assertNotNull("Result should not be null", zdt3);
        assertEquals("Date part should be parsed correctly", LocalDate.of(2024, 1, 6), zdt3.toLocalDate());
        assertEquals("Time part should be parsed correctly", LocalTime.of(11, 6, 10), zdt3.toLocalTime());
        // EST is UTC‑05:00 (standard time). The parser should resolve the abbreviation to the correct offset.
        assertEquals("Offset should correspond to EST (UTC‑05:00)", ZoneOffset.of("-05:00"), zdt3.getOffset());
    }
}
