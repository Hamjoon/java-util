package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.*;
import java.util.Date;

public class DateUtilities_parseDate_1_SBTest {

    @Test
    public void testParseDate() {
        // Test a normal ISO‑like date‑time string (no zone information)
        String dateStr = "2022-03-01T10:15:30";
        // Build the expected Date using the same system default zone that DateUtilities uses internally
        LocalDateTime ldt = LocalDateTime.parse(dateStr);
        ZonedDateTime zdt = ldt.atZone(ZoneId.systemDefault());
        Date expected = Date.from(zdt.toInstant());

        Date actual = DateUtilities.parseDate(dateStr);
        assertEquals("Parsed date should match the expected instant", expected, actual);

        // Test that an empty string returns null
        assertNull("Empty string should result in null", DateUtilities.parseDate(""));
    }
}
