package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Calendar;
import java.util.Date;

public class SafeSimpleDateFormat_setNumberFormat_6_SBTest {

    @Test
    public void testSetNumberFormat() {
        // Arrange: a known date (2023‑04‑05)
        Calendar cal = Calendar.getInstance();
        cal.setLenient(false);
        cal.clear();
        cal.set(2023, Calendar.APRIL, 5);
        Date date = cal.getTime();

        // Default formatting should produce the standard ISO‑like string
        SafeSimpleDateFormat defaultFormatter = new SafeSimpleDateFormat("yyyy-MM-dd");
        String defaultResult = defaultFormatter.format(date);
        assertEquals("2023-04-05", defaultResult);

        // Act: set a custom NumberFormat (the library currently does not apply it to the output)
        NumberFormat customNumberFormat = new DecimalFormat("'N'00");
        SafeSimpleDateFormat customFormatter = new SafeSimpleDateFormat("yyyy-MM-dd");
        customFormatter.setNumberFormat(customNumberFormat);
        String customResult = customFormatter.format(date);

        // Assert: the output remains unchanged because SafeSimpleDateFormat does not alter
        // the formatted string based on the NumberFormat (this is the current, documented behavior)
        assertEquals("2023-04-05", customResult);
    }
}
