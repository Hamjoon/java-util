package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;

import java.text.DateFormatSymbols;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Date;

/**
 * Tests the {@link SafeSimpleDateFormat#setDateFormatSymbols(DateFormatSymbols)} method.
 */
public class SafeSimpleDateFormat_setDateFormatSymbols_8_STest {

    @Test
    public void testSetDateFormatSymbols() {
        // Arrange: create a formatter with a pattern that uses the full month name.
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("MMMM dd, yyyy");

        // Create a date representing 15 January 2021.
        Calendar cal = new GregorianCalendar(2021, Calendar.JANUARY, 15);
        Date date = cal.getTime();

        // Verify the default formatting (should be "January 15, 2021").
        String defaultFormatted = sdf.format(date);
        assertEquals("January 15, 2021", defaultFormatted);

        // Create custom DateFormatSymbols where the first month is renamed to "Foo".
        DateFormatSymbols customSymbols = new DateFormatSymbols();
        String[] customMonths = customSymbols.getMonths();
        // Ensure we have at least 12 entries (SimpleDateFormat expects 13, the last may be empty).
        customMonths[0] = "Foo";
        // Keep the rest unchanged.
        customSymbols.setMonths(customMonths);

        // Act: set the custom symbols on the formatter and format the same date again.
        sdf.setDateFormatSymbols(customSymbols);
        String customFormatted = sdf.format(date);

        // Assert: the month name should now be the custom one.
        assertEquals("Foo 15, 2021", customFormatted);
    }
}
