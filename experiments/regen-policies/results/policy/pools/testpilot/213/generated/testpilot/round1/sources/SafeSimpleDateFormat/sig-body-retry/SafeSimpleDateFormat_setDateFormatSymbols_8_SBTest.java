package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.text.DateFormatSymbols;

/**
 * Tests the {@code setDateFormatSymbols} method of {@link SafeSimpleDateFormat}.
 * The test verifies that after supplying a custom {@link DateFormatSymbols}
 * instance, the formatter uses the supplied symbols when formatting dates.
 */
public class SafeSimpleDateFormat_setDateFormatSymbols_8_SBTest {

    @Test
    public void testSetDateFormatSymbols() {
        // Preserve the original default locale and force US for the test.
        Locale originalLocale = Locale.getDefault();
        try {
            Locale.setDefault(Locale.US);

            // Arrange: create a formatter that prints the full month name.
            // SafeSimpleDateFormat only has a constructor that accepts a pattern.
            SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("MMMM dd, yyyy");

            // Create custom month names.
            String[] customMonths = {
                    "Alpha", "Beta", "Gamma", "Delta", "Epsilon", "Zeta",
                    "Eta", "Theta", "Iota", "Kappa", "Lambda", "Mu"
            };
            DateFormatSymbols symbols = new DateFormatSymbols(Locale.US);
            symbols.setMonths(customMonths);

            // Act: inject the custom symbols into the formatter.
            sdf.setDateFormatSymbols(symbols);

            // Build a date representing 15 January 2020.
            Calendar cal = Calendar.getInstance(Locale.US);
            cal.clear();
            cal.set(2020, Calendar.JANUARY, 15);
            Date date = cal.getTime();

            // Format the date.
            String formatted = sdf.format(date);

            // Assert: the formatted string should start with the custom month name "Alpha".
            assertTrue("Formatted month should be the custom name 'Alpha'",
                    formatted.startsWith("Alpha"));
            // Also verify the rest of the pattern is respected.
            assertEquals("Alpha 15, 2020", formatted);
        } finally {
            // Restore the original default locale.
            Locale.setDefault(originalLocale);
        }
    }
}
