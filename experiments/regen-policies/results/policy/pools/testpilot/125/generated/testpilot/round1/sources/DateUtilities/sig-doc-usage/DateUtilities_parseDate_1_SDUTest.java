package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.Date;
import java.time.ZonedDateTime;
import java.time.ZoneId;

public class DateUtilities_parseDate_1_SDUTest {

    @Test
    public void testParseDate() {
        // ---------- MM/DD/YYYY (flexible separators) ----------
        Date mdY = DateUtilities.parseDate("12-31-2023");
        Calendar cal = Calendar.getInstance();
        cal.setLenient(false);
        cal.clear();
        cal.set(2023, Calendar.DECEMBER, 31, 0, 0, 0);
        Date expectedMdY = cal.getTime();
        assertEquals("Parsing \"12-31-2023\" should yield 31 Dec 2023", expectedMdY, mdY);

        // same date with a different separator
        Date mdYAlt = DateUtilities.parseDate("2023/12/31");
        assertEquals("Parsing \"2023/12/31\" should yield the same instant as \"12-31-2023\"",
                     expectedMdY, mdYAlt);

        // ---------- Textual month formats ----------
        Date textual = DateUtilities.parseDate("January 6th, 2024");
        cal.clear();
        cal.set(2024, Calendar.JANUARY, 6, 0, 0, 0);
        Date expectedTextual = cal.getTime();
        assertEquals("Parsing \"January 6th, 2024\" should yield 6 Jan 2024",
                     expectedTextual, textual);

        // ---------- Full Unix format with explicit timezone ----------
        Date unix = DateUtilities.parseDate("Sat Jan 6 11:06:10 EST 2024");
        ZonedDateTime zdt = ZonedDateTime.of(2024, 1, 6, 11, 6, 10, 0,
                ZoneId.of("EST", ZoneId.SHORT_IDS)); // EST = -05:00
        Date expectedUnix = Date.from(zdt.toInstant());
        assertEquals("Parsing Unix style string with EST should match expected instant",
                     expectedUnix, unix);

        // ---------- Null and empty handling ----------
        assertNull("Null input should return null", DateUtilities.parseDate(null));
        assertNull("Empty string input should return null", DateUtilities.parseDate(""));
    }
}
