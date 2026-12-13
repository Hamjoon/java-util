package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.Date;
import java.text.ParseException;

public class SafeSimpleDateFormat_set2DigitYearStart_9_STest {

    @Test
    public void testSet2DigitYearStart() throws ParseException {
        // Create a SafeSimpleDateFormat that parses two‑digit years.
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yy-MM-dd");

        // Define the start of the 100‑year window as 1 Jan 2000.
        Calendar cal = Calendar.getInstance();
        cal.set(2000, Calendar.JANUARY, 1, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date start = cal.getTime();

        // Apply the custom start date.
        sdf.set2DigitYearStart(start);

        // Parse a date with a two‑digit year that should map to 2099.
        Date parsedHigh = sdf.parse("99-01-01");
        Calendar resultHigh = Calendar.getInstance();
        resultHigh.setTime(parsedHigh);
        assertEquals("Year should be 2099 when start is 2000-01-01", 2099, resultHigh.get(Calendar.YEAR));

        // Parse a date with a two‑digit year that should map to 2000.
        Date parsedLow = sdf.parse("00-01-01");
        Calendar resultLow = Calendar.getInstance();
        resultLow.setTime(parsedLow);
        assertEquals("Year should be 2000 when start is 2000-01-01", 2000, resultLow.get(Calendar.YEAR));
    }
}
