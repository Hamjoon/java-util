package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

public class CalendarConversions_toBigInteger_13_SBTest {

    @Test
    public void testToBigInteger() {
        // ----- happy path: proper Calendar conversion -----
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.set(2020, Calendar.JANUARY, 1, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        BigInteger expected = BigInteger.valueOf(cal.getTimeInMillis() * 1_000_000L);
        Converter mockConverter = Mockito.mock(Converter.class);
        BigInteger actual = CalendarConversions.toBigInteger(cal, mockConverter);
        assertEquals("BigInteger conversion from Calendar is incorrect", expected, actual);

        // ----- null source should throw NullPointerException -----
        try {
            CalendarConversions.toBigInteger(null, mockConverter);
            fail("Expected NullPointerException when source is null");
        } catch (NullPointerException ignored) {
            // expected
        }

        // ----- non‑Calendar source should throw ClassCastException -----
        try {
            CalendarConversions.toBigInteger("not a calendar", mockConverter);
            fail("Expected ClassCastException when source is not a Calendar");
        } catch (ClassCastException ignored) {
            // expected
        }
    }
}
