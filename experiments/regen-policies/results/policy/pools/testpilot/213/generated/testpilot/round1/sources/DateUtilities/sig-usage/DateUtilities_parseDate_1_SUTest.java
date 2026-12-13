package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

/**
 * Tests for {@link DateUtilities#parseDate(String)}.
 * The test verifies that a variety of supported date string formats are parsed
 * into the correct calendar fields (year, month, day).  The time component is
 * ignored because {@code DateUtilities.parseDate} normalises the time to midnight.
 */
public class DateUtilities_parseDate_1_SUTest {

    @Test
    public void testParseDate() throws Exception {
        // Helper to assert year/month/day of a parsed Date
        java.util.function.BiConsumer<Date, int[]> assertYMD = (date, ymd) -> {
            Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
            cal.setTime(date);
            assertEquals("Year mismatch", ymd[0], cal.get(Calendar.YEAR));
            assertEquals("Month mismatch", ymd[1], cal.get(Calendar.MONTH)); // 0‑based
            assertEquals("Day mismatch",   ymd[2], cal.get(Calendar.DAY_OF_MONTH));
        };

        // 1. MM/DD/YYYY with different separators
        assertYMD.accept(DateUtilities.parseDate("12-31-2023"), new int[]{2023, Calendar.DECEMBER, 31});
        assertYMD.accept(DateUtilities.parseDate("12/31/2023"), new int[]{2023, Calendar.DECEMBER, 31});
        assertYMD.accept(DateUtilities.parseDate("12.31.2023"), new int[]{2023, Calendar.DECEMBER, 31});

        // 2. YYYY/MM/DD with different separators
        assertYMD.accept(DateUtilities.parseDate("2023-12-31"), new int[]{2023, Calendar.DECEMBER, 31});
        assertYMD.accept(DateUtilities.parseDate("2023/12/31"), new int[]{2023, Calendar.DECEMBER, 31});
        assertYMD.accept(DateUtilities.parseDate("2023.12.31"), new int[]{2023, Calendar.DECEMBER, 31});

        // 3. Month Day, Year (full month name and abbreviation, with/without suffix)
        assertYMD.accept(DateUtilities.parseDate("January 6th, 2024"), new int[]{2024, Calendar.JANUARY, 6});
        assertYMD.accept(DateUtilities.parseDate("Jan 6, 2024"),       new int[]{2024, Calendar.JANUARY, 6});

        // 4. Day Month Year (full month name and abbreviation, with/without suffix)
        assertYMD.accept(DateUtilities.parseDate("17th January 2024"), new int[]{2024, Calendar.JANUARY, 17});
        assertYMD.accept(DateUtilities.parseDate("17 Jan 2024"),       new int[]{2024, Calendar.JANUARY, 17});

        // 5. Year Month Day (full month name and abbreviation, with/without suffix)
        assertYMD.accept(DateUtilities.parseDate("2024 January 31st"), new int[]{2024, Calendar.JANUARY, 31});
        assertYMD.accept(DateUtilities.parseDate("2024 Jan 31"),       new int[]{2024, Calendar.JANUARY, 31});

        // 6. Full Unix format
        // Example: "Sat Jan 6 11:06:10 EST 2024"
        // The time zone part should be honoured, but we only check the date fields.
        assertYMD.accept(DateUtilities.parseDate("Sat Jan 6 11:06:10 EST 2024"),
                         new int[]{2024, Calendar.JANUARY, 6});
    }
}
