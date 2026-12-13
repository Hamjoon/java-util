package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;

import java.text.ParseException;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

/**
 * Tests the {@code set2DigitYearStart(Date)} method of {@link SafeSimpleDateFormat}.
 * The test verifies that a two‑digit year is interpreted according to the
 * 100‑year window that starts at the supplied date.
 */
public class SafeSimpleDateFormat_set2DigitYearStart_9_SBTest {

    @Test
    public void testSet2DigitYearStart() throws ParseException {
        // Create a SafeSimpleDateFormat that parses a two‑digit year.
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyMMdd");

        // Define a start date of 1 Jan 1950.
        Calendar cal = new GregorianCalendar(1950, Calendar.JANUARY, 1);
        Date startDate = cal.getTime();

        // Apply the start date to the formatter.
        sdf.set2DigitYearStart(startDate);

        // Parse a date whose two‑digit year is "49".
        // With a start of 1950, the 100‑year window is 1950‑2049,
        // so "49" should be interpreted as 2049.
        Date parsed = sdf.parse("490101");

        // Extract the year, month and day from the parsed date.
        Calendar resultCal = new GregorianCalendar();
        resultCal.setTime(parsed);

        int year  = resultCal.get(Calendar.YEAR);
        int month = resultCal.get(Calendar.MONTH); // 0‑based
        int day   = resultCal.get(Calendar.DAY_OF_MONTH);

        // Verify that the parsed components match the expected values.
        assertEquals("Year should be 2049 according to the 1950 start window", 2049, year);
        assertEquals("Month should be January (0)", Calendar.JANUARY, month);
        assertEquals("Day should be 1", 1, day);
    }
}
