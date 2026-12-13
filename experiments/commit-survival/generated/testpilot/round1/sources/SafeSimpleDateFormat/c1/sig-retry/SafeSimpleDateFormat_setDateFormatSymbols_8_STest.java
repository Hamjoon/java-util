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
 * Tests the {@link SafeSimpleDateFormat#setDateFormatSymbols(DateFormatSymbols)} method.
 */
public class SafeSimpleDateFormat_setDateFormatSymbols_8_STest {

    @Test
    public void testSetDateFormatSymbols() {
        // Ensure the default locale is US for deterministic results
        Locale originalLocale = Locale.getDefault();
        Locale.setDefault(Locale.US);
        try {
            // Arrange: a date in January 2020
            Calendar cal = new GregorianCalendar(2020, Calendar.JANUARY, 15);
            Date date = cal.getTime();

            // Default formatting would yield "January"
            SafeSimpleDateFormat defaultFormat = new SafeSimpleDateFormat("MMMM");
            assertEquals("January", defaultFormat.format(date));

            // Create custom DateFormatSymbols with a custom month name for January
            DateFormatSymbols customSymbols = new DateFormatSymbols(Locale.US);
            String[] customMonths = new String[]{
                    "Foo", "Bar", "Baz", "Qux", "Quux", "Corge",
                    "Grault", "Garply", "Waldo", "Fred", "Plugh", "XYZ"
            };
            customSymbols.setMonths(customMonths);

            // Act: set the custom symbols on a new SafeSimpleDateFormat instance
            SafeSimpleDateFormat customFormat = new SafeSimpleDateFormat("MMMM");
            customFormat.setDateFormatSymbols(customSymbols);
            String formatted = customFormat.format(date);

            // Assert: the formatted month name should be the custom one ("Foo")
            assertEquals("Foo", formatted);
        } finally {
            // Restore the original default locale to avoid side‑effects on other tests
            Locale.setDefault(originalLocale);
        }
    }
}
