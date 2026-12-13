package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.Date;
import java.text.ParseException;

/**
 * Tests the {@code set2DigitYearStart(Date)} method of {@link SafeSimpleDateFormat}.
 * The test verifies that after setting a custom 2‑digit year start, parsing a
 * 2‑digit year string yields the expected full year.
 */
public class SafeSimpleDateFormat_set2DigitYearStart_9_SBTest {

    @Test
    public void testSet2DigitYearStart() throws ParseException {
        // Arrange: create a formatter for a pattern that uses a 2‑digit year.
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yy-MM-dd");

        // Define the start of the 100‑year window as 2000‑01‑01.
        Calendar startCal = Calendar.getInstance();
        startCal.set(2000, Calendar.JANUARY, 1, 0, 0, 0);
        startCal.set(Calendar.MILLISECOND, 0);
        Date startDate = startCal.getTime();

        // Act: set the custom start date and parse a 2‑digit year string.
        sdf.set2DigitYearStart(startDate);
        Date parsed = sdf.parse("99-01-01"); // "99" should map to 2099 with the above start.

        // Assert: the resulting year must be 2099.
        Calendar resultCal = Calendar.getInstance();
        resultCal.setTime(parsed);
        int year = resultCal.get(Calendar.YEAR);
        assertEquals("With a 2‑digit year start of 2000, \"99\" should be interpreted as 2099",
                     2099, year);
    }
}
