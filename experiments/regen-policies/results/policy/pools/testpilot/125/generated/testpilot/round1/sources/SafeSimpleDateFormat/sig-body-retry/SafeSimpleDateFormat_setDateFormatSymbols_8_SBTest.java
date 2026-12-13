package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;

import java.text.DateFormatSymbols;
import java.util.Calendar;
import java.util.Date;

/**
 * Tests the {@code setDateFormatSymbols} method of {@link SafeSimpleDateFormat}.
 */
public class SafeSimpleDateFormat_setDateFormatSymbols_8_SBTest {

    @Test
    public void testSetDateFormatSymbols() {
        // Arrange: create a SafeSimpleDateFormat with a month‑only pattern.
        // SafeSimpleDateFormat only provides a constructor that accepts the pattern string.
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("MMM");

        // Create custom month symbols.
        String[] customMonths = {
                "Zero", "One", "Two", "Three", "Four", "Five",
                "Six", "Seven", "Eight", "Nine", "Ten", "Eleven"
        };
        DateFormatSymbols symbols = new DateFormatSymbols(java.util.Locale.US);
        symbols.setMonths(customMonths);

        // Act: set the custom symbols on the SafeSimpleDateFormat.
        sdf.setDateFormatSymbols(symbols);

        // Build a date that falls in March (month index 2, zero‑based).
        Calendar cal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"));
        cal.clear();
        cal.set(2023, Calendar.MARCH, 15); // March 15, 2023
        Date date = cal.getTime();

        // Format the date; expecting the custom month name for March ("Two").
        String formatted = sdf.format(date);

        // Assert: the formatted month name matches the custom symbol.
        assertEquals("Two", formatted);
    }
}
