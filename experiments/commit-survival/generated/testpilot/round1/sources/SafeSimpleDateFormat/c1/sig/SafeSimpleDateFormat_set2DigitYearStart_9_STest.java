package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;

import java.text.ParseException;
import java.util.Calendar;
import java.util.Date;

/**
 * Tests for {@link SafeSimpleDateFormat#set2DigitYearStart(Date)}.
 */
public class SafeSimpleDateFormat_set2DigitYearStart_9_STest {

    @Test
    public void testSet2DigitYearStart() throws ParseException {
        // Arrange: create a formatter that parses two‑digit years.
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yy-MM-dd");

        // Define the start of the 100‑year window as 2000‑01‑01.
        Calendar startCal = Calendar.getInstance();
        startCal.clear();
        startCal.set(2000, Calendar.JANUARY, 1);
        Date startDate = startCal.getTime();

        // Act: set the 2‑digit year start and parse two sample dates.
        sdf.set2DigitYearStart(startDate);

        Date parsedLow = sdf.parse("00-01-01"); // should map to 2000‑01‑01
        Date parsedHigh = sdf.parse("99-12-31"); // should map to 2099‑12‑31

        // Assert: verify the years are interpreted according to the window.
        Calendar lowCal = Calendar.getInstance();
        lowCal.setTime(parsedLow);
        assertEquals("Year for '00' should be 2000", 2000, lowCal.get(Calendar.YEAR));
        assertEquals("Month for '00' should be January", Calendar.JANUARY, lowCal.get(Calendar.MONTH));
        assertEquals("Day for '00' should be 1", 1, lowCal.get(Calendar.DAY_OF_MONTH));

        Calendar highCal = Calendar.getInstance();
        highCal.setTime(parsedHigh);
        assertEquals("Year for '99' should be 2099", 2099, highCal.get(Calendar.YEAR));
        assertEquals("Month for '99' should be December", Calendar.DECEMBER, highCal.get(Calendar.MONTH));
        assertEquals("Day for '99' should be 31", 31, highCal.get(Calendar.DAY_OF_MONTH));
    }
}
