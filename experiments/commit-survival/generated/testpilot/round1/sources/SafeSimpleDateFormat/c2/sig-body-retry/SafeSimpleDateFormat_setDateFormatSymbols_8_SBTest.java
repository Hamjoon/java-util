package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;

import java.text.DateFormatSymbols;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Tests the {@code setDateFormatSymbols} method of {@link SafeSimpleDateFormat}.
 */
public class SafeSimpleDateFormat_setDateFormatSymbols_8_SBTest {

    @Test
    public void testSetDateFormatSymbols() {
        // Arrange: create a SafeSimpleDateFormat that formats the full month name.
        // SafeSimpleDateFormat only has a constructor that accepts a pattern string.
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("MMMM");

        // Create a custom DateFormatSymbols with known month names.
        DateFormatSymbols customSymbols = new DateFormatSymbols(Locale.US);
        String[] customMonths = {
                "Alpha", "Beta", "Gamma", "Delta", "Epsilon", "Zeta",
                "Eta", "Theta", "Iota", "Kappa", "Lambda", "Mu"
        };
        customSymbols.setMonths(customMonths);

        // Act: set the custom symbols on the SafeSimpleDateFormat.
        sdf.setDateFormatSymbols(customSymbols);

        // Create a date representing 1 January 2020.
        Calendar cal = Calendar.getInstance(Locale.US);
        cal.set(2020, Calendar.JANUARY, 1, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date date = cal.getTime();

        // Format the date; we expect the custom month name for January.
        String formatted = sdf.format(date).trim();

        // Assert: the formatted month name matches the custom symbol.
        assertEquals("Alpha", formatted);
    }
}
