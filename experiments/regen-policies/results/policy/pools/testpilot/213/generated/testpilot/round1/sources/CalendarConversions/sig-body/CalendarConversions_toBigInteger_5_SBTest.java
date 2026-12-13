package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.util.Calendar;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;

public class CalendarConversions_toBigInteger_5_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange: create a Calendar set to a known instant (2020‑01‑01T00:00:00.000Z)
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        calendar.set(2020, Calendar.JANUARY, 1, 0, 0, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        long epochMillis = calendar.getTimeInMillis(); // milliseconds since epoch

        // Expected BigInteger: epochMillis multiplied by 1_000_000 (to convert to nanoseconds)
        BigInteger expected = BigInteger.valueOf(epochMillis * 1_000_000L);

        // A mock Converter – the method does not use it, but the signature requires it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        BigInteger actual = CalendarConversions.toBigInteger(calendar, mockConverter);

        // Assert: the result matches the expected value
        assertEquals(expected, actual);
    }
}
