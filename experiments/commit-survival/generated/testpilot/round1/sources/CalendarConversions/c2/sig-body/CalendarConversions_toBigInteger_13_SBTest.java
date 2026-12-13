package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import java.math.BigInteger;

public class CalendarConversions_toBigInteger_13_SBTest {

    @Test
    public void testToBigInteger() {
        // Normal conversion: Calendar -> BigInteger (microseconds since epoch)
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.set(2020, Calendar.JANUARY, 1, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long millis = cal.getTimeInMillis();                     // milliseconds since epoch
        BigInteger expected = BigInteger.valueOf(millis * 1_000_000L); // convert to microseconds

        BigInteger actual = CalendarConversions.toBigInteger(cal, null);
        assertEquals("BigInteger conversion from Calendar is incorrect", expected, actual);

        // Error case: passing a non‑Calendar object should result in a ClassCastException
        try {
            CalendarConversions.toBigInteger("not a calendar", null);
            fail("Expected ClassCastException when passing a non‑Calendar object");
        } catch (ClassCastException ignored) {
            // Expected exception
        }
    }
}
