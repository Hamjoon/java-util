package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import java.text.DateFormatSymbols;
import java.util.Calendar;
import java.util.Locale;

public class SafeSimpleDateFormat_setDateFormatSymbols_8_STest {

    @Test
    public void testSetDateFormatSymbols() {
        // Create a SafeSimpleDateFormat that prints the full month name.
        // The constructor accepts only the pattern string (no Locale argument).
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("MMMM");

        // Prepare custom DateFormatSymbols with a distinctive month name for March.
        DateFormatSymbols customSymbols = new DateFormatSymbols(Locale.US);
        String[] months = customSymbols.getMonths();
        // Index 2 corresponds to March (0‑based).
        months[2] = "MySpecialMonth";
        customSymbols.setMonths(months);

        // Apply the custom symbols to the formatter.
        sdf.setDateFormatSymbols(customSymbols);

        // Build a Date representing 15 March 2020.
        Calendar cal = Calendar.getInstance(Locale.US);
        cal.set(2020, Calendar.MARCH, 15, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);

        // Format the date and verify that the custom month name is used.
        String formatted = sdf.format(cal.getTime());

        assertEquals("MySpecialMonth", formatted);
    }
}
