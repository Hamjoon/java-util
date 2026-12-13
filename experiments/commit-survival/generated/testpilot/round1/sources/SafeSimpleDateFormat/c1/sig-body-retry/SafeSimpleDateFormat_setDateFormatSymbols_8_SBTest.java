package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;

import java.text.DateFormatSymbols;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Locale;

/**
 * Tests for {@link SafeSimpleDateFormat#setDateFormatSymbols(DateFormatSymbols)}.
 */
public class SafeSimpleDateFormat_setDateFormatSymbols_8_SBTest {

    @Test
    public void testSetDateFormatSymbols() {
        // Preserve the original default locale and force US locale for the test.
        Locale originalLocale = Locale.getDefault();
        Locale.setDefault(Locale.US);
        try {
            // Arrange: a known date (January 15, 2020)
            Calendar cal = new GregorianCalendar(2020, Calendar.JANUARY, 15);
            Date date = cal.getTime();

            // SafeSimpleDateFormat only has a constructor that accepts a pattern.
            SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("MMMM d, yyyy");

            // Act & Assert: default formatting should contain the standard month name.
            String defaultFormatted = sdf.format(date);
            assertEquals("January 15, 2020", defaultFormatted);

            // Create custom DateFormatSymbols where the first month name is changed.
            DateFormatSymbols customSymbols = new DateFormatSymbols(Locale.US);
            String[] months = customSymbols.getMonths();
            months[0] = "FooMonth";               // replace "January"
            customSymbols.setMonths(months);

            // Apply the custom symbols to the SafeSimpleDateFormat.
            sdf.setDateFormatSymbols(customSymbols);

            // Verify that formatting now uses the custom month name.
            String customFormatted = sdf.format(date);
            assertEquals("FooMonth 15, 2020", customFormatted);
        } finally {
            // Restore the original default locale.
            Locale.setDefault(originalLocale);
        }
    }
}
