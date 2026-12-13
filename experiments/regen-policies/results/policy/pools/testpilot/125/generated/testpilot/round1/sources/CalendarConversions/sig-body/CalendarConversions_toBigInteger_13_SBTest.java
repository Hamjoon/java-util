package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.math.BigInteger;
import org.mockito.Mockito;

public class CalendarConversions_toBigInteger_13_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange: create a known Calendar instance (UTC to avoid timezone drift)
        Calendar calendar = new GregorianCalendar(2020, Calendar.JANUARY, 1, 0, 0, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        long millis = calendar.getTimeInMillis(); // epoch milliseconds for 2020‑01‑01T00:00:00.000Z

        // Expected result: milliseconds converted to nanoseconds and wrapped in a BigInteger
        BigInteger expected = BigInteger.valueOf(millis * 1_000_000L);

        // A mock Converter is sufficient because the method does not use it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        BigInteger actual = CalendarConversions.toBigInteger(calendar, mockConverter);

        // Assert: the conversion matches the expected value
        assertEquals("BigInteger conversion from Calendar should match expected nanoseconds", expected, actual);
    }
}
