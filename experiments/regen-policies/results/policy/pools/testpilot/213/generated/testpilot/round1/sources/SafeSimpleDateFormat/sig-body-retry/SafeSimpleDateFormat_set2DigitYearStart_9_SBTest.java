package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;

import java.text.ParseException;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

import static org.junit.Assert.*;

public class SafeSimpleDateFormat_set2DigitYearStart_9_SBTest {

    @Test
    public void testSet2DigitYearStart() throws ParseException {
        // Arrange: a format that uses a two‑digit year
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yy-MM-dd");

        // Set the 100‑year window to start on 2000‑01‑01
        Date start = new GregorianCalendar(2000, Calendar.JANUARY, 1).getTime();
        sdf.set2DigitYearStart(start);

        // Act & Assert: "99" should be interpreted as 2099 (the last year of the 2000‑2099 window)
        Date parsed99 = sdf.parse("99-12-31");
        Calendar cal99 = Calendar.getInstance();
        cal99.setTime(parsed99);
        assertEquals("Two‑digit year 99 should map to 2099", 2099, cal99.get(Calendar.YEAR));
        assertEquals("Month should be December", Calendar.DECEMBER, cal99.get(Calendar.MONTH));
        assertEquals("Day should be 31", 31, cal99.get(Calendar.DAY_OF_MONTH));

        // Act & Assert: "00" should be interpreted as 2000 (the start year)
        Date parsed00 = sdf.parse("00-01-01");
        Calendar cal00 = Calendar.getInstance();
        cal00.setTime(parsed00);
        assertEquals("Two‑digit year 00 should map to 2000", 2000, cal00.get(Calendar.YEAR));
        assertEquals("Month should be January", Calendar.JANUARY, cal00.get(Calendar.MONTH));
        assertEquals("Day should be 1", 1, cal00.get(Calendar.DAY_OF_MONTH));
    }
}
