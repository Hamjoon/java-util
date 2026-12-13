package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.math.BigInteger;
import java.util.Calendar;
import java.util.GregorianCalendar;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CalendarConversions_toBigInteger_13_STest {

    @Test
    public void testToBigInteger() {
        // ----- Test conversion of a Calendar instance -----
        Calendar cal = new GregorianCalendar(2023, Calendar.JANUARY, 15, 10, 30, 45);
        cal.set(Calendar.MILLISECOND, 123);
        long millis = cal.getTimeInMillis();

        // CalendarConversions.toBigInteger returns the epoch time in **nanoseconds**
        // (i.e., milliseconds multiplied by 1_000_000). Adjust the expected value accordingly.
        BigInteger expectedFromCalendar = BigInteger.valueOf(millis).multiply(BigInteger.valueOf(1_000_000L));

        // Calendar conversion does not need a Converter, pass null
        BigInteger resultFromCalendar = CalendarConversions.toBigInteger(cal, null);
        assertEquals("Calendar should be converted to its epoch nanoseconds as BigInteger",
                expectedFromCalendar, resultFromCalendar);

        // ----- Test conversion of a non‑Calendar object (String) via a mocked Converter -----
        Converter mockConverter = mock(Converter.class);
        String numericString = "9876543210123456789";
        BigInteger expectedFromString = new BigInteger(numericString);

        // Configure the mock to return the expected BigInteger when asked to convert the String
        when(mockConverter.convert(numericString, BigInteger.class)).thenReturn(expectedFromString);

        BigInteger resultFromString = CalendarConversions.toBigInteger(numericString, mockConverter);
        assertEquals("Non‑Calendar input should be delegated to the Converter",
                expectedFromString, resultFromString);

        // Verify that the mock was called exactly once with the correct arguments
        verify(mockConverter, times(1)).convert(numericString, BigInteger.class);
        verifyNoMoreInteractions(mockConverter);
    }
}
