package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

public class CalendarConversions_toDouble_3_SBTest {

    @Test
    public void testToDouble() {
        // ----- Valid conversion -------------------------------------------------
        // Create a Calendar set to a known instant (2020‑01‑01T00:00:00.000Z)
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.set(2020, Calendar.JANUARY, 1, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);

        // Perform the conversion
        double actual = CalendarConversions.toDouble(cal, Mockito.mock(Converter.class));

        // Expected value: epoch milliseconds divided by 1000.0
        long epochMillis = cal.getTimeInMillis();
        double expected = epochMillis / 1000.0;

        // Verify the result is as expected (allowing a tiny rounding tolerance)
        assertEquals("Conversion to double (epoch seconds) is incorrect", expected, actual, 1e-9);

        // ----- Invalid conversion (non‑Calendar) --------------------------------
        try {
            CalendarConversions.toDouble("not a calendar", Mockito.mock(Converter.class));
            fail("Expected ClassCastException when passing a non‑Calendar object");
        } catch (ClassCastException e) {
            // Expected path – the method casts directly to Calendar
        }
    }
}
