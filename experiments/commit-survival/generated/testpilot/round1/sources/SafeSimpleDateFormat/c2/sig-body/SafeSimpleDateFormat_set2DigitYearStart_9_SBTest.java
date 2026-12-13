package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;

import java.text.ParseException;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

public class SafeSimpleDateFormat_set2DigitYearStart_9_SBTest {

    @Test
    public void testSet2DigitYearStart() throws ParseException {
        // Arrange: create a SafeSimpleDateFormat with a pattern that uses a 2‑digit year.
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yy-MM-dd");

        // Define a custom 2‑digit year start: 2000‑01‑01.
        Calendar startCal = new GregorianCalendar(2000, Calendar.JANUARY, 1);
        Date startDate = startCal.getTime();

        // Act: set the 2‑digit year start and parse a date string.
        sdf.set2DigitYearStart(startDate);
        Date parsed = sdf.parse("99-12-31"); // Should be interpreted as 2099‑12‑31.

        // Assert: verify that the parsed year falls within the expected century window.
        Calendar resultCal = Calendar.getInstance();
        resultCal.setTime(parsed);
        assertEquals("Year should be 2099 when start is 2000-01-01", 2099, resultCal.get(Calendar.YEAR));
        assertEquals("Month should be December", Calendar.DECEMBER, resultCal.get(Calendar.MONTH));
        assertEquals("Day should be 31", 31, resultCal.get(Calendar.DAY_OF_MONTH));
    }
}
