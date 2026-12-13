package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import java.text.ParseException;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

/**
 * Tests for {@link SafeSimpleDateFormat#set2DigitYearStart(Date)}.
 */
public class SafeSimpleDateFormat_set2DigitYearStart_9_STest {

    @Test
    public void testSet2DigitYearStart() throws ParseException {
        // Arrange: a formatter that parses two‑digit years.
        SafeSimpleDateFormat fmt = new SafeSimpleDateFormat("yy-MM-dd");

        // Define a 100‑year window that starts on 1 Jan 2000.
        Calendar cal = new GregorianCalendar(2000, Calendar.JANUARY, 1);
        Date startOfWindow = cal.getTime();

        // Act: set the 2‑digit year start and parse a date with a 2‑digit year.
        fmt.set2DigitYearStart(startOfWindow);
        Date parsed = fmt.parse("99-12-31"); // should be 31 Dec 2099

        // Assert: the resulting year is 2099, confirming the window was applied.
        Calendar resultCal = new GregorianCalendar();
        resultCal.setTime(parsed);
        int year = resultCal.get(Calendar.YEAR);
        int month = resultCal.get(Calendar.MONTH); // zero‑based
        int day = resultCal.get(Calendar.DAY_OF_MONTH);

        assertEquals("Year should be mapped to 2099 according to the custom window", 2099, year);
        assertEquals("Month should be December (11)", Calendar.DECEMBER, month);
        assertEquals("Day should be 31", 31, day);
    }
}
