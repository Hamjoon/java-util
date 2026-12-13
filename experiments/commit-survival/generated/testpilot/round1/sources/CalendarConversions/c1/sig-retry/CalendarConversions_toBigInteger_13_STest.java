package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.math.BigInteger;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CalendarConversions_toBigInteger_13_STest {

    @Test
    public void testToBigInteger() {
        // Arrange – a known calendar instance (UTC epoch start)
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.clear(); // clears all fields
        cal.set(1970, Calendar.JANUARY, 1, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        BigInteger expected = BigInteger.valueOf(cal.getTimeInMillis());

        // Mock Converter – should never be invoked for a Calendar input
        Converter mockConverter = mock(Converter.class);

        // Act – convert the Calendar
        BigInteger result = CalendarConversions.toBigInteger(cal, mockConverter);

        // Assert – correct conversion and no interaction with the mock
        assertEquals("BigInteger conversion from Calendar should match milliseconds", expected, result);
        verifyNoInteractions(mockConverter);
    }

    @Test
    public void testToBigInteger_NullInput() {
        // Mock Converter – should never be invoked for a null input
        Converter mockConverter = mock(Converter.class);

        // Assert – passing null should throw NullPointerException (current contract)
        assertThrows("Conversion of null should throw NullPointerException",
                NullPointerException.class,
                () -> CalendarConversions.toBigInteger(null, mockConverter));

        // Verify that the mock was never used
        verifyNoInteractions(mockConverter);
    }
}
