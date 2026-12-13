package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import java.math.BigInteger;

/**
 * Tests for {@link CalendarConversions#toBigInteger(Object, Converter)}.
 */
public class CalendarConversions_toBigInteger_13_STest {

    @Test
    public void testToBigInteger() {
        // Arrange: create a Calendar set to a known instant (2020‑01‑01T00:00:00Z)
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.clear();                     // clear all fields
        cal.set(2020, Calendar.JANUARY, 1, 0, 0, 0);
        long millis = cal.getTimeInMillis();

        // CalendarConversions.toBigInteger returns the epoch time in **nanoseconds**,
        // i.e. milliseconds multiplied by 1_000_000.
        BigInteger expected = BigInteger.valueOf(millis).multiply(BigInteger.valueOf(1_000_000L));

        // A Converter is required by the method signature but is not used for Calendar conversion.
        // Provide a simple mock to satisfy the contract.
        Converter mockConverter = org.mockito.Mockito.mock(Converter.class);

        // Act: invoke the conversion
        BigInteger actual = CalendarConversions.toBigInteger(cal, mockConverter);

        // Assert: the result must be the epoch nanoseconds wrapped in a BigInteger
        assertEquals("BigInteger conversion of Calendar should equal its epoch nanoseconds",
                     expected, actual);
    }
}
