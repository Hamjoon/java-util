package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.TimeZone;

public class CalendarConversions_toDouble_3_SBTest {

    @Test
    public void testToDouble() {
        // Prepare a known UTC calendar instance (2020-01-01T00:00:00.000Z)
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.clear(); // clear all fields
        cal.set(2020, Calendar.JANUARY, 1, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);

        long epochMillis = cal.getTimeInMillis();
        double expected = epochMillis / 1000.0;

        // Call the method under test
        double actual = CalendarConversions.toDouble(cal, null);

        // Verify the conversion result
        assertEquals("The double value should represent epoch seconds", expected, actual, 0.0);

        // Verify that passing a non‑Calendar object results in a ClassCastException
        try {
            CalendarConversions.toDouble("not a calendar", null);
            fail("Expected ClassCastException when passing a non‑Calendar object");
        } catch (ClassCastException e) {
            // Expected exception
        }
    }
}
