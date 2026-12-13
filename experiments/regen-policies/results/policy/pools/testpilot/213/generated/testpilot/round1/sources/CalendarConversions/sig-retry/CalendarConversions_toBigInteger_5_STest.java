package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.util.Calendar;
import java.util.TimeZone;

public class CalendarConversions_toBigInteger_5_STest {

    @Test
    public void testToBigInteger() {
        // Arrange – a known UTC calendar instance
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.clear(); // clear all fields to avoid residual values
        cal.set(2020, Calendar.JANUARY, 1, 0, 0, 0); // 2020‑01‑01T00:00:00Z
        long expectedMillis = cal.getTimeInMillis();
        BigInteger expected = BigInteger.valueOf(expectedMillis);

        // A mock Converter – CalendarConversions should not delegate to it for Calendar inputs
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the Calendar to BigInteger
        BigInteger actual = CalendarConversions.toBigInteger(cal, mockConverter);

        // Assert – the conversion yields the expected millisecond value as a BigInteger
        assertEquals("BigInteger conversion of Calendar should match its epoch milliseconds",
                     expected, actual);

        // Additional sanity checks
        assertNull("Conversion of null should return null", CalendarConversions.toBigInteger(null, mockConverter));
        // Verify that the mock Converter was never used
        Mockito.verifyNoInteractions(mockConverter);
    }
}
