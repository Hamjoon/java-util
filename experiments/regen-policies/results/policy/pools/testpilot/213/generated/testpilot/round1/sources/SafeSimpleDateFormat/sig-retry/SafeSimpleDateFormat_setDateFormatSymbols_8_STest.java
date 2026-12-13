package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;

import java.text.DateFormatSymbols;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Tests for {@link SafeSimpleDateFormat#setDateFormatSymbols(java.text.DateFormatSymbols)}.
 */
public class SafeSimpleDateFormat_setDateFormatSymbols_8_STest {

    @Test
    public void testSetDateFormatSymbols() {
        // Arrange: create a SafeSimpleDateFormat that formats the full month name.
        // SafeSimpleDateFormat only has a constructor that accepts the pattern string.
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("MMMM");

        // Create a custom DateFormatSymbols where month names are replaced with simple tokens.
        String[] customMonths = {
                "M0", "M1", "M2", "M3", "M4", "M5",
                "M6", "M7", "M8", "M9", "M10", "M11"
        };
        DateFormatSymbols customSymbols = new DateFormatSymbols(Locale.US);
        customSymbols.setMonths(customMonths);

        // Act: inject the custom symbols into the formatter.
        sdf.setDateFormatSymbols(customSymbols);

        // Build a date representing March (month index 2) – note Calendar months are zero‑based.
        Calendar cal = Calendar.getInstance(Locale.US);
        cal.clear();
        cal.set(2023, Calendar.MARCH, 15); // March 15, 2023
        Date date = cal.getTime();

        // Assert: formatting the date should now use the custom month name "M2".
        String formatted = sdf.format(date);
        assertEquals("M2", formatted);
    }
}
