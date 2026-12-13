package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;

import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class CalendarConversions_toString_20_SUTest {

    @Test
    public void testToString_normalConversion() {
        // -------------------------------------------------
        // 1) Normal conversion: Calendar -> String -> Date
        // -------------------------------------------------
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        // set a deterministic moment: 2023‑03‑15 12:30:45.123 UTC
        cal.set(2023, Calendar.MARCH, 15, 12, 30, 45);
        cal.set(Calendar.MILLISECOND, 123);

        // CalendarConversions.toString should produce a non‑null, parseable string
        String result = CalendarConversions.toString(cal, null);
        assertNotNull("Resulting string must not be null", result);

        // The string must be parseable by DateUtilities and represent the same instant
        Date parsed = DateUtilities.parseDate(result);
        assertNotNull("Parsed date must not be null", parsed);
        assertEquals("Parsed date must match original calendar instant",
                cal.getTimeInMillis(), parsed.getTime());
    }

    @Test(expected = NullPointerException.class)
    public void testToString_nullInput() {
        // -------------------------------------------------
        // 2) Null input handling – method is expected to throw NPE
        // -------------------------------------------------
        CalendarConversions.toString(null, null);
    }
}
