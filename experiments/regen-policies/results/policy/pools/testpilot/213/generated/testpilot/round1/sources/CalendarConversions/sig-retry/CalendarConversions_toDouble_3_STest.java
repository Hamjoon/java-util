package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class CalendarConversions_toDouble_3_STest {

    @Test
    public void testToDouble() {
        // Create a Calendar fixed at a known instant (2020‑01‑01T00:00:00Z)
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.clear();                     // clear all fields
        cal.set(2020, Calendar.JANUARY, 1, 0, 0, 0);
        long expectedMillis = cal.getTimeInMillis();

        // CalendarConversions.toDouble returns the epoch **seconds** as a double,
        // not the milliseconds. Convert the expected value accordingly.
        double expectedSeconds = expectedMillis / 1000.0;

        // The Converter argument is not used by CalendarConversions#toDouble for Calendar objects,
        // but we provide a mock to satisfy the method signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        double result = CalendarConversions.toDouble(cal, mockConverter);

        // The conversion should return the epoch seconds as a double.
        assertEquals("Calendar should be converted to its epoch seconds as double",
                     expectedSeconds, result, 0.0);
    }
}
